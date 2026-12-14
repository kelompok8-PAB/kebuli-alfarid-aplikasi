package com.kebulalfarid.management.ui.owner.finance

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.kebulalfarid.management.R
import com.kebulalfarid.management.data.owner.OwnerUiState
import com.kebulalfarid.management.databinding.FragmentOwnerFinanceBinding
import com.kebulalfarid.management.ui.owner.OwnerViewModel
import com.kebulalfarid.management.ui.owner.components.OwnerExportHelper
import com.kebulalfarid.management.ui.owner.components.OwnerFormatters
import com.kebulalfarid.management.ui.owner.components.OwnerRowAdapter
import com.kebulalfarid.management.ui.owner.components.OwnerRowItem

class OwnerFinanceFragment : Fragment() {

    private var _binding: FragmentOwnerFinanceBinding? = null
    private val binding get() = _binding!!
    private val viewModel: OwnerViewModel by activityViewModels()
    private val adapter = OwnerRowAdapter()

    private var currentTab = TAB_INCOME

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOwnerFinanceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvFinanceList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFinanceList.adapter = adapter

        binding.btnExportKeuangan.setOnClickListener {
            OwnerExportHelper.showExportFormatDialog(requireContext(), "Laporan Keuangan") { fmt ->
                viewModel.exportReport("keuangan", fmt)
            }
        }

        binding.etSearchFinance.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                loadActiveTab()
                true
            } else false
        }

        binding.cgFinanceTabs.setOnCheckedStateChangeListener { _, checkedIds ->
            currentTab = if (checkedIds.firstOrNull() == R.id.chipFinExpense) TAB_EXPENSE else TAB_INCOME
            loadActiveTab()
        }

        binding.swipeRefreshFinance.setOnRefreshListener {
            viewModel.loadFinanceSummary()
            loadActiveTab()
        }
        binding.btnFinanceRetry.setOnClickListener {
            viewModel.loadFinanceSummary()
            loadActiveTab()
        }

        observeViewModel()

        viewModel.periodFilter.observe(viewLifecycleOwner) {
            viewModel.loadFinanceSummary()
            loadActiveTab()
        }
    }

    private fun loadActiveTab() {
        val search = binding.etSearchFinance.text?.toString()?.trim()
        if (currentTab == TAB_INCOME) {
            viewModel.loadFinanceIncome(search)
        } else {
            viewModel.loadFinanceExpenses(search)
        }
    }

    private fun observeViewModel() {
        viewModel.financeSummaryState.observe(viewLifecycleOwner) { state ->
            if (state is OwnerUiState.Success) {
                val s = state.data.summary
                binding.tvFinIncome.text = OwnerFormatters.rupiah(s.totalPemasukan)
                binding.tvFinExpense.text = OwnerFormatters.rupiah(s.totalPengeluaran)
                binding.tvFinDiff.text = OwnerFormatters.rupiah(s.selisih)
                binding.chartFinanceCompare.setComparison(
                    firstLabel = "Pemasukan",
                    firstValue = s.totalPemasukan,
                    firstColorRes = R.color.owner_success,
                    secondLabel = "Pengeluaran",
                    secondValue = s.totalPengeluaran,
                    secondColorRes = R.color.error
                )
            }
        }

        viewModel.financeIncomeState.observe(viewLifecycleOwner) { state ->
            if (currentTab != TAB_INCOME) return@observe
            handleState(state) { data ->
                data.items.map { item ->
                    OwnerRowItem(
                        category = OwnerFormatters.dateId(item.tanggal),
                        title = item.sumber,
                        subtitle = "${item.nomorTransaksi} • ${item.metodePembayaran}",
                        value = "+${OwnerFormatters.rupiah(item.nominal)}",
                        valueColorRes = R.color.owner_success,
                        badgeText = "PEMASUKAN",
                        badgeTextColorRes = R.color.owner_success,
                        badgeBgColorRes = R.color.owner_success_bg
                    )
                }
            }
        }

        viewModel.financeExpensesState.observe(viewLifecycleOwner) { state ->
            if (currentTab != TAB_EXPENSE) return@observe
            handleState(state) { data ->
                data.items.map { item ->
                    OwnerRowItem(
                        category = "${OwnerFormatters.dateId(item.tanggal)} • ${item.kategori}",
                        title = item.keterangan,
                        subtitle = "Dicatat oleh: ${item.dicatatOleh}",
                        value = "-${OwnerFormatters.rupiah(item.nominal)}",
                        valueColorRes = R.color.error,
                        badgeText = "PENGELUARAN",
                        badgeTextColorRes = R.color.error,
                        badgeBgColorRes = R.color.owner_danger_bg
                    )
                }
            }
        }
    }

    private fun <T> handleState(state: OwnerUiState<T>, mapper: (T) -> List<OwnerRowItem>) {
        binding.swipeRefreshFinance.isRefreshing = false
        when (state) {
            is OwnerUiState.Loading -> {
                binding.pbFinanceLoading.visibility = View.VISIBLE
                binding.llFinanceState.visibility = View.GONE
            }
            is OwnerUiState.Success -> {
                binding.pbFinanceLoading.visibility = View.GONE
                binding.llFinanceState.visibility = View.GONE
                binding.rvFinanceList.visibility = View.VISIBLE
                adapter.submitList(mapper(state.data))
            }
            is OwnerUiState.Empty -> {
                binding.pbFinanceLoading.visibility = View.GONE
                binding.rvFinanceList.visibility = View.GONE
                binding.llFinanceState.visibility = View.VISIBLE
                binding.tvFinanceStateMsg.text = state.message
                binding.btnFinanceRetry.visibility = View.GONE
            }
            is OwnerUiState.Error -> {
                binding.pbFinanceLoading.visibility = View.GONE
                binding.rvFinanceList.visibility = View.GONE
                binding.llFinanceState.visibility = View.VISIBLE
                binding.tvFinanceStateMsg.text = state.message
                binding.btnFinanceRetry.visibility = View.VISIBLE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val TAB_INCOME = 0
        private const val TAB_EXPENSE = 1
    }
}

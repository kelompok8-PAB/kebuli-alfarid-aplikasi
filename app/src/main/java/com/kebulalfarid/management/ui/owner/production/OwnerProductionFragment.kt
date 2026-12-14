package com.kebulalfarid.management.ui.owner.production

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.kebulalfarid.management.R
import com.kebulalfarid.management.data.owner.OwnerBahanBakuItem
import com.kebulalfarid.management.data.owner.OwnerUiState
import com.kebulalfarid.management.databinding.FragmentOwnerProductionBinding
import com.kebulalfarid.management.ui.owner.OwnerViewModel
import com.kebulalfarid.management.ui.owner.components.OwnerExportHelper
import com.kebulalfarid.management.ui.owner.components.OwnerFormatters
import com.kebulalfarid.management.ui.owner.components.OwnerRowAdapter
import com.kebulalfarid.management.ui.owner.components.OwnerRowItem

class OwnerProductionFragment : Fragment() {

    private var _binding: FragmentOwnerProductionBinding? = null
    private val binding get() = _binding!!
    private val viewModel: OwnerViewModel by activityViewModels()
    private val adapter = OwnerRowAdapter()

    private var currentTab = TAB_HISTORY

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOwnerProductionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvProdList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvProdList.adapter = adapter

        binding.btnExportProduksi.setOnClickListener {
            OwnerExportHelper.showExportFormatDialog(requireContext(), "Laporan Produksi") { fmt ->
                viewModel.exportReport("produksi", fmt)
            }
        }
        binding.btnExportPersediaan.setOnClickListener {
            OwnerExportHelper.showExportFormatDialog(requireContext(), "Laporan Persediaan") { fmt ->
                viewModel.exportReport("persediaan", fmt)
            }
        }

        binding.etSearchProduction.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                loadActiveTab()
                true
            } else false
        }

        binding.cgProdTabs.setOnCheckedStateChangeListener { _, checkedIds ->
            currentTab = when (checkedIds.firstOrNull()) {
                R.id.chipProdInventory -> TAB_INVENTORY
                R.id.chipProdMovements -> TAB_MOVEMENTS
                R.id.chipProdMinStock -> TAB_MIN_STOCK
                else -> TAB_HISTORY
            }
            loadActiveTab()
        }

        binding.swipeRefreshProd.setOnRefreshListener { loadActiveTab() }
        binding.btnProdRetry.setOnClickListener { loadActiveTab() }

        observeViewModel()

        viewModel.periodFilter.observe(viewLifecycleOwner) {
            loadSummaryAndActiveTab()
        }
    }

    private fun loadSummaryAndActiveTab() {
        viewModel.loadInventory(null)
        loadActiveTab()
    }

    private fun loadActiveTab() {
        val search = binding.etSearchProduction.text?.toString()?.trim()
        when (currentTab) {
            TAB_HISTORY -> viewModel.loadProduction(search)
            TAB_INVENTORY -> viewModel.loadInventory(search)
            TAB_MOVEMENTS -> viewModel.loadInventoryMovements(search)
            TAB_MIN_STOCK -> viewModel.loadMinimumStock()
        }
    }

    private fun observeViewModel() {
        viewModel.productionState.observe(viewLifecycleOwner) { state ->
            if (state is OwnerUiState.Success) {
                binding.tvProdSummaryTotal.text = "${state.data.summary.totalProduksi} porsi (${state.data.summary.jumlahMenuDiproduksi} menu)"
            } else if (state is OwnerUiState.Empty) {
                binding.tvProdSummaryTotal.text = "0 porsi"
            }

            if (currentTab != TAB_HISTORY) return@observe
            handleState(state) { data ->
                data.history.map { item ->
                    OwnerRowItem(
                        category = OwnerFormatters.dateId(item.tanggal),
                        title = item.namaMenu,
                        subtitle = "${item.kategori} • ${item.keterangan}",
                        value = "${item.jumlahProduksi} ${item.satuan}",
                        valueColorRes = R.color.primary
                    )
                }
            }
        }

        viewModel.inventoryState.observe(viewLifecycleOwner) { state ->
            if (state is OwnerUiState.Success) {
                binding.tvProdSummaryMinStock.text = "${state.data.summary.jumlahStokMinimum} / ${state.data.summary.totalBahanBaku} bahan"
            }

            if (currentTab != TAB_INVENTORY) return@observe
            handleState(state) { data ->
                data.items.map { mapBahanRow(it) }
            }
        }

        viewModel.movementsState.observe(viewLifecycleOwner) { state ->
            if (currentTab != TAB_MOVEMENTS) return@observe
            handleState(state) { data ->
                data.items.map { m ->
                    val isMasuk = m.tipe.equals("masuk", ignoreCase = true)
                    OwnerRowItem(
                        category = OwnerFormatters.dateId(m.tanggal),
                        title = m.namaBahan,
                        subtitle = m.keterangan,
                        value = "${if (isMasuk) "+" else "-"}${OwnerFormatters.number(m.jumlah)} ${m.satuan}",
                        valueColorRes = if (isMasuk) R.color.owner_success else R.color.error,
                        badgeText = if (isMasuk) "STOK MASUK" else "STOK KELUAR",
                        badgeTextColorRes = if (isMasuk) R.color.owner_success else R.color.error,
                        badgeBgColorRes = if (isMasuk) R.color.owner_success_bg else R.color.owner_danger_bg
                    )
                }
            }
        }

        viewModel.minStockState.observe(viewLifecycleOwner) { state ->
            if (currentTab != TAB_MIN_STOCK) return@observe
            handleState(state) { data ->
                data.items.map { mapBahanRow(it) }
            }
        }
    }

    private fun mapBahanRow(item: OwnerBahanBakuItem): OwnerRowItem {
        val (badgeColor, badgeBg) = when (item.statusKode) {
            "minimum" -> R.color.error to R.color.owner_danger_bg
            "hampir_minimum" -> R.color.owner_warning to R.color.owner_warning_bg
            else -> R.color.owner_success to R.color.owner_success_bg
        }
        return OwnerRowItem(
            category = "Batas minimum: ${OwnerFormatters.number(item.batasMinimum)} ${item.satuan}",
            title = item.namaBahan,
            subtitle = "Satuan: ${item.satuan}",
            value = "${OwnerFormatters.number(item.stok)} ${item.satuan}",
            valueColorRes = badgeColor,
            badgeText = item.statusLabel,
            badgeTextColorRes = badgeColor,
            badgeBgColorRes = badgeBg
        )
    }

    private fun <T> handleState(state: OwnerUiState<T>, mapper: (T) -> List<OwnerRowItem>) {
        binding.swipeRefreshProd.isRefreshing = false
        when (state) {
            is OwnerUiState.Loading -> {
                binding.pbProdLoading.visibility = View.VISIBLE
                binding.llProdState.visibility = View.GONE
            }
            is OwnerUiState.Success -> {
                binding.pbProdLoading.visibility = View.GONE
                binding.llProdState.visibility = View.GONE
                binding.rvProdList.visibility = View.VISIBLE
                adapter.submitList(mapper(state.data))
            }
            is OwnerUiState.Empty -> {
                binding.pbProdLoading.visibility = View.GONE
                binding.rvProdList.visibility = View.GONE
                binding.llProdState.visibility = View.VISIBLE
                binding.tvProdStateMsg.text = state.message
                binding.btnProdRetry.visibility = View.GONE
            }
            is OwnerUiState.Error -> {
                binding.pbProdLoading.visibility = View.GONE
                binding.rvProdList.visibility = View.GONE
                binding.llProdState.visibility = View.VISIBLE
                binding.tvProdStateMsg.text = state.message
                binding.btnProdRetry.visibility = View.VISIBLE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val TAB_HISTORY = 0
        private const val TAB_INVENTORY = 1
        private const val TAB_MOVEMENTS = 2
        private const val TAB_MIN_STOCK = 3
    }
}

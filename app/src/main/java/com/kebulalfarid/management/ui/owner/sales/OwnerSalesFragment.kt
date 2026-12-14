package com.kebulalfarid.management.ui.owner.sales

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.kebulalfarid.management.R
import com.kebulalfarid.management.data.owner.OwnerTransactionItem
import com.kebulalfarid.management.data.owner.OwnerUiState
import com.kebulalfarid.management.databinding.FragmentOwnerSalesBinding
import com.kebulalfarid.management.ui.owner.OwnerViewModel
import com.kebulalfarid.management.ui.owner.components.OwnerExportHelper
import com.kebulalfarid.management.ui.owner.components.OwnerFormatters
import com.kebulalfarid.management.ui.owner.components.OwnerRowAdapter
import com.kebulalfarid.management.ui.owner.components.OwnerRowItem

class OwnerSalesFragment : Fragment() {

    private var _binding: FragmentOwnerSalesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: OwnerViewModel by activityViewModels()
    private val adapter = OwnerRowAdapter()

    private var currentTab = TAB_TRANSACTIONS

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOwnerSalesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvSalesList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSalesList.adapter = adapter

        binding.btnExportPenjualan.setOnClickListener {
            OwnerExportHelper.showExportFormatDialog(requireContext(), "Laporan Penjualan") { fmt ->
                viewModel.exportReport("penjualan", fmt)
            }
        }
        binding.btnExportTransaksi.setOnClickListener {
            OwnerExportHelper.showExportFormatDialog(requireContext(), "Riwayat Transaksi") { fmt ->
                viewModel.exportReport("transaksi", fmt)
            }
        }

        binding.etSearchSales.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                loadActiveTab()
                true
            } else false
        }

        binding.cgSalesTabs.setOnCheckedStateChangeListener { _, checkedIds ->
            currentTab = if (checkedIds.firstOrNull() == R.id.chipSalesProducts) TAB_PRODUCTS else TAB_TRANSACTIONS
            loadActiveTab()
        }

        binding.swipeRefreshSales.setOnRefreshListener {
            viewModel.loadSalesSummary()
            loadActiveTab()
        }
        binding.btnSalesRetry.setOnClickListener {
            viewModel.loadSalesSummary()
            loadActiveTab()
        }

        observeViewModel()

        viewModel.periodFilter.observe(viewLifecycleOwner) {
            viewModel.loadSalesSummary()
            loadActiveTab()
        }
    }

    private fun loadActiveTab() {
        val search = binding.etSearchSales.text?.toString()?.trim()
        if (currentTab == TAB_TRANSACTIONS) {
            viewModel.loadTransactions(search)
        } else {
            viewModel.loadSalesProducts(search)
        }
    }

    private fun observeViewModel() {
        viewModel.salesSummaryState.observe(viewLifecycleOwner) { state ->
            if (state is OwnerUiState.Success) {
                val s = state.data.summary
                binding.tvSalesOnline.text = OwnerFormatters.rupiah(s.totalPenjualanOnline)
                binding.tvSalesOffline.text = OwnerFormatters.rupiah(s.totalPenjualanOffline)
                binding.tvSalesCount.text = "${s.jumlahTransaksi} transaksi"
                binding.tvSalesTotal.text = OwnerFormatters.rupiah(s.totalKeseluruhan)
            }
        }

        viewModel.transactionsState.observe(viewLifecycleOwner) { state ->
            if (currentTab != TAB_TRANSACTIONS) return@observe
            handleState(state) { data ->
                data.items.map { tx ->
                    val isCompleted = tx.status.lowercase() in listOf("completed", "selesai", "paid", "lunas")
                    OwnerRowItem(
                        category = "${OwnerFormatters.dateId(tx.tanggal)} • ${tx.jenisLabel} (${tx.channelLabel})",
                        title = tx.nomorTransaksi,
                        subtitle = "Pembayaran: ${tx.metodePembayaran} • Kasir: ${tx.kasir}",
                        value = OwnerFormatters.rupiah(tx.totalHarga),
                        valueColorRes = R.color.primary,
                        badgeText = tx.status.uppercase(),
                        badgeTextColorRes = if (isCompleted) R.color.owner_success else R.color.owner_warning,
                        badgeBgColorRes = if (isCompleted) R.color.owner_success_bg else R.color.owner_warning_bg,
                        onClick = { showTransactionDetail(tx) }
                    )
                }
            }
        }

        viewModel.salesProductsState.observe(viewLifecycleOwner) { state ->
            if (currentTab != TAB_PRODUCTS) return@observe
            handleState(state) { data ->
                data.items.map { p ->
                    OwnerRowItem(
                        category = p.kategori,
                        title = p.namaMenu,
                        subtitle = "Terjual: ${p.jumlahTerjual} porsi",
                        value = OwnerFormatters.rupiah(p.totalPenjualan),
                        valueColorRes = R.color.primary,
                        badgeText = "${p.jumlahTerjual}x",
                        badgeTextColorRes = R.color.primary_dark,
                        badgeBgColorRes = R.color.secondary_container
                    )
                }
            }
        }
    }

    private fun showTransactionDetail(tx: OwnerTransactionItem) {
        val detailText = buildString {
            appendLine("Tanggal: ${OwnerFormatters.dateId(tx.tanggal)}")
            appendLine("Jenis: ${tx.jenisLabel} (${tx.channelLabel})")
            appendLine("Pembayaran: ${tx.metodePembayaran}")
            appendLine("Status: ${tx.status}")
            appendLine("Kasir: ${tx.kasir}")
            if (!tx.catatan.isNullOrBlank()) appendLine("Catatan: ${tx.catatan}")
            appendLine()
            appendLine("Rincian Item:")
            if (tx.items.isEmpty()) {
                appendLine("- Tidak ada rincian item")
            } else {
                tx.items.forEach { line ->
                    appendLine("• ${line.namaMenu} x${line.jumlah} = ${OwnerFormatters.rupiah(line.subtotal)}")
                }
            }
            appendLine()
            append("Total: ${OwnerFormatters.rupiah(tx.totalHarga)}")
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(tx.nomorTransaksi)
            .setMessage(detailText)
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun <T> handleState(state: OwnerUiState<T>, mapper: (T) -> List<OwnerRowItem>) {
        binding.swipeRefreshSales.isRefreshing = false
        when (state) {
            is OwnerUiState.Loading -> {
                binding.pbSalesLoading.visibility = View.VISIBLE
                binding.llSalesState.visibility = View.GONE
            }
            is OwnerUiState.Success -> {
                binding.pbSalesLoading.visibility = View.GONE
                binding.llSalesState.visibility = View.GONE
                binding.rvSalesList.visibility = View.VISIBLE
                adapter.submitList(mapper(state.data))
            }
            is OwnerUiState.Empty -> {
                binding.pbSalesLoading.visibility = View.GONE
                binding.rvSalesList.visibility = View.GONE
                binding.llSalesState.visibility = View.VISIBLE
                binding.tvSalesStateMsg.text = state.message
                binding.btnSalesRetry.visibility = View.GONE
            }
            is OwnerUiState.Error -> {
                binding.pbSalesLoading.visibility = View.GONE
                binding.rvSalesList.visibility = View.GONE
                binding.llSalesState.visibility = View.VISIBLE
                binding.tvSalesStateMsg.text = state.message
                binding.btnSalesRetry.visibility = View.VISIBLE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val TAB_TRANSACTIONS = 0
        private const val TAB_PRODUCTS = 1
    }
}

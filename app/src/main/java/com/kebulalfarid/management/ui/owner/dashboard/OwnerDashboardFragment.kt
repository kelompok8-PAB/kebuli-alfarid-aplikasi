package com.kebulalfarid.management.ui.owner.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.kebulalfarid.management.R
import com.kebulalfarid.management.data.owner.OwnerDashboardData
import com.kebulalfarid.management.data.owner.OwnerUiState
import com.kebulalfarid.management.databinding.FragmentOwnerDashboardBinding
import com.kebulalfarid.management.ui.owner.OwnerViewModel
import com.kebulalfarid.management.ui.owner.components.OwnerFormatters
import com.kebulalfarid.management.utils.SessionManager

class OwnerDashboardFragment : Fragment() {

    private var _binding: FragmentOwnerDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: OwnerViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOwnerDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val session = SessionManager(requireContext())
        binding.includeOwnerHeader.tvUserNameHeader.text =
            session.fetchUserName()?.takeIf { it.isNotBlank() && it != "User" } ?: "Owner Kebuli Alfarid"
        binding.includeOwnerHeader.tvRoleBadge.text = "OWNER"
        binding.includeOwnerHeader.tvHeaderSubtext.text = "Monitoring Bisnis (Read-Only)"

        binding.swipeRefreshOwnerDash.setOnRefreshListener {
            viewModel.loadDashboard()
        }
        binding.btnDashRetry.setOnClickListener {
            viewModel.loadDashboard()
        }

        viewModel.periodFilter.observe(viewLifecycleOwner) { filter ->
            binding.includeOwnerHeader.tvHeaderDate.text = filter.displayLabel
            viewModel.loadDashboard()
        }

        viewModel.dashboardState.observe(viewLifecycleOwner) { state ->
            binding.swipeRefreshOwnerDash.isRefreshing = false
            when (state) {
                is OwnerUiState.Loading -> {
                    binding.pbDashLoading.visibility = View.VISIBLE
                    binding.cardDashError.visibility = View.GONE
                }
                is OwnerUiState.Success -> {
                    binding.pbDashLoading.visibility = View.GONE
                    binding.cardDashError.visibility = View.GONE
                    binding.llDashContent.visibility = View.VISIBLE
                    renderDashboard(state.data)
                }
                is OwnerUiState.Error -> {
                    binding.pbDashLoading.visibility = View.GONE
                    binding.cardDashError.visibility = View.VISIBLE
                    binding.tvDashErrorMsg.text = state.message
                }
                is OwnerUiState.Empty -> {
                    binding.pbDashLoading.visibility = View.GONE
                    binding.cardDashError.visibility = View.GONE
                }
            }
        }
    }

    private fun renderDashboard(data: OwnerDashboardData) {
        val s = data.summary
        binding.tvCardTotalPenjualan.text = OwnerFormatters.rupiah(s.totalPenjualan)
        binding.tvCardTotalTransaksi.text = "${s.totalTransaksi} transaksi"
        binding.tvCardTotalProduksi.text = "${s.totalProduksi} porsi"
        binding.tvCardStokMinimum.text = "${s.jumlahStokMinimum} bahan"
        binding.tvCardTotalPemasukan.text = OwnerFormatters.rupiah(s.totalPemasukan)
        binding.tvCardTotalPengeluaran.text = OwnerFormatters.rupiah(s.totalPengeluaran)

        // Grafik Tren Penjualan
        binding.chartSalesTrend.setData(data.salesTrend)

        // Grafik Online vs Offline
        binding.chartOnlineOffline.setComparison(
            firstLabel = "Online (${data.onlineVsOffline.onlineCount})",
            firstValue = data.onlineVsOffline.online,
            firstColorRes = R.color.primary,
            secondLabel = "Offline (${data.onlineVsOffline.offlineCount})",
            secondValue = data.onlineVsOffline.offline,
            secondColorRes = R.color.secondary
        )

        // Ringkasan Keuangan
        val fin = data.financeSummary
        binding.tvDashFinanceSummary.text = buildString {
            appendLine("Total Pemasukan: ${OwnerFormatters.rupiah(fin.totalPemasukan)}")
            appendLine("Total Pengeluaran: ${OwnerFormatters.rupiah(fin.totalPengeluaran)}")
            append("Selisih (Pemasukan - Pengeluaran): ${OwnerFormatters.rupiah(fin.selisih)}")
        }

        // Ringkasan Persediaan
        val inv = data.inventorySummary
        binding.tvDashInventorySummary.text = buildString {
            appendLine("Total Bahan Baku: ${inv.totalBahanBaku} item")
            appendLine("Mencapai/Di Bawah Minimum (≤ ${OwnerFormatters.number(inv.batasMinimum)}): ${inv.jumlahStokMinimum} item")
            appendLine("Hampir Minimum: ${inv.jumlahHampirMinimum} item")
            if (inv.attentionItems.isNotEmpty()) {
                appendLine()
                appendLine("Perlu Perhatian:")
                inv.attentionItems.forEach { item ->
                    appendLine("• ${item.namaBahan}: ${OwnerFormatters.number(item.stok)} ${item.satuan} (${item.statusLabel})")
                }
            } else if (inv.totalBahanBaku == 0) {
                append("\nBelum terdapat data bahan baku di database.")
            } else {
                append("\nSemua stok bahan baku dalam kondisi normal.")
            }
        }

        // Aktivitas Terbaru
        val act = data.recentActivities
        val sb = StringBuilder()
        if (act.transaksi.isNotEmpty()) {
            sb.appendLine("Transaksi Terbaru:")
            act.transaksi.forEach { tx ->
                sb.appendLine("• ${tx.nomorTransaksi} (${tx.jenis}) - ${OwnerFormatters.rupiah(tx.totalHarga)} [${OwnerFormatters.dateId(tx.tanggal)}]")
            }
        }
        if (act.produksi.isNotEmpty()) {
            if (sb.isNotEmpty()) sb.appendLine()
            sb.appendLine("Produksi Terbaru:")
            act.produksi.forEach { p ->
                sb.appendLine("• ${p.namaMenu} (${p.jumlahProduksi} porsi) [${OwnerFormatters.dateId(p.tanggal)}]")
            }
        }
        if (act.stok.isNotEmpty()) {
            if (sb.isNotEmpty()) sb.appendLine()
            sb.appendLine("Aktivitas Stok Terbaru:")
            act.stok.forEach { m ->
                val sign = if (m.tipe == "masuk") "+" else "-"
                sb.appendLine("• ${m.namaBahan}: $sign${OwnerFormatters.number(m.jumlah)} ${m.satuan} (${m.tipe.uppercase()}) [${OwnerFormatters.dateId(m.tanggal)}]")
            }
        }
        binding.tvDashRecentActivities.text =
            if (sb.isEmpty()) "Belum terdapat aktivitas pada periode ini." else sb.toString().trimEnd()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

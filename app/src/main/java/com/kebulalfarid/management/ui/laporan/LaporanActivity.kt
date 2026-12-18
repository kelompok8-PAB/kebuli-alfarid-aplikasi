package com.kebulalfarid.management.ui.laporan

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.R
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.databinding.ActivityLaporanBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class LaporanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLaporanBinding

    private var currentPeriod = "bulanan" // harian | bulanan | tahunan

    private val selectedCalendar: Calendar = Calendar.getInstance()
    private var selectedMonth: Int = Calendar.getInstance().get(Calendar.MONTH) // 0-11
    private var selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR)

    private val monthNames = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    private val localeId = Locale("id", "ID")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLaporanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackLaporan.setOnClickListener { finish() }

        setupSelectors()
        applyPeriodUi()

        binding.cgLaporanPeriod.setOnCheckedStateChangeListener { _, checkedIds ->
            currentPeriod = when {
                checkedIds.contains(R.id.chipHarian) -> "harian"
                checkedIds.contains(R.id.chipTahunan) -> "tahunan"
                else -> "bulanan"
            }
            applyPeriodUi()
            fetchLaporan()
        }

        binding.btnTampilkanLaporan.setOnClickListener { fetchLaporan() }
        binding.btnRetryLaporan.setOnClickListener { fetchLaporan() }

        fetchLaporan()
    }

    // ---------- Pemilih Periode ----------

    private fun setupSelectors() {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val years = (currentYear - 4..currentYear + 1).map { it.toString() }

        // Dropdown Bulan
        binding.actvBulanLaporan.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, monthNames)
        )
        binding.actvBulanLaporan.setText(monthNames[selectedMonth], false)
        binding.actvBulanLaporan.setOnItemClickListener { parent, _, position, _ ->
            selectedMonth = position
            binding.actvBulanLaporan.setText(parent.getItemAtPosition(position)?.toString(), false)
        }

        // Dropdown Tahun (mode Bulanan)
        binding.actvTahunBulanan.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, years)
        )
        binding.actvTahunBulanan.setText(selectedYear.toString(), false)
        binding.actvTahunBulanan.setOnItemClickListener { parent, _, position, _ ->
            selectedYear = parent.getItemAtPosition(position)?.toString()?.toIntOrNull() ?: selectedYear
            binding.actvTahunBulanan.setText(selectedYear.toString(), false)
        }

        // Dropdown Tahun (mode Tahunan)
        binding.actvTahunTahunan.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, years)
        )
        binding.actvTahunTahunan.setText(selectedYear.toString(), false)
        binding.actvTahunTahunan.setOnItemClickListener { parent, _, position, _ ->
            selectedYear = parent.getItemAtPosition(position)?.toString()?.toIntOrNull() ?: selectedYear
            binding.actvTahunTahunan.setText(selectedYear.toString(), false)
        }

        // Tanggal (mode Harian)
        updateTanggalDisplay()
        val openDatePicker = View.OnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    selectedCalendar.set(year, month, dayOfMonth)
                    updateTanggalDisplay()
                },
                selectedCalendar.get(Calendar.YEAR),
                selectedCalendar.get(Calendar.MONTH),
                selectedCalendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
        binding.etTanggalLaporan.setOnClickListener(openDatePicker)
        binding.tilTanggalLaporan.setEndIconOnClickListener(openDatePicker)
    }

    private fun updateTanggalDisplay() {
        binding.etTanggalLaporan.setText(
            SimpleDateFormat("dd MMMM yyyy", localeId).format(selectedCalendar.time)
        )
    }

    private fun applyPeriodUi() {
        binding.tilTanggalLaporan.visibility =
            if (currentPeriod == "harian") View.VISIBLE else View.GONE
        binding.layoutSelectorBulanan.visibility =
            if (currentPeriod == "bulanan") View.VISIBLE else View.GONE
        binding.tilTahunTahunan.visibility =
            if (currentPeriod == "tahunan") View.VISIBLE else View.GONE

        binding.tvPeriodeLabel.text = periodeLabel()
    }

    private fun periodeLabel(): String = when (currentPeriod) {
        "harian" -> SimpleDateFormat("dd MMMM yyyy", localeId).format(selectedCalendar.time)
        "tahunan" -> "Tahun $selectedYear"
        else -> "${monthNames[selectedMonth]} $selectedYear"
    }

    /** Hitung rentang tanggal (start_date s/d end_date) sesuai periode terpilih. */
    private fun dateRange(): Pair<String, String> {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return when (currentPeriod) {
            "harian" -> {
                val dateStr = format.format(selectedCalendar.time)
                dateStr to dateStr
            }
            "tahunan" -> {
                val start = Calendar.getInstance().apply {
                    set(selectedYear, Calendar.JANUARY, 1, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val end = Calendar.getInstance().apply {
                    set(selectedYear, Calendar.DECEMBER, 31, 23, 59, 59)
                    set(Calendar.MILLISECOND, 999)
                }
                format.format(start.time) to format.format(end.time)
            }
            else -> {
                val start = Calendar.getInstance().apply {
                    set(selectedYear, selectedMonth, 1, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val end = Calendar.getInstance().apply {
                    set(selectedYear, selectedMonth, 1, 23, 59, 59)
                    set(Calendar.MILLISECOND, 999)
                    set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                }
                format.format(start.time) to format.format(end.time)
            }
        }
    }

    // ---------- Ambil & Tampilkan Laporan ----------

    private fun fetchLaporan() {
        val (startDate, endDate) = dateRange()
        binding.tvPeriodeLabel.text = periodeLabel()
        binding.pbLaporan.visibility = View.VISIBLE
        binding.layoutErrorLaporan.visibility = View.GONE
        binding.btnTampilkanLaporan.isEnabled = false

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ApiClient.instance.getLaporanKeuangan(currentPeriod, startDate, endDate)
                withContext(Dispatchers.Main) {
                    binding.pbLaporan.visibility = View.GONE
                    binding.btnTampilkanLaporan.isEnabled = true

                    if (response.isSuccessful && response.body()?.success == true) {
                        renderLaporan(response.body()?.data)
                    } else {
                        showError("Gagal memuat laporan (kode ${response.code()}). Periksa koneksi lalu coba lagi.")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.pbLaporan.visibility = View.GONE
                    binding.btnTampilkanLaporan.isEnabled = true
                    showError("Gagal memuat laporan: ${e.localizedMessage}. Periksa koneksi internet lalu coba lagi.")
                }
            }
        }
    }

    private fun parseNum(obj: Any?): Double {
        return when (obj) {
            is Number -> obj.toDouble()
            is String -> obj.toDoubleOrNull() ?: 0.0
            else -> 0.0
        }
    }

    private fun renderLaporan(map: Map<String, Any>?) {
        val summary = map?.get("summary") as? Map<*, *>

        val laba = parseNum(summary?.get("laba_bersih"))
        var offlineTotal = parseNum(summary?.get("total_penjualan_offline"))
        var onlineTotal = parseNum(summary?.get("total_penjualan_online"))
        val totalPengeluaran = parseNum(summary?.get("total_pengeluaran"))

        val breakdownPenjualan = map?.get("breakdown_penjualan") as? List<*>
        val breakdownPengeluaran = map?.get("breakdown_pengeluaran") as? List<*>

        // Fallback: hitung offline/online dari breakdown bila summary tidak menyediakan
        if (offlineTotal == 0.0 && onlineTotal == 0.0 && !breakdownPenjualan.isNullOrEmpty()) {
            breakdownPenjualan.forEach { item ->
                if (item is Map<*, *>) {
                    val tipe = item["tipe_penjualan"]?.toString()?.lowercase() ?: ""
                    val tot = parseNum(item["total"])
                    if (tipe == "offline") offlineTotal += tot else onlineTotal += tot
                }
            }
        }

        binding.tvLabaBersih.text = formatRupiah(laba)
        binding.tvTotalPenjualanOffline.text = formatRupiah(offlineTotal)
        binding.tvTotalPenjualanOnline.text = formatRupiah(onlineTotal)
        binding.tvTotalPengeluaran.text = formatRupiah(totalPengeluaran)

        binding.tvBreakdownPenjualan.text = buildBreakdownPenjualan(breakdownPenjualan)
        binding.tvBreakdownPengeluaran.text = buildBreakdownPengeluaran(breakdownPengeluaran)
    }

    private fun buildBreakdownPenjualan(list: List<*>?): String {
        if (list.isNullOrEmpty()) return "Belum ada penjualan pada periode ini."

        val lines = mutableListOf<String>()
        list.forEach { item ->
            if (item is Map<*, *>) {
                val tipe = item["tipe_penjualan"]?.toString()?.lowercase() ?: "online"
                val tot = parseNum(item["total"])
                val count = (item["count"] as? Number)?.toInt() ?: (item["count"]?.toString()?.toIntOrNull() ?: 0)
                val label = when (tipe) {
                    "offline" -> "Offline (POS Kasir)"
                    "gofood" -> "GoFood"
                    "grabfood" -> "GrabFood"
                    "shopeefood" -> "ShopeeFood"
                    "online" -> "Online"
                    "lainnya" -> "Online Lainnya"
                    else -> tipe.replaceFirstChar { it.uppercase() }
                }
                lines.add("• $label: ${formatRupiah(tot)} ($count transaksi)")
            }
        }
        return if (lines.isEmpty()) "Belum ada penjualan pada periode ini." else lines.joinToString("\n")
    }

    private fun buildBreakdownPengeluaran(list: List<*>?): String {
        if (list.isNullOrEmpty()) return "Belum ada pengeluaran pada periode ini."

        val lines = mutableListOf<String>()
        list.forEach { item ->
            if (item is Map<*, *>) {
                val kategori = item["kategori"]?.toString() ?: "-"
                val tot = parseNum(item["total"])
                val count = (item["count"] as? Number)?.toInt() ?: (item["count"]?.toString()?.toIntOrNull() ?: 0)
                lines.add("• $kategori: ${formatRupiah(tot)} ($count catatan)")
            }
        }
        return if (lines.isEmpty()) "Belum ada pengeluaran pada periode ini." else lines.joinToString("\n")
    }

    private fun showError(message: String) {
        binding.tvErrorLaporan.text = message
        binding.layoutErrorLaporan.visibility = View.VISIBLE
        Toast.makeText(this, "Gagal memuat rekap laporan", Toast.LENGTH_SHORT).show()
    }

    private fun formatRupiah(value: Double): String {
        val format = NumberFormat.getNumberInstance(localeId)
        return "Rp ${format.format(value)}"
    }
}

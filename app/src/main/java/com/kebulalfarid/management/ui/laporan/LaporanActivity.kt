package com.kebulalfarid.management.ui.laporan

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.databinding.ActivityLaporanBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LaporanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLaporanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLaporanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fetchLaporan()
    }

    private fun fetchLaporan() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ApiClient.instance.getLaporanKeuangan(null, null)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        val summary = response.body()?.data?.get("summary") as? Map<*, *>
                        val laba = summary?.get("laba_bersih") ?: 0.0
                        val totalPenjualan = summary?.get("total_penjualan") ?: 0.0
                        val totalPengeluaran = summary?.get("total_pengeluaran") ?: 0.0
                        binding.tvLaporanContent.text = "Laporan Keuangan:\n\nTotal Penjualan: Rp $totalPenjualan\nTotal Pengeluaran: Rp $totalPengeluaran\nLaba Bersih: Rp $laba"
                    } else {
                        Toast.makeText(this@LaporanActivity, "Gagal memuat laporan", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@LaporanActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

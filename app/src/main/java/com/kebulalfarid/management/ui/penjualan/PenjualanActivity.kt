package com.kebulalfarid.management.ui.penjualan

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.databinding.ActivityPenjualanBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PenjualanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPenjualanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPenjualanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fetchPenjualan()
    }

    private fun fetchPenjualan() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ApiClient.instance.getTransaksi()
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        val data = response.body()?.data ?: emptyList()
                        val items = data.map { "${it.tipePenjualan.uppercase()} - Rp ${it.totalHarga} (${it.metodePembayaran}) - ${it.tanggal}" }
                        Toast.makeText(this@PenjualanActivity, "Loaded ${items.size} transaksi", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@PenjualanActivity, "Gagal memuat data penjualan", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@PenjualanActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

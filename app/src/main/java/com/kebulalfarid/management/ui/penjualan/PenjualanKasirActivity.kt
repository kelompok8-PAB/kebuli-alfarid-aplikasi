package com.kebulalfarid.management.ui.penjualan

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.R
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.databinding.ActivityPenjualanKasirBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PenjualanKasirActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPenjualanKasirBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPenjualanKasirBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackKasir.setOnClickListener { finish() }

        // Optional preset channel from intent
        when (intent.getStringExtra("CHANNEL")) {
            "gofood" -> binding.chipGoFood.isChecked = true
            "grabfood" -> binding.chipGrabFood.isChecked = true
            "shopeefood" -> binding.chipShopeeFood.isChecked = true
            else -> binding.chipOffline.isChecked = true
        }

        binding.btnSubmitTransaksi.setOnClickListener { submitTransaksi() }
    }

    private fun submitTransaksi() {
        val totalHargaStr = binding.etTotalHarga.text.toString().trim()
        val totalHarga = totalHargaStr.toDoubleOrNull()

        if (totalHargaStr.isEmpty() || totalHarga == null || totalHarga <= 0) {
            binding.tilTotalHarga.error = "Nominal total harus lebih besar dari 0"
            return
        } else {
            binding.tilTotalHarga.error = null
        }

        val tipePenjualan = when {
            binding.chipGoFood.isChecked -> "gofood"
            binding.chipGrabFood.isChecked -> "grabfood"
            binding.chipShopeeFood.isChecked -> "shopeefood"
            else -> "offline"
        }

        val metodePembayaran = when (binding.rgMetodePembayaran.checkedRadioButtonId) {
            R.id.rbQRIS -> "QRIS"
            R.id.rbTransfer -> "Transfer Bank"
            else -> "Cash"
        }

        val tanggalStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        val payload = mapOf<String, Any>(
            "tipe_penjualan" to tipePenjualan,
            "total_harga" to totalHarga,
            "metode_pembayaran" to metodePembayaran,
            "tanggal" to tanggalStr,
            "items" to listOf(
                mapOf(
                    "menu_id" to 1,
                    "jumlah" to 1,
                    "subtotal" to totalHarga
                )
            )
        )

        binding.btnSubmitTransaksi.isEnabled = false
        binding.pbKasir.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ApiClient.instance.addTransaksi(payload)
                withContext(Dispatchers.Main) {
                    binding.btnSubmitTransaksi.isEnabled = true
                    binding.pbKasir.visibility = View.GONE

                    if (response.isSuccessful && response.body()?.success == true) {
                        Toast.makeText(this@PenjualanKasirActivity, "Transaksi ${tipePenjualan.uppercase()} Berhasil!", Toast.LENGTH_LONG).show()
                        finish()
                    } else {
                        Toast.makeText(this@PenjualanKasirActivity, response.body()?.message ?: "Gagal menyimpan transaksi", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.btnSubmitTransaksi.isEnabled = true
                    binding.pbKasir.visibility = View.GONE
                    Toast.makeText(this@PenjualanKasirActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

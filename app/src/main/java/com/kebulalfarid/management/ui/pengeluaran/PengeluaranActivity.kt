package com.kebulalfarid.management.ui.pengeluaran

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.R
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.databinding.ActivityPengeluaranBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PengeluaranActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPengeluaranBinding
    private var selectedReceiptUri: Uri? = null
    private var selectedReceiptPath: String? = null

    private val pickImageLauncher = registerForActivityResult(
        object : ActivityResultContracts.GetContent() { uri: Uri? ->
            uri?.let {
                selectedReceiptUri = it
                selectedReceiptPath = "receipts/${System.currentTimeMillis()}.jpg"
                runOnUiThread {
                    Toast.makeText(this, "Gambar terpilih, proses upload...", Toast.LENGTH_SHORT).show()
                }
            }
        },
        object : ActivityResultContracts.Int() {}
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPengeluaranBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackPengeluaran.setOnClickListener { finish() }
        binding.btnPickReceiptProof.setOnClickListener { pickImageLauncher.launch("image/*") }

        setupKategoriDropdown()

        fetchPengeluaran()
    }

    private fun setupKategoriDropdown() {
        val kategoriList = listOf(
            "Bahan Baku",
            "Operasional",
            "Gaji",
            "Sewa",
            "Utilitas",
            "Lainnya"
        )
        val adapterKategori = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            kategoriList
        )
        binding.actvKategoriPengeluaran.setAdapter(adapterKategori)
    }

    private fun savePengeluaran() {
        val kategori = binding.actvKategoriPengeluaran.text.toString().trim()
        val keterangan = binding.etKeteranganPengeluaran.text.toString().trim()
        val jumlahStr = binding.etJumlahPengeluaran.text.toString().trim()
        val jumlah = jumlahStr.toDoubleOrNull()

        if (kategori.isEmpty()) {
            binding.tilKategoriPengeluaran.error = "Pilih kategori pengeluaran"
            return
        } else {
            binding.tilKategoriPengeluaran.error = null
        }

        if (keterangan.isEmpty() || jumlah == null || jumlah <= 0) {
            Toast.makeText(this, "Mohon lengkapi keterangan dan nominal pengeluaran", Toast.LENGTH_SHORT).show()
            return
        }

        val tanggalStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        // Jika user sudah memilih gambar, simpan path sementara
        var buktiPath: String? = null
        if (selectedReceiptUri != null) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val response = ApiClient.instance.addTransaksi(payload) // placeholder, gunakan endpoint upload
                    // Simpan path sementara
                    selectedReceiptPath = "receipts/${System.currentTimeMillis()}.jpg"
                    runOnUiThread {
                        Toast.makeText(this, "Bukti disimpan di path: $selectedReceiptPath", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    runOnUiThread {
                        Toast.makeText(this, "Gagal proses bukti: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        val payload = mapOf<String, Any>(
            "kategori" to kategori,
            "keterangan" to keterangan,
            "jumlah" to jumlah,
            "tanggal" to tanggalStr,
            "bukti_path" to selectedReceiptPath
        )

        binding.btnSavePengeluaran.isEnabled = false
        binding.pbPengeluaran.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ApiClient.instance.addPengeluaran(payload)
                withContext(Dispatchers.Main) {
                    binding.btnSavePengeluaran.isEnabled = true
                    binding.pbPengeluaran.visibility = View.GONE

                    if (response.isSuccessful && response.body()?.success == true) {
                        Toast.makeText(this@PengeluaranActivity, "Pengeluaran berhasil disimpan", Toast.LENGTH_SHORT).show()
                        binding.actvKategoriPengeluaran.text?.clear()
                        binding.etKeteranganPengeluaran.text?.clear()
                        binding.etJumlahPengeluaran.text?.clear()
                        selectedReceiptUri = null
                        selectedReceiptPath = null
                        binding.btnPickReceiptProof.text = "Unggah Bukti Struk / Nota (Opsional)"
                        fetchPengeluaran()
                    } else {
                        Toast.makeText(this@PengeluaranActivity, response.body()?.message ?: "Gagal menyimpan pengeluaran", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.btnSavePengeluaran.isEnabled = true
                    binding.pbPengeluaran.visibility = View.GONE
                    Toast.makeText(this@PengeluaranActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun fetchPengeluaran() {
        binding.pbPengeluaran.visibility = View.VISIBLE
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ApiClient.instance.getPengeluaran()
                withContext(Dispatchers.Main) {
                    binding.pbPengeluaran.visibility = View.GONE
                    if (response.isSuccessful && response.body()?.success == true) {
                        val data = response.body()?.data ?: emptyList()
                        // Tampilkan URL bukti jika ada
                        val items = data.map { pengeluaran ->
                            val buktiUrl = (pengeluaran as? Map<*, *>)?.get("bukti_url")?.toString()
                                ?: (pengeluaran.bukti_url ?: null)
                            "$it (Bukti: $buktiUrl)"
                        }
                        Toast.makeText(this@PengeluaranActivity, "Dimuat ${data.size} data pengeluaran", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@PengeluaranActivity, "Gagal memuat data pengeluaran", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.pbPengeluaran.visibility = View.GONE
                    Toast.makeText(this@PengeluaranActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

package com.kebulalfarid.management.ui.pengeluaran

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.data.remote.PengeluaranRequest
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
    private lateinit var adapter: PengeluaranAdapter

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedReceiptUri = it
            selectedReceiptPath = "receipts/${System.currentTimeMillis()}.jpg"
            runOnUiThread {
                Toast.makeText(this@PengeluaranActivity, "Gambar terpilih", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPengeluaranBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackPengeluaran.setOnClickListener { finish() }
        binding.btnPickReceiptProof.setOnClickListener { pickImageLauncher.launch("image/*") }
        binding.btnSavePengeluaran.setOnClickListener { savePengeluaran() }

        setupKategoriDropdown()
        setupRecyclerView()

        fetchPengeluaran()
    }

    private fun setupRecyclerView() {
        adapter = PengeluaranAdapter(emptyList()) { url ->
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            try {
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Tidak dapat membuka gambar: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
        binding.rvPengeluaran.layoutManager = LinearLayoutManager(this)
        binding.rvPengeluaran.adapter = adapter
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

        val request = PengeluaranRequest(
            kategori = kategori,
            keterangan = keterangan,
            jumlah = jumlah,
            tanggal = tanggalStr,
            bukti_path = selectedReceiptPath
        )

        binding.btnSavePengeluaran.isEnabled = false
        binding.pbPengeluaran.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ApiClient.instance.addPengeluaran(request)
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
                        adapter.updateData(data)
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

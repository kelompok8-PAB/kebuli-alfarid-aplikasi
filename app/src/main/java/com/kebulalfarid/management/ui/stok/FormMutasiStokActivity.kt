package com.kebulalfarid.management.ui.stok

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.data.model.BahanBaku
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.databinding.ActivityFormMutasiStokBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class FormMutasiStokActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFormMutasiStokBinding
    private val viewModel: StokViewModel by viewModels()
    private var bahanBakuList: List<BahanBaku> = emptyList()
    private var tipeMutasi: String = "masuk"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormMutasiStokBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tipeMutasi = intent.getStringExtra("tipe") ?: "masuk"
        binding.tvTitleMutasi.text = if (tipeMutasi == "masuk") "Stok Masuk" else "Stok Keluar"

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        binding.etTanggalMutasi.setText(dateFormat.format(Date()))

        loadBahanBaku()

        binding.btnSaveMutasi.setOnClickListener {
            val selectedPos = binding.spinnerBahanBaku.selectedItemPosition
            if (bahanBakuList.isEmpty() || selectedPos < 0 || selectedPos >= bahanBakuList.size) {
                Toast.makeText(this, "Pilih bahan baku yang valid", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val selectedBahan = bahanBakuList[selectedPos]

            val jumlahStr = binding.etJumlahStok.text.toString().trim()
            val tanggal = binding.etTanggalMutasi.text.toString().trim()
            val ket = binding.etKeteranganMutasi.text.toString().trim()

            if (jumlahStr.isEmpty() || tanggal.isEmpty()) {
                Toast.makeText(this, "Jumlah dan tanggal harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val jumlah = jumlahStr.toDoubleOrNull() ?: 0.0

            viewModel.addMutasiStok(selectedBahan.id.toLong(), jumlah, tipeMutasi, ket, tanggal)
        }

        viewModel.actionStatus.observe(this) { (success, message) ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            if (success) {
                finish()
            }
        }
    }

    private fun loadBahanBaku() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val api = ApiClient.instance
                val response = api.getBahanBaku()
                if (response.isSuccessful && response.body()?.success == true) {
                    bahanBakuList = response.body()?.data ?: emptyList()
                    withContext(Dispatchers.Main) {
                        val adapter = ArrayAdapter(
                            this@FormMutasiStokActivity,
                            android.R.layout.simple_spinner_item,
                            bahanBakuList.map { "${it.namaBahan} (${it.satuan})" }
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        binding.spinnerBahanBaku.adapter = adapter
                    }
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}

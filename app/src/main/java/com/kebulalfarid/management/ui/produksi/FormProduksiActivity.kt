package com.kebulalfarid.management.ui.produksi

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.kebulalfarid.management.data.model.Menu
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.databinding.ActivityFormProduksiBinding
import com.kebulalfarid.management.utils.ApiErrorUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class FormProduksiActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFormProduksiBinding
    private val viewModel: ProduksiViewModel by viewModels()
    private var menuList: List<Menu> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormProduksiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackFormProduksi.setOnClickListener { finish() }

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        binding.etTanggal.setText(dateFormat.format(Date()))

        loadMenus()

        binding.btnSaveProduksi.setOnClickListener {
            val selectedPosition = binding.spinnerMenu.selectedItemPosition
            if (menuList.isEmpty() || selectedPosition < 0 || selectedPosition >= menuList.size) {
                Toast.makeText(this, "Pilih menu yang valid", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val selectedMenu = menuList[selectedPosition]

            val jumlahStr = binding.etJumlahProduksi.text.toString().trim()
            val tanggal = binding.etTanggal.text.toString().trim()
            val keterangan = binding.etKeterangan.text.toString().trim()

            if (jumlahStr.isEmpty() || tanggal.isEmpty()) {
                Toast.makeText(this, "Jumlah dan tanggal harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val jumlah = jumlahStr.toIntOrNull()
            if (jumlah == null || jumlah <= 0) {
                Toast.makeText(this, "Jumlah produksi harus berupa angka lebih dari 0", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.addProduksi(selectedMenu.id.toLong(), jumlah, tanggal, keterangan)
        }

        viewModel.actionStatus.observe(this) { (success, message) ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            if (success) {
                finish()
            }
        }
    }

    private fun loadMenus() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val api = ApiClient.instance
                val response = api.getMenu()
                if (response.isSuccessful && response.body()?.success == true) {
                    menuList = response.body()?.data ?: emptyList()
                    withContext(Dispatchers.Main) {
                        val adapter = ArrayAdapter(
                            this@FormProduksiActivity,
                            android.R.layout.simple_spinner_item,
                            menuList.map { it.namaMenu }
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        binding.spinnerMenu.adapter = adapter
                    }
                } else {
                    val msg = response.body()?.message
                        ?: ApiErrorUtils.parseMessage(response, "Gagal memuat daftar menu")
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@FormProduksiActivity, msg, Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@FormProduksiActivity,
                        e.localizedMessage ?: "Gagal memuat daftar menu",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}

package com.kebulalfarid.management.ui.menu

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.databinding.ActivityFormMenuBinding

class FormMenuActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFormMenuBinding
    private val viewModel: MenuViewModel by viewModels()
    private var menuId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackFormMenu.setOnClickListener { finish() }

        menuId = intent.getLongExtra("menu_id", -1L)
        if (menuId != -1L) {
            binding.etNamaMenu.setText(intent.getStringExtra("nama_menu") ?: "")
            binding.etHarga.setText(intent.getDoubleExtra("harga", 0.0).toString())
            binding.etKategori.setText(intent.getStringExtra("kategori") ?: "")
            binding.btnSaveMenu.text = "Update Menu"
        }

        binding.btnSaveMenu.setOnClickListener {
            val nama = binding.etNamaMenu.text.toString().trim()
            val hargaStr = binding.etHarga.text.toString().trim()
            val kategori = binding.etKategori.text.toString().trim()

            if (nama.isEmpty() || hargaStr.isEmpty() || kategori.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val harga = hargaStr.toDoubleOrNull()
            if (harga == null || harga < 0.0) {
                Toast.makeText(this, "Harga harus berupa angka >= 0", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (menuId == -1L) {
                viewModel.addMenu(nama, harga, kategori)
            } else {
                viewModel.updateMenu(menuId, nama, harga, kategori)
            }
        }

        viewModel.actionStatus.observe(this) { (success, message) ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            if (success) {
                finish()
            }
        }
    }
}

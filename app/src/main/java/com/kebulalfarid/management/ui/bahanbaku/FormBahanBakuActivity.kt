package com.kebulalfarid.management.ui.bahanbaku

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.databinding.ActivityFormBahanBakuBinding

class FormBahanBakuActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFormBahanBakuBinding
    private val viewModel: BahanBakuViewModel by viewModels()
    private var bahanId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormBahanBakuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackFormBahan.setOnClickListener { finish() }

        bahanId = intent.getLongExtra("id", -1L)
        if (bahanId != -1L) {
            binding.etNamaBahan.setText(intent.getStringExtra("nama") ?: "")
            binding.etSatuan.setText(intent.getStringExtra("satuan") ?: "")
            binding.etStok.setText(intent.getDoubleExtra("stok", 0.0).toString())
            binding.etStokMinimum.setText(intent.getDoubleExtra("stok_minimum", 5.0).toString())
            binding.btnSaveBahanBaku.text = "Update Bahan Baku"
        } else {
            binding.etStokMinimum.setText("5")
        }

        binding.btnSaveBahanBaku.setOnClickListener {
            val nama = binding.etNamaBahan.text.toString().trim()
            val satuan = binding.etSatuan.text.toString().trim()
            val stokStr = binding.etStok.text.toString().trim()
            val stokMinStr = binding.etStokMinimum.text.toString().trim()

            if (nama.isEmpty() || satuan.isEmpty() || stokStr.isEmpty() || stokMinStr.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi dengan benar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val stok = stokStr.toDoubleOrNull()
            val stokMin = stokMinStr.toDoubleOrNull()
            if (stok == null || stok < 0.0 || stokMin == null || stokMin < 0.0) {
                Toast.makeText(this, "Stok dan batas minimum harus berupa angka >= 0", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (bahanId == -1L) {
                viewModel.addBahanBaku(nama, satuan, stok, stokMin)
            } else {
                viewModel.updateBahanBaku(bahanId, nama, satuan, stok, stokMin)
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

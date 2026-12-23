package com.kebulalfarid.management.ui.stok

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.kebulalfarid.management.databinding.ActivityMutasiStokBinding

class MutasiStokActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMutasiStokBinding
    private val viewModel: StokViewModel by viewModels()
    private lateinit var adapter: StokAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMutasiStokBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackMutasi.setOnClickListener { finish() }

        adapter = StokAdapter(emptyList())
        binding.rvMutasiStok.layoutManager = LinearLayoutManager(this)
        binding.rvMutasiStok.adapter = adapter

        binding.btnStokMasuk.setOnClickListener {
            val intent = Intent(this, FormMutasiStokActivity::class.java)
            intent.putExtra("tipe", "masuk")
            startActivity(intent)
        }

        binding.btnStokKeluar.setOnClickListener {
            val intent = Intent(this, FormMutasiStokActivity::class.java)
            intent.putExtra("tipe", "keluar")
            startActivity(intent)
        }

        viewModel.mutasiList.observe(this) { list ->
            adapter.updateData(list)
        }

        viewModel.actionStatus.observe(this) { (_, message) ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.fetchMutasiStok()
    }
}

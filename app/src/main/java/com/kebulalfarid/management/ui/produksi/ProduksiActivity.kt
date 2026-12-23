package com.kebulalfarid.management.ui.produksi

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.kebulalfarid.management.databinding.ActivityProduksiBinding

class ProduksiActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProduksiBinding
    private val viewModel: ProduksiViewModel by viewModels()
    private lateinit var adapter: ProduksiAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProduksiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackProduksi.setOnClickListener { finish() }

        adapter = ProduksiAdapter(emptyList())
        binding.rvProduksi.layoutManager = LinearLayoutManager(this)
        binding.rvProduksi.adapter = adapter

        binding.btnAddProduksi.setOnClickListener {
            startActivity(Intent(this, FormProduksiActivity::class.java))
        }

        viewModel.produksiList.observe(this) { list ->
            adapter.updateData(list)
        }

        viewModel.actionStatus.observe(this) { (_, message) ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.fetchProduksi()
    }
}

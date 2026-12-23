package com.kebulalfarid.management.ui.bahanbaku

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.kebulalfarid.management.databinding.ActivityBahanBakuBinding

class BahanBakuActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBahanBakuBinding
    private val viewModel: BahanBakuViewModel by viewModels()
    private lateinit var adapter: BahanBakuAdapter
    private var filterStokMinimumOnly: Boolean = false
    private var hasShownLowStockNotice: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBahanBakuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackBahan.setOnClickListener { finish() }

        filterStokMinimumOnly = intent.getBooleanExtra(EXTRA_FILTER_STOK_MINIMUM, false)

        adapter = BahanBakuAdapter(
            emptyList(),
            onEdit = { item ->
                val intent = Intent(this, FormBahanBakuActivity::class.java)
                intent.putExtra("id", item.id.toLong())
                intent.putExtra("nama", item.namaBahan)
                intent.putExtra("satuan", item.satuan)
                intent.putExtra("stok", item.stok)
                intent.putExtra("stok_minimum", item.stokMinimum)
                startActivity(intent)
            },
            onDelete = { item ->
                AlertDialog.Builder(this)
                    .setTitle("Hapus Bahan Baku")
                    .setMessage("Yakin ingin menghapus \"${item.namaBahan}\"?")
                    .setPositiveButton("Hapus") { _, _ ->
                        viewModel.deleteBahanBaku(item.id.toLong())
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        )

        binding.rvBahanBaku.layoutManager = LinearLayoutManager(this)
        binding.rvBahanBaku.adapter = adapter

        binding.btnAddBahanBaku.setOnClickListener {
            startActivity(Intent(this, FormBahanBakuActivity::class.java))
        }

        viewModel.bahanBakuList.observe(this) { list ->
            val lowStockList = list.filter { it.isStokMinimum }
            val displayed = if (filterStokMinimumOnly) lowStockList else list
            adapter.updateData(displayed)

            if (lowStockList.isNotEmpty() && !hasShownLowStockNotice) {
                hasShownLowStockNotice = true
                Toast.makeText(
                    this,
                    "Peringatan: ${lowStockList.size} bahan baku mencapai batas stok minimum!",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        viewModel.actionStatus.observe(this) { (_, message) ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        hasShownLowStockNotice = false
        viewModel.fetchBahanBaku()
    }

    companion object {
        const val EXTRA_FILTER_STOK_MINIMUM = "filter_stok_minimum"
    }
}

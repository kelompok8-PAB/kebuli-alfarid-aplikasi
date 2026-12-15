package com.kebulalfarid.management.ui.bahanbaku

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.kebulalfarid.management.databinding.ActivityBahanBakuBinding

class BahanBakuActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBahanBakuBinding
    private val viewModel: BahanBakuViewModel by viewModels()
    private lateinit var adapter: BahanBakuAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBahanBakuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = BahanBakuAdapter(emptyList(),
            onEdit = { item ->
                val intent = Intent(this, FormBahanBakuActivity::class.java)
                intent.putExtra("id", item.id.toLong())
                intent.putExtra("nama", item.namaBahan)
                intent.putExtra("satuan", item.satuan)
                intent.putExtra("stok", item.stok)
                intent.putExtra("stok_minimum", 5.0)
                startActivity(intent)
            },
            onDelete = { item ->
                viewModel.deleteBahanBaku(item.id.toLong())
            }
        )

        binding.rvBahanBaku.layoutManager = LinearLayoutManager(this)
        binding.rvBahanBaku.adapter = adapter

        binding.btnAddBahanBaku.setOnClickListener {
            startActivity(Intent(this, FormBahanBakuActivity::class.java))
        }

        viewModel.bahanBakuList.observe(this) { list ->
            adapter.updateData(list)
        }

        viewModel.actionStatus.observe(this) { (_, message) ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.fetchBahanBaku()
    }
}

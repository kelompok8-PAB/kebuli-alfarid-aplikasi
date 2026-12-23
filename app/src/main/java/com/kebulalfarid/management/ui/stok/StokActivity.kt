package com.kebulalfarid.management.ui.stok

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.kebulalfarid.management.databinding.ActivityStokBinding
import com.kebulalfarid.management.ui.bahanbaku.BahanBakuViewModel

class StokActivity : AppCompatActivity() {
    private lateinit var binding: ActivityStokBinding
    private val viewModel: BahanBakuViewModel by viewModels()
    private lateinit var adapter: StokOpnameAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStokBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackStok.setOnClickListener { finish() }

        adapter = StokOpnameAdapter(
            emptyList(),
            onStokMasuk = { bahan ->
                val intent = Intent(this, FormMutasiStokActivity::class.java).apply {
                    putExtra("tipe", "masuk")
                    putExtra("bahan_id", bahan.id.toLong())
                }
                startActivity(intent)
            },
            onStokKeluar = { bahan ->
                val intent = Intent(this, FormMutasiStokActivity::class.java)
                intent.putExtra("fitur", "keluar")
                intent.putExtra("bahan_id", bahan.id.toLong())
            }
        )

        // Fix lambda for onStokKeluar
        adapter = StokOpnameAdapter(
            emptyList(),
            onStokMasuk = { bahan ->
                val intent = Intent(this, FormMutasiStokActivity::class.java).apply {
                    putExtra("tipe", "masuk")
                    putExtra("bahan_id", bahan.id.toLong())
                }
                startActivity(intent)
            },
            onStokKeluar = { bahan ->
                val intent = Intent(this, FormMutasiStokActivity::class.java).apply {
                    putExtra("tipe", "keluar")
                    putExtra("bahan_id", bahan.id.toLong())
                }
                startActivity(intent)
            }
        )

        binding.rvStok.layoutManager = LinearLayoutManager(this)
        binding.rvStok.adapter = adapter

        viewModel.bahanBakuList.observe(this) { list ->
            adapter.updateData(list)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.fetchBahanBaku()
    }
}

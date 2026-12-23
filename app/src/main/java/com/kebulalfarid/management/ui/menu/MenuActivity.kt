package com.kebulalfarid.management.ui.menu

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.kebulalfarid.management.databinding.ActivityMenuBinding

class MenuActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMenuBinding
    private val viewModel: MenuViewModel by viewModels()
    private lateinit var adapter: MenuAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackMenu.setOnClickListener { finish() }

        adapter = MenuAdapter(
            emptyList(),
            onEdit = { item ->
                val intent = Intent(this, FormMenuActivity::class.java)
                intent.putExtra("menu_id", item.id.toLong())
                intent.putExtra("nama_menu", item.namaMenu)
                intent.putExtra("harga", item.harga)
                intent.putExtra("kategori", item.kategori)
                startActivity(intent)
            },
            onDelete = { item ->
                AlertDialog.Builder(this)
                    .setTitle("Hapus Menu")
                    .setMessage("Yakin ingin menghapus menu \"${item.namaMenu}\"?")
                    .setPositiveButton("Hapus") { _, _ ->
                        viewModel.deleteMenu(item.id.toLong())
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        )

        binding.rvMenu.layoutManager = LinearLayoutManager(this)
        binding.rvMenu.adapter = adapter

        binding.btnAddMenu.setOnClickListener {
            startActivity(Intent(this, FormMenuActivity::class.java))
        }

        viewModel.menuList.observe(this) { list ->
            adapter.updateData(list)
        }

        viewModel.actionStatus.observe(this) { (_, message) ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.fetchMenu()
    }
}

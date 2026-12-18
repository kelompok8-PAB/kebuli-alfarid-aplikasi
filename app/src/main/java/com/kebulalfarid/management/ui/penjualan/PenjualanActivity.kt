package com.kebulalfarid.management.ui.penjualan

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.kebulalfarid.management.data.model.Transaksi
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.databinding.ActivityPenjualanBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

class PenjualanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPenjualanBinding
    private lateinit var adapter: PenjualanAdapter

    // Semua transaksi yang dimuat dari server, dipisah per tab secara lokal
    private var allTransaksi: List<Transaksi> = emptyList()

    // Tab 0 = Offline, Tab 1 = Online (GoFood/GrabFood/ShopeeFood)
    private var selectedTabPosition = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPenjualanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = PenjualanAdapter()
        binding.rvPenjualan.layoutManager = LinearLayoutManager(this)
        binding.rvPenjualan.adapter = adapter

        binding.btnBackPenjualan.setOnClickListener { finish() }

        binding.tabLayoutPenjualan.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                selectedTabPosition = tab?.position ?: 0
                applyFilter()
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        fetchPenjualan()
    }

    override fun onResume() {
        super.onResume()
        // Muat ulang agar transaksi terbaru dari kasir langsung terlihat
        if (::adapter.isInitialized) {
            fetchPenjualan()
        }
    }

    private fun fetchPenjualan() {
        binding.pbPenjualan.visibility = View.VISIBLE
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ApiClient.instance.getTransaksi()
                withContext(Dispatchers.Main) {
                    binding.pbPenjualan.visibility = View.GONE
                    if (response.isSuccessful && response.body()?.success == true) {
                        allTransaksi = response.body()?.data ?: emptyList()
                        applyFilter()
                    } else {
                        Toast.makeText(this@PenjualanActivity, "Gagal memuat data penjualan", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.pbPenjualan.visibility = View.GONE
                    Toast.makeText(this@PenjualanActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun applyFilter() {
        val filtered = if (selectedTabPosition == 0) {
            // Tab Offline: hanya penjualan offline (POS kasir)
            allTransaksi.filter { it.tipePenjualan.equals("offline", ignoreCase = true) }
        } else {
            // Tab Online: GoFood, GrabFood, ShopeeFood
            allTransaksi.filter { !it.tipePenjualan.equals("offline", ignoreCase = true) }
        }

        adapter.submitList(filtered)

        val totalTab = filtered.sumOf { it.totalHarga }
        val labelTab = if (selectedTabPosition == 0) "Offline" else "Online"
        binding.tvTotalPenjualanTab.text =
            "Total Penjualan $labelTab: ${formatRupiah(totalTab)} (${filtered.size} transaksi)"

        binding.tvEmptyPenjualan.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun formatRupiah(value: Double): String {
        val format = NumberFormat.getNumberInstance(Locale("id", "ID"))
        return "Rp ${format.format(value)}"
    }
}

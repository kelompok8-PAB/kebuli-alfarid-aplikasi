package com.kebulalfarid.management.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.databinding.ActivityDashboardBinding
import com.kebulalfarid.management.ui.auth.LoginActivity
import com.kebulalfarid.management.ui.bahanbaku.BahanBakuActivity
import com.kebulalfarid.management.ui.laporan.LaporanActivity
import com.kebulalfarid.management.ui.menu.MenuActivity
import com.kebulalfarid.management.ui.pemasukan.PemasukanActivity
import com.kebulalfarid.management.ui.pengeluaran.PengeluaranActivity
import com.kebulalfarid.management.ui.penjualan.PenjualanActivity
import com.kebulalfarid.management.ui.produksi.DashboardProduksiActivity
import com.kebulalfarid.management.ui.produksi.ProduksiActivity
import com.kebulalfarid.management.ui.profile.ProfileActivity
import com.kebulalfarid.management.ui.stok.MutasiStokActivity
import com.kebulalfarid.management.ui.stok.StokActivity
import com.kebulalfarid.management.utils.SessionManager

class DashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        val role = sessionManager.fetchUserRole() ?: "staff_keuangan"
        if (role == "owner") {
            startActivity(Intent(this, com.kebulalfarid.management.ui.owner.OwnerMainActivity::class.java))
            finish()
            return
        }
        val userName = sessionManager.fetchUserName() ?: "User"

        val menuItems = getMenuItemsForRole(role)

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, menuItems.map { it.first })
        binding.gvDashboard.adapter = adapter

        binding.gvDashboard.setOnItemClickListener { _, _, position, _ ->
            val selectedMenu = menuItems[position]
            selectedMenu.second.invoke()
        }
    }

    private fun getMenuItemsForRole(role: String): List<Pair<String, () -> Unit>> {
        val list = mutableListOf<Pair<String, () -> Unit>>()

        when (role) {
            "super_admin" -> {
                list.add(Pair("Manajemen Akun User", { 
                    Toast.makeText(this, "Fitur Manajemen Akun User (Super Admin)", Toast.LENGTH_SHORT).show()
                }))
                list.add(Pair("System Maintenance", { 
                    Toast.makeText(this, "Fitur System Maintenance", Toast.LENGTH_SHORT).show()
                }))
            }
            "owner" -> {
                list.add(Pair("Laporan Keuangan", { startActivity(Intent(this, LaporanActivity::class.java)) }))
                list.add(Pair("Riwayat Penjualan", { startActivity(Intent(this, PenjualanActivity::class.java)) }))
            }
            "staff_keuangan" -> {
                list.add(Pair("Penjualan Offline", { startActivity(Intent(this, PenjualanActivity::class.java)) }))
                list.add(Pair("Penjualan Online", { startActivity(Intent(this, PenjualanActivity::class.java)) }))
                list.add(Pair("Riwayat Penjualan & Detail", { startActivity(Intent(this, PenjualanActivity::class.java)) }))
                list.add(Pair("Pemasukan Lain", { startActivity(Intent(this, PemasukanActivity::class.java)) }))
                list.add(Pair("Pengeluaran Harian & Kategori", { startActivity(Intent(this, PengeluaranActivity::class.java)) }))
                list.add(Pair("Laporan Keuangan", { startActivity(Intent(this, LaporanActivity::class.java)) }))
            }
            "staff_produksi" -> {
                list.add(Pair("Dashboard Produksi", { startActivity(Intent(this, DashboardProduksiActivity::class.java)) }))
                list.add(Pair("Bahan Baku", { startActivity(Intent(this, BahanBakuActivity::class.java)) }))
                list.add(Pair("Manajemen Stok", { startActivity(Intent(this, StokActivity::class.java)) }))
                list.add(Pair("Mutasi Stok (Masuk/Keluar)", { startActivity(Intent(this, MutasiStokActivity::class.java)) }))
                list.add(Pair("Manajemen Menu", { startActivity(Intent(this, MenuActivity::class.java)) }))
                list.add(Pair("Pencatatan Produksi", { startActivity(Intent(this, ProduksiActivity::class.java)) }))
            }
        }

        // Common for all
        list.add(Pair("Profil", { startActivity(Intent(this, ProfileActivity::class.java)) }))
        list.add(Pair("Logout", {
            sessionManager.clearSession()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }))

        return list
    }
}

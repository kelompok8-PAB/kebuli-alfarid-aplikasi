package com.kebulalfarid.management.ui.dashboard

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.kebulalfarid.management.ui.admin.UserManagementActivity
import com.kebulalfarid.management.ui.auth.LoginActivity
import com.kebulalfarid.management.ui.bahanbaku.BahanBakuActivity
import com.kebulalfarid.management.ui.laporan.LaporanActivity
import com.kebulalfarid.management.ui.menu.MenuActivity
import com.kebulalfarid.management.ui.pengeluaran.PengeluaranActivity
import com.kebulalfarid.management.ui.penjualan.PenjualanActivity
import com.kebulalfarid.management.ui.penjualan.PenjualanKasirActivity
import com.kebulalfarid.management.ui.produksi.DashboardProduksiActivity
import com.kebulalfarid.management.ui.produksi.ProduksiActivity
import com.kebulalfarid.management.ui.profile.ProfileActivity
import com.kebulalfarid.management.ui.stok.MutasiStokActivity
import com.kebulalfarid.management.ui.stok.StokActivity
import com.kebulalfarid.management.utils.SessionManager
import com.kebulalfarid.management.databinding.ActivityDashboardBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        setupDashboard()
    }

    override fun onResume() {
        super.onResume()
        setupDashboard()
    }

    private fun setupDashboard() {
        val role = sessionManager.fetchUserRole() ?: "staff_keuangan"
        if (role == "owner") {
            try {
                startActivity(Intent(this, com.kebulalfarid.management.ui.owner.OwnerMainActivity::class.java))
                finish()
                return
            } catch (e: Exception) {
                // Fallback if OwnerMainActivity not found
            }
        }
        val userName = sessionManager.fetchUserName() ?: "User"

        // Update Header
        binding.headerUser.tvGreeting.text = "Selamat Datang,"
        binding.headerUser.tvUserNameHeader.text = userName
        binding.headerUser.tvRoleBadge.text = role.uppercase().replace("_", " ")
        binding.headerUser.tvHeaderDate.text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())

        val menuItems = getMenuItemsForRole(role)

        binding.rvDashboardMenu.layoutManager = GridLayoutManager(this, 2)
        binding.rvDashboardMenu.adapter = DashboardMenuAdapter(menuItems)
    }

    private fun getMenuItemsForRole(role: String): List<MenuItemData> {
        val list = mutableListOf<MenuItemData>()

        when (role) {
            "super_admin" -> {
                list.add(MenuItemData(
                    title = "Manajemen Akun User",
                    subtitle = "CRUD Akun & Hak Akses",
                    iconResId = android.R.drawable.ic_menu_myplaces
                ) { startActivity(Intent(this, UserManagementActivity::class.java)) })
            }
            "owner" -> {
                list.add(MenuItemData(
                    title = "Laporan Keuangan",
                    subtitle = "Rekap Laba / Rugi",
                    iconResId = android.R.drawable.ic_menu_sort_by_size
                ) { startActivity(Intent(this, LaporanActivity::class.java)) })
                
                list.add(MenuItemData(
                    title = "Riwayat Penjualan",
                    subtitle = "Lihat Semua Transaksi",
                    iconResId = android.R.drawable.ic_menu_recent_history
                ) { startActivity(Intent(this, PenjualanActivity::class.java)) })
            }
            "staff_keuangan" -> {
                list.add(MenuItemData(
                    title = "Penjualan Offline",
                    subtitle = "POS Kasir Langsung di Toko",
                    iconResId = android.R.drawable.ic_menu_add
                ) {
                    val intent = Intent(this, PenjualanKasirActivity::class.java).apply {
                        putExtra("MODE", "offline")
                    }
                    startActivity(intent)
                })

                list.add(MenuItemData(
                    title = "Penjualan Online",
                    subtitle = "GoFood, GrabFood, ShopeeFood",
                    iconResId = android.R.drawable.ic_menu_send
                ) {
                    val intent = Intent(this, PenjualanKasirActivity::class.java).apply {
                        putExtra("MODE", "online")
                    }
                    startActivity(intent)
                })

                list.add(MenuItemData(
                    title = "Riwayat Penjualan",
                    subtitle = "Detail & Filter Transaksi",
                    iconResId = android.R.drawable.ic_menu_recent_history
                ) { startActivity(Intent(this, PenjualanActivity::class.java)) })

                list.add(MenuItemData(
                    title = "Pengeluaran Harian",
                    subtitle = "Operasional & Kategori",
                    iconResId = android.R.drawable.ic_menu_delete
                ) { startActivity(Intent(this, PengeluaranActivity::class.java)) })

                list.add(MenuItemData(
                    title = "Laporan Keuangan",
                    subtitle = "Bulanan, Tahunan & Harian",
                    iconResId = android.R.drawable.ic_menu_sort_by_size
                ) { startActivity(Intent(this, LaporanActivity::class.java)) })
            }
            "staff_produksi" -> {
                list.add(MenuItemData(
                    title = "Dashboard Produksi",
                    subtitle = "Ringkasan Produksi",
                    iconResId = android.R.drawable.ic_menu_compass
                ) { startActivity(Intent(this, DashboardProduksiActivity::class.java)) })

                list.add(MenuItemData(
                    title = "Bahan Baku",
                    subtitle = "Kelola Stok Bahan",
                    iconResId = android.R.drawable.ic_menu_agenda
                ) { startActivity(Intent(this, BahanBakuActivity::class.java)) })

                list.add(MenuItemData(
                    title = "Manajemen Stok",
                    subtitle = "Stok Opname",
                    iconResId = android.R.drawable.ic_menu_manage
                ) { startActivity(Intent(this, StokActivity::class.java)) })

                list.add(MenuItemData(
                    title = "Mutasi Stok",
                    subtitle = "Masuk / Keluar Bahan",
                    iconResId = android.R.drawable.ic_menu_sort_alphabetically
                ) { startActivity(Intent(this, MutasiStokActivity::class.java)) })

                list.add(MenuItemData(
                    title = "Manajemen Menu",
                    subtitle = "Daftar Menu Makanan",
                    iconResId = android.R.drawable.ic_menu_gallery
                ) { startActivity(Intent(this, MenuActivity::class.java)) })

                list.add(MenuItemData(
                    title = "Pencatatan Produksi",
                    subtitle = "Resep & Hasil Produksi",
                    iconResId = android.R.drawable.ic_menu_slideshow
                ) { startActivity(Intent(this, ProduksiActivity::class.java)) })
            }
        }

        // Common for all
        list.add(MenuItemData(
            title = "Profil Saya",
            subtitle = "Informasi Akun",
            iconResId = android.R.drawable.ic_menu_info_details
        ) { startActivity(Intent(this, ProfileActivity::class.java)) })

        list.add(MenuItemData(
            title = "Logout",
            subtitle = "Keluar Sesi",
            iconResId = android.R.drawable.ic_lock_power_off
        ) {
            sessionManager.clearSession()
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        })

        return list
    }
}

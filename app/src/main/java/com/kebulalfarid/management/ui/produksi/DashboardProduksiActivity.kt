package com.kebulalfarid.management.ui.produksi

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.databinding.ActivityDashboardProduksiBinding
import com.kebulalfarid.management.ui.auth.LoginActivity
import com.kebulalfarid.management.ui.bahanbaku.BahanBakuActivity
import com.kebulalfarid.management.ui.dashboard.DashboardMenuAdapter
import com.kebulalfarid.management.ui.dashboard.MenuItemData
import com.kebulalfarid.management.ui.menu.MenuActivity
import com.kebulalfarid.management.ui.profile.ProfileActivity
import com.kebulalfarid.management.ui.stok.MutasiStokActivity
import com.kebulalfarid.management.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardProduksiActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardProduksiBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardProduksiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        binding.cardStokMenipis.setOnClickListener {
            val intent = Intent(this, BahanBakuActivity::class.java).apply {
                putExtra(BahanBakuActivity.EXTRA_FILTER_STOK_MINIMUM, true)
            }
            startActivity(intent)
        }
        setupDashboard()
    }

    override fun onResume() {
        super.onResume()
        setupDashboard()
    }

    private fun setupDashboard() {
        binding.headerUser.tvGreeting.text = "Selamat Datang,"
        binding.headerUser.tvUserNameHeader.text = sessionManager.fetchUserName()?.takeIf { it.isNotBlank() } ?: "Staff Produksi"
        binding.headerUser.tvRoleBadge.text = "PRODUKSI"
        binding.headerUser.tvHeaderDate.text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())

        val menuItems = listOf(
            MenuItemData(
                title = "Kelola Bahan Baku",
                subtitle = "Stok & Bahan Dapur",
                iconResId = android.R.drawable.ic_menu_agenda
            ) { startActivity(Intent(this, BahanBakuActivity::class.java)) },

            MenuItemData(
                title = "Mutasi Stok",
                subtitle = "Stok Masuk / Keluar",
                iconResId = android.R.drawable.ic_menu_sort_alphabetically
            ) { startActivity(Intent(this, MutasiStokActivity::class.java)) },

            MenuItemData(
                title = "Notifikasi Stok Min",
                subtitle = "Bahan Hampir Habis",
                iconResId = android.R.drawable.ic_dialog_alert
            ) {
                val intent = Intent(this, BahanBakuActivity::class.java).apply {
                    putExtra(BahanBakuActivity.EXTRA_FILTER_STOK_MINIMUM, true)
                }
                startActivity(intent)
            },

            MenuItemData(
                title = "Kelola Menu",
                subtitle = "Daftar Menu Hidangan",
                iconResId = android.R.drawable.ic_menu_gallery
            ) { startActivity(Intent(this, MenuActivity::class.java)) },

            MenuItemData(
                title = "Pencatatan Produksi",
                subtitle = "Catat Hasil Harian",
                iconResId = android.R.drawable.ic_menu_slideshow
            ) { startActivity(Intent(this, ProduksiActivity::class.java)) },

            MenuItemData(
                title = "Profil Saya",
                subtitle = "Informasi Akun",
                iconResId = android.R.drawable.ic_menu_info_details
            ) { startActivity(Intent(this, ProfileActivity::class.java)) },

            MenuItemData(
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
            }
        )

        binding.rvDashboardProduksiMenu.layoutManager = GridLayoutManager(this, 2)
        binding.rvDashboardProduksiMenu.adapter = DashboardMenuAdapter(menuItems)

        loadDashboardStats()
    }

    private fun loadDashboardStats() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val api = ApiClient.instance
                val bahanRes = api.getBahanBaku()
                val menuRes = api.getMenu()

                val bahanList = if (bahanRes.isSuccessful) bahanRes.body()?.data ?: emptyList() else emptyList()
                val menuList = if (menuRes.isSuccessful) menuRes.body()?.data ?: emptyList() else emptyList()

                val totalBahan = bahanList.size
                val totalMenu = menuList.size
                val stokMenipis = bahanList.count { it.isStokMinimum }

                withContext(Dispatchers.Main) {
                    binding.tvTotalBahan.text = totalBahan.toString()
                    binding.tvTotalMenu.text = totalMenu.toString()
                    binding.tvStokMenipis.text = stokMenipis.toString()
                }
            } catch (_: Exception) {
                // Ignore network exceptions silently on dashboard stats load
            }
        }
    }
}

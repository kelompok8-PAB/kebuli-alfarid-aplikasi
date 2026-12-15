package com.kebulalfarid.management.ui.produksi

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.databinding.ActivityDashboardProduksiBinding
import com.kebulalfarid.management.ui.auth.LoginActivity
import com.kebulalfarid.management.ui.bahanbaku.BahanBakuActivity
import com.kebulalfarid.management.ui.menu.MenuActivity
import com.kebulalfarid.management.ui.profile.ProfileActivity
import com.kebulalfarid.management.ui.stok.MutasiStokActivity
import com.kebulalfarid.management.utils.SessionManager

class DashboardProduksiActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardProduksiBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardProduksiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        binding.tvWelcomeProduksi.text = "Selamat Datang, ${sessionManager.fetchUserName() ?: "Staff Produksi"}"

        val menuItems = listOf(
            Pair("Kelola Bahan Baku", { startActivity(Intent(this, BahanBakuActivity::class.java)) }),
            Pair("Mutasi Stok", { startActivity(Intent(this, MutasiStokActivity::class.java)) }),
            Pair("Kelola Menu", { startActivity(Intent(this, MenuActivity::class.java)) }),
            Pair("Pencatatan Produksi", { startActivity(Intent(this, ProduksiActivity::class.java)) }),
            Pair("Profil", { startActivity(Intent(this, ProfileActivity::class.java)) }),
            Pair("Logout", {
                sessionManager.clearSession()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            })
        )

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, menuItems.map { it.first })
        binding.gvDashboardProduksi.adapter = adapter

        binding.gvDashboardProduksi.setOnItemClickListener { _, _, position, _ ->
            menuItems[position].second.invoke()
        }
    }
}

package com.kebulalfarid.management.ui.owner

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.kebulalfarid.management.R
import com.kebulalfarid.management.data.owner.OwnerUiState
import com.kebulalfarid.management.databinding.ActivityOwnerMainBinding
import com.kebulalfarid.management.ui.auth.LoginActivity
import com.kebulalfarid.management.ui.owner.components.OwnerExportHelper
import com.kebulalfarid.management.ui.owner.components.OwnerPeriodFilterDialog
import com.kebulalfarid.management.ui.owner.dashboard.OwnerDashboardFragment
import com.kebulalfarid.management.ui.owner.finance.OwnerFinanceFragment
import com.kebulalfarid.management.ui.owner.production.OwnerProductionFragment
import com.kebulalfarid.management.ui.owner.profile.OwnerProfileFragment
import com.kebulalfarid.management.ui.owner.sales.OwnerSalesFragment
import com.kebulalfarid.management.utils.SessionManager

class OwnerMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOwnerMainBinding
    private lateinit var sessionManager: SessionManager
    private val viewModel: OwnerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)
        if (sessionManager.fetchAuthToken().isNullOrBlank() || sessionManager.fetchUserRole() != "owner") {
            redirectToLogin()
            return
        }

        binding = ActivityOwnerMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTopBar()
        setupBottomNav()
        observeSharedStates()

        if (savedInstanceState == null) {
            binding.ownerBottomNav.selectedItemId = R.id.nav_owner_dashboard
        }
    }

    private fun setupTopBar() {
        binding.btnOwnerFilterPeriod.setOnClickListener {
            OwnerPeriodFilterDialog.show(this, viewModel.currentFilter()) { newFilter ->
                viewModel.setPeriodFilter(newFilter)
            }
        }
    }

    private fun setupBottomNav() {
        binding.ownerBottomNav.setOnItemSelectedListener { item ->
            val (title, fragment, showFilter) = when (item.itemId) {
                R.id.nav_owner_dashboard -> Triple("Dashboard Owner", OwnerDashboardFragment(), true)
                R.id.nav_owner_production -> Triple("Produksi & Persediaan", OwnerProductionFragment(), true)
                R.id.nav_owner_sales -> Triple("Laporan Penjualan", OwnerSalesFragment(), true)
                R.id.nav_owner_finance -> Triple("Laporan Keuangan", OwnerFinanceFragment(), true)
                R.id.nav_owner_profile -> Triple("Profil Owner", OwnerProfileFragment(), false)
                else -> return@setOnItemSelectedListener false
            }

            binding.tvOwnerTopTitle.text = title
            binding.btnOwnerFilterPeriod.visibility = if (showFilter) View.VISIBLE else View.GONE
            binding.tvOwnerActivePeriod.visibility = if (showFilter) View.VISIBLE else View.GONE
            switchFragment(fragment)
            true
        }
    }

    private fun switchFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.ownerFragmentContainer, fragment)
            .commit()
    }

    private fun observeSharedStates() {
        viewModel.periodFilter.observe(this) { filter ->
            binding.tvOwnerActivePeriod.text = "Periode: ${filter.displayLabel}"
        }

        viewModel.exportState.observe(this) { state ->
            when (state) {
                is OwnerUiState.Loading -> {
                    binding.llExportProgress.visibility = View.VISIBLE
                }
                is OwnerUiState.Success -> {
                    binding.llExportProgress.visibility = View.GONE
                    OwnerExportHelper.showExportSuccessDialog(this, state.data)
                    viewModel.clearExportState()
                }
                is OwnerUiState.Error -> {
                    binding.llExportProgress.visibility = View.GONE
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                    viewModel.clearExportState()
                }
                else -> {
                    binding.llExportProgress.visibility = View.GONE
                }
            }
        }

        viewModel.logoutDone.observe(this) { done ->
            if (done == true) {
                sessionManager.clearSession()
                redirectToLogin()
            }
        }
    }

    private fun redirectToLogin() {
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}

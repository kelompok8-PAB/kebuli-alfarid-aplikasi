package com.kebulalfarid.management.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.databinding.ActivityLoginBinding
import com.kebulalfarid.management.ui.dashboard.DashboardActivity
import com.kebulalfarid.management.utils.SessionManager

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        // Check if already logged in
        if (sessionManager.fetchAuthToken() != null) {
            navigateToDashboard()
            return
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan password harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.login(email, password)
        }

        viewModel.loginResult.observe(this) { result ->
            val (success, message) = result
            if (success && message != null) {
                sessionManager.saveAuthToken(message)
                viewModel.userRole.value?.let { role ->
                    sessionManager.saveUser(1L, "User", email = binding.etEmail.text.toString(), role = role)
                }
                Toast.makeText(this, "Login Berhasil", Toast.LENGTH_SHORT).show()
                navigateToDashboard()
            } else {
                Toast.makeText(this, message ?: "Login Gagal", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun navigateToDashboard() {
        val role = sessionManager.fetchUserRole()
        val target = if (role == "owner") {
            com.kebulalfarid.management.ui.owner.OwnerMainActivity::class.java
        } else {
            DashboardActivity::class.java
        }
        val intent = Intent(this, target)
        startActivity(intent)
        finish()
    }
}

package com.kebulalfarid.management.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.databinding.ActivityProfileBinding
import com.kebulalfarid.management.ui.auth.LoginActivity
import com.kebulalfarid.management.utils.ApiErrorUtils
import com.kebulalfarid.management.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        binding.btnBackProfile.setOnClickListener { finish() }

        // Load existing user data from session
        binding.etProfileName.setText(sessionManager.fetchUserName() ?: "")
        binding.etProfileEmail.setText(sessionManager.fetchUserEmail() ?: "")

        binding.btnSaveProfile.setOnClickListener { updateProfile() }

        binding.btnLogout.setOnClickListener {
            sessionManager.clearSession()
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }
    }

    private fun updateProfile() {
        val name = binding.etProfileName.text.toString().trim()
        val email = binding.etProfileEmail.text.toString().trim()
        val password = binding.etProfilePassword.text.toString().trim()

        if (name.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Nama dan email wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val payload = mutableMapOf<String, String>(
            "name" to name,
            "email" to email
        )
        if (password.isNotEmpty()) {
            if (password.length < 6) {
                Toast.makeText(this, "Password baru minimal 6 karakter", Toast.LENGTH_SHORT).show()
                return
            }
            payload["password"] = password
        }

        binding.btnSaveProfile.isEnabled = false
        binding.pbProfile.visibility = View.VISIBLE

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = ApiClient.instance.updateProfile(payload)
                withContext(Dispatchers.Main) {
                    binding.btnSaveProfile.isEnabled = true
                    binding.pbProfile.visibility = View.GONE

                    if (response.isSuccessful && response.body()?.success == true) {
                        val updatedUser = response.body()?.data
                        if (updatedUser != null) {
                            sessionManager.saveUser(
                                id = updatedUser.id.toLong(),
                                name = updatedUser.name,
                                email = updatedUser.email,
                                role = updatedUser.role
                            )
                        }
                        Toast.makeText(this@ProfileActivity, "Profil & password berhasil diperbarui!", Toast.LENGTH_LONG).show()
                        finish()
                    } else {
                        val msg = response.body()?.message
                            ?: ApiErrorUtils.parseMessage(response, "Gagal memperbarui profil")
                        Toast.makeText(this@ProfileActivity, msg, Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.btnSaveProfile.isEnabled = true
                    binding.pbProfile.visibility = View.GONE
                    Toast.makeText(this@ProfileActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

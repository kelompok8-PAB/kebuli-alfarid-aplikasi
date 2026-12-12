package com.kebulalfarid.management.ui.admin

import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.R
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.data.repository.UserRepository
import com.kebulalfarid.management.databinding.ActivityUserFormBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UserFormActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUserFormBinding
    private val userRepository by lazy { UserRepository(ApiClient.instance) }

    private var editingUserId: Long? = null
    private var selectedAvatarUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedAvatarUri = it
            binding.ivUserAvatarForm.setImageURI(it)
            Toast.makeText(this, "Foto profil dipilih", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupForm()
    }

    private fun setupForm() {
        binding.btnBackUserForm.setOnClickListener { finish() }
        binding.btnPickAvatar.setOnClickListener { pickImageLauncher.launch("image/*") }

        if (intent.hasExtra("USER_ID")) {
            editingUserId = intent.getIntExtra("USER_ID", 0).toLong()
            binding.tvFormTitle.text = "Edit User"
            binding.etName.setText(intent.getStringExtra("USER_NAME"))
            binding.etEmail.setText(intent.getStringExtra("USER_EMAIL"))
            
            when (intent.getStringExtra("USER_ROLE")) {
                "owner" -> binding.rbOwner.isChecked = true
                "staff_produksi" -> binding.rbStaffProduksi.isChecked = true
                else -> binding.rbStaffKeuangan.isChecked = true
            }
        } else {
            binding.tvFormTitle.text = "Tambah User Baru"
        }

        binding.btnSaveUser.setOnClickListener { saveUser() }
    }

    private fun saveUser() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        // Validation
        if (name.isEmpty()) {
            binding.tilName.error = "Nama wajib diisi"
            return
        } else binding.tilName.error = null

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Email tidak valid"
            return
        } else binding.tilEmail.error = null

        if (editingUserId == null && (password.isEmpty() || password.length < 6)) {
            binding.tilPassword.error = "Password minimal 6 karakter"
            return
        } else binding.tilPassword.error = null

        val selectedRole = when (binding.rgUserRole.checkedRadioButtonId) {
            R.id.rbOwner -> "owner"
            R.id.rbStaffProduksi -> "staff_produksi"
            else -> "staff_keuangan"
        }

        binding.btnSaveUser.isEnabled = false
        binding.pbUserForm.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = if (editingUserId != null) {
                    userRepository.updateUser(editingUserId!!, name, email, if (password.isEmpty()) null else password, selectedRole)
                } else {
                    userRepository.createUser(name, email, password, selectedRole)
                }

                withContext(Dispatchers.Main) {
                    binding.btnSaveUser.isEnabled = true
                    binding.pbUserForm.visibility = View.GONE

                    if (response.isSuccessful && response.body()?.success == true) {
                        Toast.makeText(this@UserFormActivity, response.body()?.message ?: "User berhasil disimpan", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@UserFormActivity, response.body()?.message ?: "Gagal menyimpan user", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.btnSaveUser.isEnabled = true
                    binding.pbUserForm.visibility = View.GONE
                    Toast.makeText(this@UserFormActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

package com.kebulalfarid.management.ui.admin

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.kebulalfarid.management.R
import com.kebulalfarid.management.data.model.User
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.data.repository.UserRepository
import com.kebulalfarid.management.databinding.ActivityUserManagementBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UserManagementActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUserManagementBinding
    private val userRepository by lazy { UserRepository(ApiClient.instance) }
    private lateinit var adapter: UserAdapter

    private var currentSearch: String? = null
    private var currentRoleFilter: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        fetchUsers()
    }

    override fun onResume() {
        super.onResume()
        fetchUsers()
    }

    private fun setupUI() {
        binding.btnBackUserMgmt.setOnClickListener { finish() }

        adapter = UserAdapter(emptyList(),
            onEditClick = { user -> openUserForm(user) },
            onDeleteClick = { user -> confirmDeleteUser(user) }
        )

        binding.rvUserList.layoutManager = LinearLayoutManager(this)
        binding.rvUserList.adapter = adapter

        binding.swipeRefreshUserList.setOnRefreshListener { fetchUsers() }
        binding.btnRetryUserList.setOnClickListener { fetchUsers() }

        binding.fabAddUser.setOnClickListener { openUserForm(null) }

        binding.etSearchUser.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentSearch = if (s.isNullOrBlank()) null else s.toString().trim()
                fetchUsers()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.cgRoleFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            currentRoleFilter = when {
                checkedIds.contains(R.id.chipFilterOwner) -> "owner"
                checkedIds.contains(R.id.chipFilterKeuangan) -> "staff_keuangan"
                checkedIds.contains(R.id.chipFilterProduksi) -> "staff_produksi"
                else -> null
            }
            fetchUsers()
        }
    }

    private fun fetchUsers() {
        binding.pbUserList.visibility = View.VISIBLE
        binding.llErrorState.visibility = View.GONE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = userRepository.getUsers(currentSearch, currentRoleFilter)
                withContext(Dispatchers.Main) {
                    binding.pbUserList.visibility = View.GONE
                    binding.swipeRefreshUserList.isRefreshing = false

                    if (response.isSuccessful && response.body()?.success == true) {
                        val users = response.body()?.data ?: emptyList()
                        // Filter out super_admin from manageable list
                        val filtered = users.filter { it.role != "super_admin" }
                        adapter.updateUsers(filtered)

                        if (filtered.isEmpty()) {
                            binding.tvErrorMessage.text = "Tidak ada user ditemukan"
                            binding.llErrorState.visibility = View.VISIBLE
                        }
                    } else {
                        binding.tvErrorMessage.text = response.body()?.message ?: "Gagal memuat data"
                        binding.llErrorState.visibility = View.VISIBLE
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.pbUserList.visibility = View.GONE
                    binding.swipeRefreshUserList.isRefreshing = false
                    binding.tvErrorMessage.text = "Error koneksi: ${e.localizedMessage}"
                    binding.llErrorState.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun openUserForm(user: User?) {
        val intent = Intent(this, UserFormActivity::class.java).apply {
            if (user != null) {
                putExtra("USER_ID", user.id)
                putExtra("USER_NAME", user.name)
                putExtra("USER_EMAIL", user.email)
                putExtra("USER_ROLE", user.role)
            }
        }
        startActivity(intent)
    }

    private fun confirmDeleteUser(user: User) {
        AlertDialog.Builder(this)
            .setTitle("Hapus User")
            .setMessage("Apakah Anda yakin ingin menghapus akun ${user.name} (${user.role})?")
            .setPositiveButton("Hapus") { _, _ -> deleteUser(user.id.toLong()) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteUser(userId: Long) {
        binding.pbUserList.visibility = View.VISIBLE
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = userRepository.deleteUser(userId)
                withContext(Dispatchers.Main) {
                    binding.pbUserList.visibility = View.GONE
                    if (response.isSuccessful && response.body()?.success == true) {
                        Toast.makeText(this@UserManagementActivity, "User berhasil dihapus", Toast.LENGTH_SHORT).show()
                        fetchUsers()
                    } else {
                        Toast.makeText(this@UserManagementActivity, response.body()?.message ?: "Gagal menghapus user", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.pbUserList.visibility = View.GONE
                    Toast.makeText(this@UserManagementActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

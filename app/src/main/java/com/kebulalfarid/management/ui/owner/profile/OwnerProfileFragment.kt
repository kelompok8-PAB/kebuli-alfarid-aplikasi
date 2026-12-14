package com.kebulalfarid.management.ui.owner.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.kebulalfarid.management.data.owner.OwnerUiState
import com.kebulalfarid.management.databinding.FragmentOwnerProfileBinding
import com.kebulalfarid.management.ui.owner.OwnerViewModel
import com.kebulalfarid.management.utils.SessionManager

class OwnerProfileFragment : Fragment() {

    private var _binding: FragmentOwnerProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: OwnerViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOwnerProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val session = SessionManager(requireContext())
        binding.tvOwnerProfileName.text =
            session.fetchUserName()?.takeIf { it.isNotBlank() && it != "User" } ?: "Owner Kebuli Alfarid"
        binding.tvOwnerProfileEmail.text = session.fetchUserEmail() ?: "owner@kebuli.com"

        viewModel.loadProfile()

        viewModel.profileState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is OwnerUiState.Loading -> binding.pbProfileLoading.visibility = View.VISIBLE
                is OwnerUiState.Success -> {
                    binding.pbProfileLoading.visibility = View.GONE
                    val p = state.data
                    binding.tvOwnerProfileName.text = p.name
                    binding.tvOwnerProfileEmail.text = p.email
                    binding.tvOwnerProfileRoleBadge.text = p.roleLabel.uppercase()
                    session.saveUser(p.id, p.name, p.email, p.role)
                }
                else -> binding.pbProfileLoading.visibility = View.GONE
            }
        }

        binding.btnOwnerLogout.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Konfirmasi Logout")
                .setMessage("Apakah Anda yakin ingin keluar dari akun Owner?")
                .setPositiveButton("Logout") { _, _ -> viewModel.logout() }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

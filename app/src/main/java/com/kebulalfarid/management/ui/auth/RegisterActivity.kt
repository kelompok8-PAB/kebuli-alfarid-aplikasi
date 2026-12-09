package com.kebulalfarid.management.ui.auth

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}

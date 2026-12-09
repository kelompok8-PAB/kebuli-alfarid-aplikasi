package com.kebulalfarid.management.ui.bahanbaku

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.databinding.ActivityFormBahanBakuBinding

class FormBahanBakuActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFormBahanBakuBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormBahanBakuBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}

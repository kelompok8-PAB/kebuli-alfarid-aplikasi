package com.kebulalfarid.management.ui.bahanbaku

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.databinding.ActivityBahanBakuBinding

class BahanBakuActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBahanBakuBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBahanBakuBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}

package com.kebulalfarid.management.ui.penjualan

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.databinding.ActivityPenjualanBinding

class PenjualanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPenjualanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPenjualanBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}

package com.kebulalfarid.management.ui.laporan

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.databinding.ActivityLaporanBinding

class LaporanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLaporanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLaporanBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}

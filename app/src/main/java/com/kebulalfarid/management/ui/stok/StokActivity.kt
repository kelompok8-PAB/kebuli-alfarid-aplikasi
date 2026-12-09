package com.kebulalfarid.management.ui.stok

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.databinding.ActivityStokBinding

class StokActivity : AppCompatActivity() {
    private lateinit var binding: ActivityStokBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStokBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}

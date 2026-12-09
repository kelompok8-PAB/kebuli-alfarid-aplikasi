package com.kebulalfarid.management.ui.pemasukan

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.databinding.ActivityPemasukanBinding

class PemasukanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPemasukanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPemasukanBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}

package com.kebulalfarid.management.ui.pengeluaran

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.databinding.ActivityPengeluaranBinding

class PengeluaranActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPengeluaranBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPengeluaranBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}

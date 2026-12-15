package com.kebulalfarid.management.ui.stok

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.kebulalfarid.management.databinding.ActivityStokBinding

class StokActivity : AppCompatActivity() {
    private lateinit var binding: ActivityStokBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStokBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Redirect to MutasiStokActivity for comprehensive stock management
        startActivity(Intent(this, MutasiStokActivity::class.java))
        finish()
    }
}

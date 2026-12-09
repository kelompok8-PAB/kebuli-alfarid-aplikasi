package com.kebulalfarid.management.ui.produksi

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.databinding.ActivityProduksiBinding

class ProduksiActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProduksiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProduksiBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}

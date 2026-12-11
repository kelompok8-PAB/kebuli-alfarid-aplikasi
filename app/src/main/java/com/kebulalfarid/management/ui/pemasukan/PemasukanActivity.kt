package com.kebulalfarid.management.ui.pemasukan

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.databinding.ActivityPemasukanBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PemasukanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPemasukanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPemasukanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fetchPemasukan()
    }

    private fun fetchPemasukan() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ApiClient.instance.getPemasukan()
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        val data = response.body()?.data ?: emptyList()
                        Toast.makeText(this@PemasukanActivity, "Loaded ${data.size} pemasukan lain", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@PemasukanActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

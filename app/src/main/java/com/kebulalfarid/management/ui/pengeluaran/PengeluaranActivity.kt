package com.kebulalfarid.management.ui.pengeluaran

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.databinding.ActivityPengeluaranBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PengeluaranActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPengeluaranBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPengeluaranBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fetchPengeluaran()
    }

    private fun fetchPengeluaran() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ApiClient.instance.getPengeluaran()
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        val data = response.body()?.data ?: emptyList()
                        Toast.makeText(this@PengeluaranActivity, "Loaded ${data.size} pengeluaran", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@PengeluaranActivity, "Gagal memuat pengeluaran", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@PengeluaranActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

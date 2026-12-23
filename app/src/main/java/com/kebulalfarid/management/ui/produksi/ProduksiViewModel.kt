package com.kebulalfarid.management.ui.produksi

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.kebulalfarid.management.data.model.Produksi
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.data.repository.ProduksiRepository
import com.kebulalfarid.management.utils.ApiErrorUtils
import kotlinx.coroutines.launch

class ProduksiViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProduksiRepository(ApiClient.instance)

    private val _produksiList = MutableLiveData<List<Produksi>>()
    val produksiList: LiveData<List<Produksi>> get() = _produksiList

    private val _actionStatus = MutableLiveData<Pair<Boolean, String>>()
    val actionStatus: LiveData<Pair<Boolean, String>> get() = _actionStatus

    fun fetchProduksi() {
        viewModelScope.launch {
            try {
                val response = repository.getProduksi()
                if (response.isSuccessful && response.body()?.success == true) {
                    _produksiList.value = response.body()?.data ?: emptyList()
                } else {
                    _produksiList.value = emptyList()
                    val msg = response.body()?.message
                        ?: ApiErrorUtils.parseMessage(response, "Gagal memuat riwayat produksi")
                    _actionStatus.value = Pair(false, msg)
                }
            } catch (e: Exception) {
                _produksiList.value = emptyList()
                _actionStatus.value = Pair(false, e.localizedMessage ?: "Gagal terhubung ke server")
            }
        }
    }

    fun addProduksi(menuId: Long, jumlahProduksi: Int, tanggal: String, keterangan: String) {
        viewModelScope.launch {
            try {
                val response = repository.addProduksi(menuId, jumlahProduksi, tanggal, keterangan)
                if (response.isSuccessful && response.body()?.success == true) {
                    _actionStatus.value = Pair(true, "Berhasil mencatat produksi")
                    fetchProduksi()
                } else {
                    val msg = response.body()?.message
                        ?: ApiErrorUtils.parseMessage(response, "Gagal mencatat produksi")
                    _actionStatus.value = Pair(false, msg)
                }
            } catch (e: Exception) {
                _actionStatus.value = Pair(false, e.localizedMessage ?: "Terjadi kesalahan")
            }
        }
    }
}

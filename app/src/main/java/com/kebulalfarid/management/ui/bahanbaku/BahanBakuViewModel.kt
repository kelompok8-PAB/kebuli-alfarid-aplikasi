package com.kebulalfarid.management.ui.bahanbaku

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.kebulalfarid.management.data.model.BahanBaku
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.data.repository.BahanBakuRepository
import kotlinx.coroutines.launch

class BahanBakuViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BahanBakuRepository(ApiClient.instance)

    private val _bahanBakuList = MutableLiveData<List<BahanBaku>>()
    val bahanBakuList: LiveData<List<BahanBaku>> get() = _bahanBakuList

    private val _actionStatus = MutableLiveData<Pair<Boolean, String>>()
    val actionStatus: LiveData<Pair<Boolean, String>> get() = _actionStatus

    fun fetchBahanBaku() {
        viewModelScope.launch {
            try {
                val response = repository.getBahanBaku()
                if (response.isSuccessful && response.body()?.success == true) {
                    _bahanBakuList.value = response.body()?.data ?: emptyList()
                } else {
                    _bahanBakuList.value = emptyList()
                }
            } catch (e: Exception) {
                _bahanBakuList.value = emptyList()
            }
        }
    }

    fun addBahanBaku(nama: String, satuan: String, stok: Double, stokMinimum: Double) {
        viewModelScope.launch {
            try {
                val response = repository.addBahanBaku(nama, satuan, stok, stokMinimum)
                if (response.isSuccessful && response.body()?.success == true) {
                    _actionStatus.value = Pair(true, "Berhasil menambah bahan baku")
                    fetchBahanBaku()
                } else {
                    _actionStatus.value = Pair(false, response.body()?.message ?: "Gagal menambah bahan baku")
                }
            } catch (e: Exception) {
                _actionStatus.value = Pair(false, e.localizedMessage ?: "Terjadi kesalahan")
            }
        }
    }

    fun updateBahanBaku(id: Long, nama: String, satuan: String, stok: Double, stokMinimum: Double) {
        viewModelScope.launch {
            try {
                val response = repository.updateBahanBaku(id, nama, satuan, stok, stokMinimum)
                if (response.isSuccessful && response.body()?.success == true) {
                    _actionStatus.value = Pair(true, "Berhasil mengupdate bahan baku")
                    fetchBahanBaku()
                } else {
                    _actionStatus.value = Pair(false, response.body()?.message ?: "Gagal mengupdate bahan baku")
                }
            } catch (e: Exception) {
                _actionStatus.value = Pair(false, e.localizedMessage ?: "Terjadi kesalahan")
            }
        }
    }

    fun deleteBahanBaku(id: Long) {
        viewModelScope.launch {
            try {
                val response = repository.deleteBahanBaku(id)
                if (response.isSuccessful && response.body()?.success == true) {
                    _actionStatus.value = Pair(true, "Berhasil menghapus bahan baku")
                    fetchBahanBaku()
                } else {
                    _actionStatus.value = Pair(false, "Gagal menghapus bahan baku")
                }
            } catch (e: Exception) {
                _actionStatus.value = Pair(false, e.localizedMessage ?: "Terjadi kesalahan")
            }
        }
    }
}

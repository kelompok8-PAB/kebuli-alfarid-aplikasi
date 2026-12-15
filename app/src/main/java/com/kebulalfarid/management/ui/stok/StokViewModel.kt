package com.kebulalfarid.management.ui.stok

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.kebulalfarid.management.data.model.MutasiStok
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.data.repository.StokRepository
import kotlinx.coroutines.launch

class StokViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StokRepository(ApiClient.instance)

    private val _mutasiList = MutableLiveData<List<MutasiStok>>()
    val mutasiList: LiveData<List<MutasiStok>> get() = _mutasiList

    private val _actionStatus = MutableLiveData<Pair<Boolean, String>>()
    val actionStatus: LiveData<Pair<Boolean, String>> get() = _actionStatus

    fun fetchMutasiStok() {
        viewModelScope.launch {
            try {
                val response = repository.getMutasiStok()
                if (response.isSuccessful && response.body()?.success == true) {
                    _mutasiList.value = response.body()?.data ?: emptyList()
                } else {
                    _mutasiList.value = emptyList()
                }
            } catch (e: Exception) {
                _mutasiList.value = emptyList()
            }
        }
    }

    fun addMutasiStok(bahanBakuId: Long, jumlah: Double, tipe: String, keterangan: String, tanggal: String) {
        viewModelScope.launch {
            try {
                val response = repository.addMutasiStok(bahanBakuId, jumlah, tipe, keterangan, tanggal)
                if (response.isSuccessful && response.body()?.success == true) {
                    _actionStatus.value = Pair(true, "Berhasil mencatat mutasi stok")
                    fetchMutasiStok()
                } else {
                    _actionStatus.value = Pair(false, response.body()?.message ?: "Gagal mencatat mutasi stok")
                }
            } catch (e: Exception) {
                _actionStatus.value = Pair(false, e.localizedMessage ?: "Terjadi kesalahan")
            }
        }
    }
}

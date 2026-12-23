package com.kebulalfarid.management.ui.stok

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.kebulalfarid.management.data.model.MutasiStok
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.data.repository.StokRepository
import com.kebulalfarid.management.utils.ApiErrorUtils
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
                    val msg = response.body()?.message
                        ?: ApiErrorUtils.parseMessage(response, "Gagal memuat riwayat mutasi stok")
                    _actionStatus.value = Pair(false, msg)
                }
            } catch (e: Exception) {
                _mutasiList.value = emptyList()
                _actionStatus.value = Pair(false, e.localizedMessage ?: "Gagal terhubung ke server")
            }
        }
    }

    fun addMutasiStok(bahanBakuId: Long, jumlah: Double, tipe: String, keterangan: String, tanggal: String) {
        viewModelScope.launch {
            try {
                val response = repository.addMutasiStok(bahanBakuId, jumlah, tipe, keterangan, tanggal)
                if (response.isSuccessful && response.body()?.success == true) {
                    val msg = response.body()?.message ?: "Berhasil mencatat mutasi stok"
                    _actionStatus.value = Pair(true, msg)
                    fetchMutasiStok()
                } else {
                    val msg = response.body()?.message
                        ?: ApiErrorUtils.parseMessage(response, "Gagal mencatat mutasi stok")
                    _actionStatus.value = Pair(false, msg)
                }
            } catch (e: Exception) {
                _actionStatus.value = Pair(false, e.localizedMessage ?: "Terjadi kesalahan")
            }
        }
    }
}

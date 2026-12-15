package com.kebulalfarid.management.ui.menu

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.kebulalfarid.management.data.model.Menu
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.data.repository.MenuRepository
import kotlinx.coroutines.launch

class MenuViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MenuRepository(ApiClient.instance)

    private val _menuList = MutableLiveData<List<Menu>>()
    val menuList: LiveData<List<Menu>> get() = _menuList

    private val _actionStatus = MutableLiveData<Pair<Boolean, String>>()
    val actionStatus: LiveData<Pair<Boolean, String>> get() = _actionStatus

    fun fetchMenu() {
        viewModelScope.launch {
            try {
                val response = repository.getMenu()
                if (response.isSuccessful && response.body()?.success == true) {
                    _menuList.value = response.body()?.data ?: emptyList()
                } else {
                    _menuList.value = emptyList()
                }
            } catch (e: Exception) {
                _menuList.value = emptyList()
            }
        }
    }

    fun addMenu(nama: String, harga: Double, kategori: String) {
        viewModelScope.launch {
            try {
                val response = repository.addMenu(nama, harga, kategori)
                if (response.isSuccessful && response.body()?.success == true) {
                    _actionStatus.value = Pair(true, "Berhasil menambah menu")
                    fetchMenu()
                } else {
                    _actionStatus.value = Pair(false, response.body()?.message ?: "Gagal menambah menu")
                }
            } catch (e: Exception) {
                _actionStatus.value = Pair(false, e.localizedMessage ?: "Terjadi kesalahan")
            }
        }
    }

    fun updateMenu(id: Long, nama: String, harga: Double, kategori: String) {
        viewModelScope.launch {
            try {
                val response = repository.updateMenu(id, nama, harga, kategori)
                if (response.isSuccessful && response.body()?.success == true) {
                    _actionStatus.value = Pair(true, "Berhasil mengupdate menu")
                    fetchMenu()
                } else {
                    _actionStatus.value = Pair(false, response.body()?.message ?: "Gagal mengupdate menu")
                }
            } catch (e: Exception) {
                _actionStatus.value = Pair(false, e.localizedMessage ?: "Terjadi kesalahan")
            }
        }
    }

    fun deleteMenu(id: Long) {
        viewModelScope.launch {
            try {
                val response = repository.deleteMenu(id)
                if (response.isSuccessful && response.body()?.success == true) {
                    _actionStatus.value = Pair(true, "Berhasil menghapus menu")
                    fetchMenu()
                } else {
                    _actionStatus.value = Pair(false, "Gagal menghapus menu")
                }
            } catch (e: Exception) {
                _actionStatus.value = Pair(false, e.localizedMessage ?: "Terjadi kesalahan")
            }
        }
    }
}

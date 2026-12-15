package com.kebulalfarid.management.data.repository

import com.kebulalfarid.management.data.model.ApiResponse
import com.kebulalfarid.management.data.model.Menu
import com.kebulalfarid.management.data.remote.ApiService
import retrofit2.Response

class MenuRepository(private val apiService: ApiService) {
    suspend fun getMenu(): Response<ApiResponse<List<Menu>>> {
        return apiService.getMenu()
    }

    suspend fun addMenu(namaMenu: String, harga: Double, kategori: String): Response<ApiResponse<Menu>> {
        val body = mapOf(
            "nama_menu" to namaMenu,
            "harga" to harga,
            "kategori" to kategori
        )
        return apiService.addMenu(body)
    }

    suspend fun updateMenu(id: Long, namaMenu: String, harga: Double, kategori: String): Response<ApiResponse<Menu>> {
        val body = mapOf(
            "nama_menu" to namaMenu,
            "harga" to harga,
            "kategori" to kategori
        )
        return apiService.updateMenu(id, body)
    }

    suspend fun deleteMenu(id: Long): Response<ApiResponse<Any>> {
        return apiService.deleteMenu(id)
    }
}

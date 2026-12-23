package com.kebulalfarid.management.data.repository

import com.kebulalfarid.management.data.model.ApiResponse
import com.kebulalfarid.management.data.model.Produksi
import com.kebulalfarid.management.data.remote.ApiService
import com.kebulalfarid.management.data.remote.ProduksiRequest
import retrofit2.Response

class ProduksiRepository(private val apiService: ApiService) {
    suspend fun getProduksi(): Response<ApiResponse<List<Produksi>>> {
        return apiService.getProduksi()
    }

    suspend fun addProduksi(menuId: Long, jumlahProduksi: Int, tanggal: String, keterangan: String): Response<ApiResponse<Produksi>> {
        val body = ProduksiRequest(
            menu_id = menuId,
            jumlah_produksi = jumlahProduksi,
            tanggal = tanggal,
            keterangan = keterangan
        )
        return apiService.addProduksi(body)
    }
}

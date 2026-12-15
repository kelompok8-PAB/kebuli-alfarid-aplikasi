package com.kebulalfarid.management.data.repository

import com.kebulalfarid.management.data.model.ApiResponse
import com.kebulalfarid.management.data.model.BahanBaku
import com.kebulalfarid.management.data.remote.ApiService
import retrofit2.Response

class BahanBakuRepository(private val apiService: ApiService) {
    suspend fun getBahanBaku(): Response<ApiResponse<List<BahanBaku>>> {
        return apiService.getBahanBaku()
    }

    suspend fun getBahanBakuById(id: Long): Response<ApiResponse<BahanBaku>> {
        return apiService.getBahanBakuById(id)
    }

    suspend fun addBahanBaku(namaBahan: String, satuan: String, stok: Double, stokMinimum: Double): Response<ApiResponse<BahanBaku>> {
        val body = mapOf(
            "nama_bahan" to namaBahan,
            "satuan" to satuan,
            "stok" to stok,
            "stok_minimum" to stokMinimum
        )
        return apiService.addBahanBaku(body)
    }

    suspend fun updateBahanBaku(id: Long, namaBahan: String, satuan: String, stok: Double, stokMinimum: Double): Response<ApiResponse<BahanBaku>> {
        val body = mapOf(
            "nama_bahan" to namaBahan,
            "satuan" to satuan,
            "stok" to stok,
            "stok_minimum" to stokMinimum
        )
        return apiService.updateBahanBaku(id, body)
    }

    suspend fun deleteBahanBaku(id: Long): Response<ApiResponse<Any>> {
        return apiService.deleteBahanBaku(id)
    }
}

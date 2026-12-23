package com.kebulalfarid.management.data.repository

import com.kebulalfarid.management.data.model.ApiResponse
import com.kebulalfarid.management.data.model.MutasiStok
import com.kebulalfarid.management.data.remote.ApiService
import com.kebulalfarid.management.data.remote.MutasiStokRequest
import retrofit2.Response

class StokRepository(private val apiService: ApiService) {
    suspend fun getMutasiStok(): Response<ApiResponse<List<MutasiStok>>> {
        return apiService.getMutasiStok()
    }

    suspend fun addMutasiStok(bahanBakuId: Long, jumlah: Double, tipe: String, keterangan: String, tanggal: String): Response<ApiResponse<MutasiStok>> {
        val body = MutasiStokRequest(
            bahan_baku_id = bahanBakuId,
            jumlah = jumlah,
            tipe = tipe,
            keterangan = keterangan,
            tanggal = tanggal
        )
        return apiService.addMutasiStok(body)
    }
}

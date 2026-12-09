package com.kebulalfarid.management.data.remote

import com.kebulalfarid.management.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: Map<String, String>): Response<ApiResponse<Map<String, Any>>>

    @POST("auth/register")
    suspend fun register(@Body request: Map<String, String>): Response<ApiResponse<User>>

    @GET("bahan-baku")
    suspend fun getBahanBaku(): Response<ApiResponse<List<BahanBaku>>>

    @POST("bahan-baku")
    suspend fun addBahanBaku(@Body bahanBaku: BahanBaku): Response<ApiResponse<BahanBaku>>

    @GET("menu")
    suspend fun getMenu(): Response<ApiResponse<List<Menu>>>

    @GET("transaksi")
    suspend fun getTransaksi(): Response<ApiResponse<List<Transaksi>>>

    @POST("transaksi")
    suspend fun addTransaksi(@Body transaksi: Transaksi): Response<ApiResponse<Transaksi>>
}

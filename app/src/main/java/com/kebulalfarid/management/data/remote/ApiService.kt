package com.kebulalfarid.management.data.remote

import com.kebulalfarid.management.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: Map<String, String>): Response<JsonObjectResponse>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Any>>

    @GET("user/profile")
    suspend fun getProfile(): Response<ApiResponse<User>>

    @PUT("user/profile")
    suspend fun updateProfile(@Body request: Map<String, String>): Response<ApiResponse<User>>

    // Super Admin User Management (CRUD)
    @GET("users")
    suspend fun getUsers(
        @Query("search") search: String? = null,
        @Query("role") role: String? = null
    ): Response<ApiResponse<List<User>>>

    @POST("users")
    suspend fun createUser(@Body request: Map<String, String>): Response<ApiResponse<User>>

    @PUT("users/{id}")
    suspend fun updateUser(@Path("id") id: Long, @Body request: Map<String, String>): Response<ApiResponse<User>>

    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: Long): Response<ApiResponse<Any>>

    // Transaksi / POS Kasir
    @GET("transaksi")
    suspend fun getTransaksi(
        @Query("tipe_penjualan") tipe: String? = null,
        @Query("tanggal") tanggal: String? = null
    ): Response<ApiResponse<List<Transaksi>>>

    @POST("transaksi")
    suspend fun addTransaksi(@Body transaksi: TransaksiRequest): Response<ApiResponse<Transaksi>>

    // Pengeluaran
    @GET("pengeluaran")
    suspend fun getPengeluaran(
        @Query("kategori") kategori: String? = null,
        @Query("tanggal") tanggal: String? = null
    ): Response<ApiResponse<List<Pengeluaran>>>

    @POST("pengeluaran")
    suspend fun addPengeluaran(@Body pengeluaran: PengeluaranRequest): Response<ApiResponse<Pengeluaran>>

    @Multipart
    @POST("pengeluaran")
    suspend fun addPengeluaranMultipart(
        @Part("kategori") kategori: RequestBody,
        @Part("keterangan") keterangan: RequestBody,
        @Part("jumlah") jumlah: RequestBody,
        @Part("tanggal") tanggal: RequestBody,
        @Part bukti: MultipartBody.Part
    ): Response<ApiResponse<Pengeluaran>>

    @DELETE("pengeluaran/{id}")
    suspend fun deletePengeluaran(@Path("id") id: Long): Response<ApiResponse<Any>>

    // Laporan Keuangan
    @GET("laporan/keuangan")
    suspend fun getLaporanKeuangan(
        @Query("period") period: String? = null,
        @Query("start_date") start: String? = null,
        @Query("end_date") end: String? = null
    ): Response<ApiResponse<Map<String, @JvmSuppressWildcards Any>>>

    // Bahan Baku & Menu
    @GET("bahan-baku")
    suspend fun getBahanBaku(): Response<ApiResponse<List<BahanBaku>>>

    @GET("menu")
    suspend fun getMenu(): Response<ApiResponse<List<Menu>>>

    // Optional Multipart Image Upload
    @Multipart
    @POST("upload/image")
    suspend fun uploadImage(@Part image: MultipartBody.Part): Response<ApiResponse<Map<String, String>>>

    @GET("bahan-baku/{id}")
    suspend fun getBahanBakuById(@Path("id") id: Long): Response<ApiResponse<BahanBaku>>

    @POST("bahan-baku")
    suspend fun addBahanBaku(@Body request: BahanBakuRequest): Response<ApiResponse<BahanBaku>>

    @PUT("bahan-baku/{id}")
    suspend fun updateBahanBaku(@Path("id") id: Long, @Body request: BahanBakuRequest): Response<ApiResponse<BahanBaku>>

    @DELETE("bahan-baku/{id}")
    suspend fun deleteBahanBaku(@Path("id") id: Long): Response<ApiResponse<Any>>

    @GET("mutasi-stok")
    suspend fun getMutasiStok(): Response<ApiResponse<List<MutasiStok>>>

    @POST("mutasi-stok")
    suspend fun addMutasiStok(@Body request: MutasiStokRequest): Response<ApiResponse<MutasiStok>>

    @POST("menu")
    suspend fun addMenu(@Body request: MenuRequest): Response<ApiResponse<Menu>>

    @PUT("menu/{id}")
    suspend fun updateMenu(@Path("id") id: Long, @Body request: MenuRequest): Response<ApiResponse<Menu>>

    @DELETE("menu/{id}")
    suspend fun deleteMenu(@Path("id") id: Long): Response<ApiResponse<Any>>

    @GET("produksi")
    suspend fun getProduksi(): Response<ApiResponse<List<Produksi>>>

    @POST("produksi")
    suspend fun addProduksi(@Body request: ProduksiRequest): Response<ApiResponse<Produksi>>

    @GET("dashboard")
    suspend fun getDashboard(): Response<ApiResponse<Map<String, @JvmSuppressWildcards Any>>>
}

data class BahanBakuRequest(
    val nama_bahan: String,
    val satuan: String,
    val stok: Double,
    val stok_minimum: Double
)

data class MutasiStokRequest(
    val bahan_baku_id: Long,
    val jumlah: Double,
    val tipe: String,
    val keterangan: String,
    val tanggal: String
)

data class MenuRequest(
    val nama_menu: String,
    val harga: Double,
    val kategori: String
)

data class ProduksiRequest(
    val menu_id: Long,
    val jumlah_produksi: Int,
    val tanggal: String,
    val keterangan: String
)

data class TransaksiRequest(
    val tipe_penjualan: String,
    val channel: String?,
    val total_harga: Double,
    val metode_pembayaran: String,
    val tanggal: String,
    val catatan: String?,
    val items: List<ItemRequest>
)

data class ItemRequest(
    val menu_id: Int,
    val nama_menu: String,
    val jumlah: Int,
    val harga_satuan: Double,
    val subtotal: Double
)

data class PengeluaranRequest(
    val kategori: String,
    val keterangan: String,
    val jumlah: Double,
    val tanggal: String,
    val bukti_path: String? = null
)

data class JsonObjectResponse(
    val success: Boolean,
    val message: String,
    val data: LoginData?
)

data class LoginData(
    val user: User,
    val token: String
)

package com.kebulalfarid.management.data.owner

import android.content.Context
import com.kebulalfarid.management.BuildConfig
import com.kebulalfarid.management.data.model.ApiResponse
import com.kebulalfarid.management.utils.SessionManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap
import retrofit2.http.Streaming
import java.util.concurrent.TimeUnit

interface OwnerApiService {

    @GET("owner/dashboard")
    suspend fun getDashboard(@QueryMap params: Map<String, String>): Response<ApiResponse<OwnerDashboardData>>

    @GET("owner/production")
    suspend fun getProduction(
        @QueryMap params: Map<String, String>,
        @Query("search") search: String? = null
    ): Response<ApiResponse<OwnerProductionData>>

    @GET("owner/inventory")
    suspend fun getInventory(@Query("search") search: String? = null): Response<ApiResponse<OwnerInventoryData>>

    @GET("owner/inventory/movements")
    suspend fun getInventoryMovements(
        @QueryMap params: Map<String, String>,
        @Query("search") search: String? = null
    ): Response<ApiResponse<OwnerStockMovementsData>>

    @GET("owner/inventory/minimum-stock")
    suspend fun getMinimumStock(): Response<ApiResponse<OwnerMinStockData>>

    @GET("owner/sales/summary")
    suspend fun getSalesSummary(@QueryMap params: Map<String, String>): Response<ApiResponse<OwnerSalesSummaryData>>

    @GET("owner/sales/transactions")
    suspend fun getSalesTransactions(
        @QueryMap params: Map<String, String>,
        @Query("search") search: String? = null
    ): Response<ApiResponse<OwnerTransactionsData>>

    @GET("owner/sales/products")
    suspend fun getSalesProducts(
        @QueryMap params: Map<String, String>,
        @Query("search") search: String? = null
    ): Response<ApiResponse<OwnerSalesProductsData>>

    @GET("owner/finance/summary")
    suspend fun getFinanceSummary(@QueryMap params: Map<String, String>): Response<ApiResponse<OwnerFinanceSummaryData>>

    @GET("owner/finance/income")
    suspend fun getFinanceIncome(
        @QueryMap params: Map<String, String>,
        @Query("search") search: String? = null
    ): Response<ApiResponse<OwnerFinanceIncomeData>>

    @GET("owner/finance/expenses")
    suspend fun getFinanceExpenses(
        @QueryMap params: Map<String, String>,
        @Query("search") search: String? = null
    ): Response<ApiResponse<OwnerFinanceExpensesData>>

    @GET("owner/profile")
    suspend fun getProfile(): Response<ApiResponse<OwnerProfileData>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Any>>

    @Streaming
    @GET("owner/export/{type}")
    suspend fun exportReport(
        @Path("type") type: String,
        @Query("format") format: String,
        @QueryMap params: Map<String, String>
    ): Response<ResponseBody>
}

object OwnerApiClient {

    private val baseUrl: String = BuildConfig.API_BASE_URL.let {
        if (it.endsWith("/")) it else "$it/"
    }

    fun create(context: Context): OwnerApiService {
        val appContext = context.applicationContext

        val authInterceptor = Interceptor { chain ->
            val builder = chain.request().newBuilder()
                .header("Accept", "application/json")
            val token = SessionManager(appContext).fetchAuthToken()
            if (!token.isNullOrBlank()) {
                builder.header("Authorization", "Bearer $token")
            }
            chain.proceed(builder.build())
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OwnerApiService::class.java)
    }
}

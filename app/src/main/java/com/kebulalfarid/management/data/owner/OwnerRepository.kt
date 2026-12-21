package com.kebulalfarid.management.data.owner

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.kebulalfarid.management.data.model.ApiResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream

class OwnerRepository(private val api: OwnerApiService) {

    suspend fun getDashboard(filter: OwnerPeriodFilter): Result<OwnerDashboardData> =
        safeCall { api.getDashboard(filter.toQueryMap()) }

    suspend fun getProduction(filter: OwnerPeriodFilter, search: String? = null): Result<OwnerProductionData> =
        safeCall { api.getProduction(filter.toQueryMap(), search?.takeIf { it.isNotBlank() }) }

    suspend fun getInventory(search: String? = null): Result<OwnerInventoryData> =
        safeCall { api.getInventory(search?.takeIf { it.isNotBlank() }) }

    suspend fun getInventoryMovements(filter: OwnerPeriodFilter, search: String? = null): Result<OwnerStockMovementsData> =
        safeCall { api.getInventoryMovements(filter.toQueryMap(), search?.takeIf { it.isNotBlank() }) }

    suspend fun getMinimumStock(): Result<OwnerMinStockData> =
        safeCall { api.getMinimumStock() }

    suspend fun getSalesSummary(filter: OwnerPeriodFilter): Result<OwnerSalesSummaryData> =
        safeCall { api.getSalesSummary(filter.toQueryMap()) }

    suspend fun getSalesTransactions(filter: OwnerPeriodFilter, search: String? = null): Result<OwnerTransactionsData> =
        safeCall { api.getSalesTransactions(filter.toQueryMap(), search?.takeIf { it.isNotBlank() }) }

    suspend fun getSalesProducts(filter: OwnerPeriodFilter, search: String? = null): Result<OwnerSalesProductsData> =
        safeCall { api.getSalesProducts(filter.toQueryMap(), search?.takeIf { it.isNotBlank() }) }

    suspend fun getFinanceSummary(filter: OwnerPeriodFilter): Result<OwnerFinanceSummaryData> =
        safeCall { api.getFinanceSummary(filter.toQueryMap()) }

    suspend fun getFinanceIncome(filter: OwnerPeriodFilter, search: String? = null): Result<OwnerFinanceIncomeData> =
        safeCall { api.getFinanceIncome(filter.toQueryMap(), search?.takeIf { it.isNotBlank() }) }

    suspend fun getFinanceExpenses(filter: OwnerPeriodFilter, search: String? = null): Result<OwnerFinanceExpensesData> =
        safeCall { api.getFinanceExpenses(filter.toQueryMap(), search?.takeIf { it.isNotBlank() }) }

    suspend fun getProfile(): Result<OwnerProfileData> =
        safeCall { api.getProfile() }

    suspend fun logout(): Result<Boolean> {
        return try {
            val response = api.logout()
            if (response.isSuccessful) Result.success(true)
            else Result.failure(Exception(parseError(response)))
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghubungi server: ${e.localizedMessage ?: "Koneksi terputus"}"))
        }
    }

    suspend fun downloadExport(
        context: Context,
        type: String,
        format: String,
        filter: OwnerPeriodFilter
    ): Result<OwnerExportResult> = withContext(Dispatchers.IO) {
        try {
            val response = api.exportReport(type, format, filter.toQueryMap())
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception(parseError(response)))
            }
            val body = response.body() ?: return@withContext Result.failure(Exception("File export kosong"))
            val bytes = body.use { it.bytes() }
            if (bytes.isEmpty()) {
                return@withContext Result.failure(Exception("Data file export kosong"))
            }

            val fallbackName = "laporan_${type}_${System.currentTimeMillis()}.$format"
            val rawName = response.headers()["X-Export-Filename"] ?: fallbackName
            val filename = rawName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val mimeType = if (format == "csv") {
                "text/csv"
            } else {
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            }

            // Simpan salinan lokal untuk buka/bagikan via FileProvider (fallback ke cacheDir/exports)
            val externalDownloads = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            val exportDir = if (externalDownloads != null) {
                externalDownloads.apply { if (!exists()) mkdirs() }
            } else {
                File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
            }
            val localFile = File(exportDir, filename)
            FileOutputStream(localFile).use { it.write(bytes) }

            // Simpan juga ke folder Downloads publik pada Android 10+ (API 29+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                runCatching {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, filename)
                        put(MediaStore.Downloads.MIME_TYPE, mimeType)
                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/KebuliAlfarid")
                    }
                    val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    if (uri != null) {
                        context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                    }
                }
            }

            Result.success(OwnerExportResult(filename, localFile.absolutePath, mimeType))
        } catch (e: Exception) {
            val detail = e.localizedMessage ?: e.message ?: e.javaClass.simpleName
            Result.failure(Exception("Gagal mengunduh file export: $detail"))
        }
    }

    private suspend fun <T> safeCall(call: suspend () -> Response<ApiResponse<T>>): Result<T> {
        return try {
            val response = call()
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response, body?.message)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet"}"))
        }
    }

    private fun parseError(response: Response<*>, fallbackMessage: String? = null): String {
        if (response.code() == 401) return "Sesi login telah berakhir. Silakan login kembali."
        if (response.code() == 403) return "Akses ditolak. Fitur ini khusus untuk Role Owner."
        return try {
            val err = response.errorBody()?.string()
            if (!err.isNullOrBlank()) {
                JSONObject(err).optString("message", fallbackMessage ?: "Permintaan gagal (${response.code()})")
            } else {
                fallbackMessage ?: "Permintaan gagal (${response.code()})"
            }
        } catch (_: Exception) {
            fallbackMessage ?: "Permintaan gagal (${response.code()})"
        }
    }
}

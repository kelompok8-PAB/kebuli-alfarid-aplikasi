package com.kebulalfarid.management.data.remote

import android.content.Context
import com.kebulalfarid.management.BuildConfig
import com.kebulalfarid.management.utils.SessionManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    // Default: IP LAN laptop/PC untuk HP fisik satu Wi-Fi (lihat app/build.gradle.kts,
    // bisa dioverride dengan -PAPI_BASE_URL=http://10.0.2.2:8000/api/ untuk emulator).
    private val baseUrl: String = BuildConfig.API_BASE_URL.let {
        if (it.endsWith("/")) it else "$it/"
    }

    @Volatile
    private var appContext: Context? = null

    /**
     * Dipanggil sekali dari KebuliApplication.onCreate(). Tanpa ini interceptor
     * tidak bisa membaca token dari SharedPreferences, dan semua endpoint
     * terproteksi (auth:sanctum di Laravel) membalas 401.
     */
    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    /**
     * Menempelkan token Sanctum yang tersimpan SessionManager sebagai
     * header "Authorization: Bearer <token>" di setiap request, plus
     * "Accept: application/json" agar Laravel membalas JSON (bukan halaman
     * HTML error) saat terjadi error/validasi.
     *
     * Sebelumnya interceptor ini tidak ada: token memang disimpan setelah
     * login, tapi tidak pernah dikirim ke server.
     */
    private val authInterceptor = Interceptor { chain ->
        val requestBuilder = chain.request().newBuilder()
            .header("Accept", "application/json")

        val path = chain.request().url.encodedPath
        val isPublicAuthEndpoint = path.endsWith("/auth/login") || path.endsWith("/auth/register")
        if (!isPublicAuthEndpoint) {
            val token = appContext?.let { SessionManager(it).fetchAuthToken() }
            if (!token.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $token")
            }
        }

        chain.proceed(requestBuilder.build())
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}

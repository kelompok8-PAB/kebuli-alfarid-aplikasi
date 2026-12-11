package com.kebulalfarid.management.utils

import com.kebulalfarid.management.BuildConfig

object Constants {
    // Sumber tunggal kebenaran: BuildConfig.API_BASE_URL (app/build.gradle.kts).
    // Dulu di sini tertulis 10.0.2.2 sedangkan ApiClient memakai IP LAN,
    // sehingga membingungkan saat berganti emulator <-> HP fisik.
    val BASE_URL: String = BuildConfig.API_BASE_URL
}

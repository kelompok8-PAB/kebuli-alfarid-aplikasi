package com.kebulalfarid.management

import android.app.Application
import com.kebulalfarid.management.data.remote.ApiClient

class KebuliApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Memberi ApiClient akses ke SharedPreferences agar interceptor
        // bisa membaca token login (SessionManager) untuk header Authorization.
        ApiClient.init(this)
    }
}

package com.kebulalfarid.management.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveAuthToken(token: String) {
        prefs.edit().putString(KEY_AUTH_TOKEN, token).apply()
    }

    fun fetchAuthToken(): String? {
        return prefs.getString(KEY_AUTH_TOKEN, null)
    }

    fun saveUser(id: Long, name: String, email: String, role: String) {
        prefs.edit()
            .putLong("user_id", id)
            .putString("user_name", name)
            .putString("user_email", email)
            .putString("user_role", role)
            .apply()
    }

    fun fetchUserRole(): String? {
        return prefs.getString("user_role", "staff_keuangan")
    }

    fun fetchUserName(): String? {
        return prefs.getString("user_name", "")
    }

    fun fetchUserEmail(): String? {
        return prefs.getString("user_email", "")
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    companion object {
        const val PREFS_NAME = "kebuli_prefs"
        const val KEY_AUTH_TOKEN = "auth_token"
    }
}

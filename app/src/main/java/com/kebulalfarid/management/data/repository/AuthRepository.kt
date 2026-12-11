package com.kebulalfarid.management.data.repository

import com.kebulalfarid.management.data.remote.ApiService
import com.kebulalfarid.management.data.remote.JsonObjectResponse
import retrofit2.Response

class AuthRepository(private val apiService: ApiService) {
    suspend fun login(email: String, pass: String): Response<JsonObjectResponse> {
        return apiService.login(mapOf("email" to email, "password" to pass))
    }

    suspend fun logout() = apiService.logout()

    suspend fun getProfile() = apiService.getProfile()

    suspend fun updateProfile(name: String, email: String, password: String?) = apiService.updateProfile(
        mutableMapOf("name" to name, "email" to email).apply {
            if (!password.isNullOrBlank()) put("password", password)
        }
    )
}

package com.kebulalfarid.management.data.repository

import com.kebulalfarid.management.data.model.ApiResponse
import com.kebulalfarid.management.data.model.User
import com.kebulalfarid.management.data.remote.ApiService
import retrofit2.Response

class UserRepository(private val apiService: ApiService) {

    suspend fun getUsers(search: String? = null, role: String? = null): Response<ApiResponse<List<User>>> {
        return apiService.getUsers(search?.takeIf { it.isNotBlank() }, role?.takeIf { it.isNotBlank() })
    }

    suspend fun createUser(name: String, email: String, password: String, role: String): Response<ApiResponse<User>> {
        val body = mapOf("name" to name, "email" to email, "password" to password, "role" to role)
        return apiService.createUser(body)
    }

    suspend fun updateUser(id: Long, name: String, email: String, password: String?, role: String): Response<ApiResponse<User>> {
        val body = mutableMapOf("name" to name, "email" to email, "role" to role)
        if (!password.isNullOrBlank()) body["password"] = password
        return apiService.updateUser(id, body)
    }

    suspend fun deleteUser(id: Long): Response<ApiResponse<Any>> {
        return apiService.deleteUser(id)
    }
}

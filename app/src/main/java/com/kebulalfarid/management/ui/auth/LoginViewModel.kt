package com.kebulalfarid.management.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kebulalfarid.management.data.model.User
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.data.repository.AuthRepository
import kotlinx.coroutines.launch
import org.json.JSONObject

sealed class LoginState {
    data class Success(val user: User, val token: String) : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModel : ViewModel() {
    private val authRepository = AuthRepository(ApiClient.instance)

    private val _loginState = MutableLiveData<LoginState>()
    val loginState: LiveData<LoginState> get() = _loginState

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            try {
                val response = authRepository.login(email, pass)
                if (response.isSuccessful && response.body()?.success == true) {
                    val data = response.body()?.data
                    if (data != null) {
                        _loginState.postValue(LoginState.Success(data.user, data.token))
                    } else {
                        _loginState.postValue(LoginState.Error("Respon server kosong"))
                    }
                } else {
                    val errorMsg = try {
                        val errorStr = response.errorBody()?.string()
                        if (!errorStr.isNullOrEmpty()) {
                            val json = JSONObject(errorStr)
                            json.optString("message", "Email atau password salah (${response.code()})")
                        } else {
                            "Error HTTP ${response.code()}: ${response.message()}"
                        }
                    } catch (e: Exception) {
                        "Login gagal (${response.code()})"
                    }
                    _loginState.postValue(LoginState.Error(errorMsg))
                }
            } catch (e: Exception) {
                val connMsg = if (e.localizedMessage?.contains("connect", ignoreCase = true) == true ||
                    e.localizedMessage?.contains("timeout", ignoreCase = true) == true) {
                    "Tidak dapat terhubung ke Server API. Pastikan Laravel 'php artisan serve --host=0.0.0.0' aktif & IP laptop sesuai."
                } else {
                    "Error Koneksi: ${e.localizedMessage}"
                }
                _loginState.postValue(LoginState.Error(connMsg))
            }
        }
    }
}

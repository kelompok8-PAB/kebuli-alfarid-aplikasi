package com.kebulalfarid.management.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kebulalfarid.management.data.remote.ApiClient
import com.kebulalfarid.management.data.repository.AuthRepository
import kotlinx.coroutines.launch
import org.json.JSONObject

class LoginViewModel : ViewModel() {
    private val authRepository = AuthRepository(ApiClient.instance)

    private val _loginResult = MutableLiveData<Pair<Boolean, String?>>()
    val loginResult: LiveData<Pair<Boolean, String?>> get() = _loginResult

    private val _userRole = MutableLiveData<String?>()
    val userRole: LiveData<String?> get() = _userRole

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            try {
                val response = authRepository.login(email, pass)
                if (response.isSuccessful && response.body()?.success == true) {
                    val data = response.body()?.data
                    if (data != null) {
                        _userRole.postValue(data.user.role)
                        _loginResult.postValue(Pair(true, data.token))
                    } else {
                        _loginResult.postValue(Pair(false, "Data login kosong"))
                    }
                } else {
                    val errorMsg = try {
                        val errorStr = response.errorBody()?.string()
                        if (!errorStr.isNullOrEmpty()) {
                            JSONObject(errorStr).optString("message", "Email/password salah or error")
                        } else response.message()
                    } catch (e: Exception) {
                        "Login gagal (${response.code()})"
                    }
                    _loginResult.postValue(Pair(false, errorMsg))
                }
            } catch (e: Exception) {
                _loginResult.postValue(Pair(false, e.localizedMessage ?: "Terjadi kesalahan koneksi"))
            }
        }
    }
}

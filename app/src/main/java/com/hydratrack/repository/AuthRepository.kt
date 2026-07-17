package com.hydratrack.repository

import com.hydratrack.database.AppDatabase
import com.hydratrack.model.LoginRequest
import com.hydratrack.model.RegisterRequest
import com.hydratrack.model.TokenResponse
import com.hydratrack.network.ApiService
import com.hydratrack.utils.ApiResult
import com.hydratrack.utils.TokenManager
import com.hydratrack.utils.safeApiCall

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager,
    private val db: AppDatabase,
) {

    suspend fun login(email: String, password: String): ApiResult<TokenResponse> {
        val result = safeApiCall { api.login(LoginRequest(email.trim(), password)) }
        if (result is ApiResult.Success) {
            tokenManager.saveSession(result.data.accessToken, result.data.user.id)
        }
        return result
    }

    suspend fun register(
        name: String,
        username: String,
        email: String,
        password: String,
    ): ApiResult<TokenResponse> {
        val result = safeApiCall {
            api.register(RegisterRequest(name.trim(), username.trim(), email.trim(), password))
        }
        if (result is ApiResult.Success) {
            tokenManager.saveSession(result.data.accessToken, result.data.user.id)
        }
        return result
    }

    suspend fun isLoggedIn(): Boolean = tokenManager.getToken() != null

    suspend fun logout() {
        tokenManager.clear()
        db.userDao().clear()
        db.waterDao().clearLogs()
        db.waterDao().clearDays()
    }
}

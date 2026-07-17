package com.hydratrack.utils

import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
}

private data class ApiErrorBody(val detail: String?)

suspend fun <T> safeApiCall(block: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(block())
    } catch (e: HttpException) {
        val message = try {
            val body = e.response()?.errorBody()?.string()
            Gson().fromJson(body, ApiErrorBody::class.java)?.detail
        } catch (_: Exception) {
            null
        }
        ApiResult.Error(message ?: "Erro no servidor (${e.code()})", e.code())
    } catch (e: IOException) {
        ApiResult.Error("Sem conexão com o servidor")
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Erro inesperado")
    }
}

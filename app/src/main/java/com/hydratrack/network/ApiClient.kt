package com.hydratrack.network

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.hydratrack.utils.SessionManager
import com.hydratrack.utils.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.TimeZone
import java.util.concurrent.TimeUnit

object ApiClient {

    // Emulador Android: 10.0.2.2 aponta para o localhost do PC.
    // Celular físico: troque pelo IP do PC na rede local, ex: "http://192.168.0.10:8000/"
    const val BASE_URL = "http://10.0.2.2:8000/"

    fun create(tokenManager: TokenManager): ApiService {
        val authInterceptor = Interceptor { chain ->
            val tzOffsetMinutes = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 60000
            val builder = chain.request().newBuilder()
                .addHeader("X-TZ-Offset", tzOffsetMinutes.toString())
            val hadToken = tokenManager.getTokenSync() != null
            tokenManager.getTokenSync()?.let { token ->
                builder.addHeader("Authorization", "Bearer $token")
            }
            val response = chain.proceed(builder.build())
            if (response.code == 401 && hadToken &&
                !chain.request().url.encodedPath.startsWith("/auth")
            ) {
                runBlocking { tokenManager.clear() }
                SessionManager.notifySessionExpired()
            }
            response
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        val gson = GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .create()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }
}

package com.example.clinic_app.data.api

import android.content.Context
import android.content.SharedPreferences
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Default API Host (Supports local development & cloud deployments)
    private const val DEFAULT_BASE_URL = "http://10.0.2.2:5000/" // Android Emulator localhost bridge
    private const val PREFS_NAME = "dental_saas_prefs"
    private const val KEY_TOKEN = "jwt_token"
    private const val KEY_BASE_URL = "custom_base_url"

    private var sharedPreferences: SharedPreferences? = null
    private var apiServiceInstance: ApiService? = null

    fun init(context: Context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun saveToken(token: String) {
        sharedPreferences?.edit()?.putString(KEY_TOKEN, token)?.apply()
    }

    fun getToken(): String? {
        return sharedPreferences?.getString(KEY_TOKEN, null)
    }

    fun clearSession() {
        sharedPreferences?.edit()?.clear()?.apply()
    }

    fun saveBaseUrl(url: String) {
        val formatted = if (url.endsWith("/")) url else "$url/"
        sharedPreferences?.edit()?.putString(KEY_BASE_URL, formatted)?.apply()
        apiServiceInstance = null // Reset instance to recreate with new base URL
    }

    fun getBaseUrl(): String {
        return sharedPreferences?.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL
    }

    fun getApiService(): ApiService {
        if (apiServiceInstance == null) {
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val authInterceptor = Interceptor { chain ->
                val requestBuilder = chain.request().newBuilder()
                getToken()?.let { token ->
                    requestBuilder.addHeader("Authorization", "Bearer $token")
                }
                chain.proceed(requestBuilder.build())
            }

            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .addInterceptor(authInterceptor)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl(getBaseUrl())
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            apiServiceInstance = retrofit.create(ApiService::class.java)
        }
        return apiServiceInstance!!
    }
}

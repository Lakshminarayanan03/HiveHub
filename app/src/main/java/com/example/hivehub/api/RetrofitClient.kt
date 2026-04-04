package com.example.hivehub.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // 10.0.2.2 is the special IP to access localhost from Android Emulator
    private const val BASE_URL = "http://10.0.2.2/hivehub-backend/"

    private val logging = HttpLoggingInterceptor().apply {
        // Use BODY for debugging - shows full request/response including error messages
        // TODO: Change back to HEADERS in production to avoid logging sensitive data
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    val instance: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()

        retrofit.create(ApiService::class.java)
    }
}

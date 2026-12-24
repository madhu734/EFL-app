package com.example.data.api

import com.example.data.model.PocketBaseRelationAdapter
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val moshi = Moshi.Builder()
        .add(PocketBaseRelationAdapter())
        .add(com.example.data.model.FplUserAdapter())
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://localhost/") // Base URL is required by Retrofit (even when using @Url)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val apiService: EflApiService = retrofit.create(EflApiService::class.java)
}

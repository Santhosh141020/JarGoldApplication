package com.example.jargoldapplication.data.repository

import android.util.Log
import com.example.jargoldapplication.data.apiservice.ApiService
import com.example.jargoldapplication.data.model.OnboardingData
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class Repository {

    val okHttpClient : OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .build()

    val retrofit : Retrofit = Retrofit.Builder()
        .client(okHttpClient)
        .baseUrl("https://myjar.app/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiService : ApiService = retrofit.create(ApiService::class.java)

    suspend fun getJson(): Result<OnboardingData> {
        val data = apiService.getJson()
        return if(data.isSuccess)
            Result.success(data)
        else
            Result.failure(Exception("Api Call Failed"))
    }
}
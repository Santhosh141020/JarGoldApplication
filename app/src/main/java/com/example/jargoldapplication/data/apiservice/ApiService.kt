package com.example.jargoldapplication.data.apiservice

import com.example.jargoldapplication.data.model.OnboardingData
import retrofit2.http.GET

interface ApiService {

    @GET("_assets/shared/education-metadata.json")
    suspend fun getJson() : OnboardingData
}
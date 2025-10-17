package com.example.jargoldapplication.data.model

import com.google.gson.annotations.SerializedName

data class OnboardingData(
    @SerializedName("success")
    val isSuccess : Boolean = false,

    @SerializedName("data")
    val data : ManualBuyEducationDataWrapper = ManualBuyEducationDataWrapper()
)

package com.example.jargoldapplication.data.model

import com.google.gson.annotations.SerializedName

data class ManualBuyEducationDataWrapper(
    @SerializedName("manualBuyEducationData")
    val manualBuyEducationData : ManualBuyEducationData = ManualBuyEducationData()
)

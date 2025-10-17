package com.example.jargoldapplication.data.model

import com.google.gson.annotations.SerializedName

data class EducationCardData(
    @SerializedName("image")
    val imageUrl : String,

    @SerializedName("collapsedStateText")
    val collapsedStateText : String,

    @SerializedName("expandStateText")
    val expandStateText : String,

    @SerializedName("backGroundColor")
    val backGroundColor : String,

    @SerializedName("strokeStartColor")
    val strokeStartColor : String,

    @SerializedName("strokeEndColor")
    val strokeEndColor : String,

    @SerializedName("startGradient")
    val startGradient : String,

    @SerializedName("endGradient")
    val endGradient : String,

)

package com.example.jargoldapplication.data.model

import com.google.gson.annotations.SerializedName

data class SaveButtonData(
    @SerializedName("text")
    val text: String = "Go to Next Page",

    @SerializedName("backgroundColor")
    val backgroundColor: String = "#FFFFFF",

    @SerializedName("textColor")
    val textColor: String = "#000000",


    @SerializedName("strokeColor")
    val strokeColor: String = "",

    @SerializedName("icon")
    val icon: String? = null,

    @SerializedName("order")
    val order: String? = null,
)

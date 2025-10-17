package com.example.jargoldapplication.data.model

import com.google.gson.annotations.SerializedName

data class ManualBuyEducationData(
    @SerializedName("toolBarText")
    val toolBarText: String = "",

    @SerializedName("educationCardList")
    val educationCardList: List<EducationCardData> = listOf(),

    @SerializedName("saveButtonCta")
    val saveButtonData: SaveButtonData = SaveButtonData(),

    @SerializedName("collapseCardTiltInterval")
    val collapseCardTiltInterval: Long = 1000L,

    @SerializedName("collapseExpandIntroInterval")
    val collapseExpandIntroInterval: Long = 1000L,

    @SerializedName("bottomToCenterTranslationInterval")
    val bottomToCenterTranslationInterval: Long = 1000L,

    @SerializedName("expandCardStayInterval")
    val expandCardStayInterval: Long = 1000L,

    @SerializedName("shouldShowBeforeNavigating")
    val shouldShowBeforeNavigating: Boolean = false


)

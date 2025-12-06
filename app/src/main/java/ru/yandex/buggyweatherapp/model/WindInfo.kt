package ru.yandex.buggyweatherapp.model

import com.google.gson.annotations.SerializedName

data class WindInfo(
    @SerializedName("speed") val speed: Double?,
    @SerializedName("deg") val direction: Int?,
)
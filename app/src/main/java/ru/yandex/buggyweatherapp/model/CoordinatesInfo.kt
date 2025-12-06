package ru.yandex.buggyweatherapp.model

import com.google.gson.annotations.SerializedName

data class CoordinatesInfo(
    @SerializedName("lon") val lon: Double?,
    @SerializedName("lat") val lat: Double?
)
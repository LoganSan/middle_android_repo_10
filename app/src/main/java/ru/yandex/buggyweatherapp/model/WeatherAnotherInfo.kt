package ru.yandex.buggyweatherapp.model

import com.google.gson.annotations.SerializedName

data class WeatherAnotherInfo(
    @SerializedName("country") val country: String?,
    @SerializedName("sunrise") val sunrise: Long?,
    @SerializedName("sunset") val sunset: Long?
)
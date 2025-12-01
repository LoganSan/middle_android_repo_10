package ru.yandex.buggyweatherapp.model

import com.google.gson.annotations.SerializedName

data class WeatherConditionInfo(
    @SerializedName("description") val description: String?,
    @SerializedName("icon") val icon: String?
)
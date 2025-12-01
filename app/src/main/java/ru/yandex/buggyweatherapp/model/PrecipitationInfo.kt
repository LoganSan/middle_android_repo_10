package ru.yandex.buggyweatherapp.model

import com.google.gson.annotations.SerializedName

data class PrecipitationInfo(
    @SerializedName("1h") val oneHour: Double?
)
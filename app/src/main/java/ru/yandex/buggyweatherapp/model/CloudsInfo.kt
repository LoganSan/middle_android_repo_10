package ru.yandex.buggyweatherapp.model

import com.google.gson.annotations.SerializedName

data class CloudsInfo(
    @SerializedName("all") val all: Int?
)
package ru.yandex.buggyweatherapp.model

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    @SerializedName("coord") val coordinates: CoordinatesInfo?,
    @SerializedName("weather") val weatherConditions: List<WeatherConditionInfo>?,
    @SerializedName("main") val main: WeatherInfo?,
    @SerializedName("wind") val wind: WindInfo?,
    @SerializedName("rain") val rain: PrecipitationInfo?,
    @SerializedName("snow") val snow: PrecipitationInfo?,
    @SerializedName("clouds") val clouds: CloudsInfo?,
    @SerializedName("sys") val anotherInfo: WeatherAnotherInfo?,
    @SerializedName("dt") val dt: Long?,
    @SerializedName("timezone") val timezone: Int?,
    @SerializedName("id") val id: Long?,
    @SerializedName("name") val cityName: String?,
    @SerializedName("cod") val cod: Int?
)
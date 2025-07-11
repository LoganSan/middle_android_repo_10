package ru.yandex.buggyweatherapp.model

data class WeatherResponse(
    val name: String,
    val coord: Coord,
    val weather: List<Weather>,
    val main: Main,
    val wind: Wind,
    val sys: Sys,
    val clouds: Clouds?,
    val dt: Long,
    val timezone: Int?,
    val rain: Precipitation?,
    val snow: Precipitation?
)
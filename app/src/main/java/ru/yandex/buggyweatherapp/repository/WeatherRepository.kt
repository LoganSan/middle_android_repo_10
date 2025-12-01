package ru.yandex.buggyweatherapp.repository

import ru.yandex.buggyweatherapp.model.Location
import ru.yandex.buggyweatherapp.model.WeatherData

interface WeatherRepository {
    suspend fun getWeatherByLocation(location: Location): WeatherData?
    suspend fun getWeatherByCity(cityName: String): WeatherData?
}
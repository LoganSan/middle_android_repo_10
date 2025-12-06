package ru.yandex.buggyweatherapp.repository

import android.util.Log
import jakarta.inject.Inject
import ru.yandex.buggyweatherapp.api.ApiCredentials
import ru.yandex.buggyweatherapp.api.WeatherApiService
import ru.yandex.buggyweatherapp.model.Location
import ru.yandex.buggyweatherapp.model.WeatherData
import ru.yandex.buggyweatherapp.utils.toDomain

class WeatherRepositoryImpl @Inject constructor(
    private val weatherApi: WeatherApiService,
    private val apiCredentials: ApiCredentials
): WeatherRepository {
    override suspend fun getWeatherByLocation(location: Location): WeatherData? {
        try {
            return weatherApi.getWeatherByLocation(
                latitude = location.latitude,
                longitude = location.longitude,
                apiKey = apiCredentials.apiKey
            ).toDomain()
        } catch (e: Exception) {
            Log.e(TAG, "Exception: ${e.localizedMessage}", e)
            throw e
        }
    }

    override suspend fun getWeatherByCity(cityName: String): WeatherData? {
        try {
            return weatherApi.getWeatherByCity(
                cityName = cityName,
                apiKey = apiCredentials.apiKey
            ).toDomain()
        } catch (e: Exception) {
            Log.e(TAG, "Exception: ${e.localizedMessage}", e)
            throw e
        }
    }

    companion object {
        private const val TAG = "WeatherRepositoryImpl"
    }
}
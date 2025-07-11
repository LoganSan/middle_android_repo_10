package ru.yandex.buggyweatherapp.repository

import android.util.Log
import ru.yandex.buggyweatherapp.api.WeatherApiService
import ru.yandex.buggyweatherapp.model.Location
import ru.yandex.buggyweatherapp.model.WeatherData
import ru.yandex.buggyweatherapp.model.WeatherResponse
import javax.inject.Inject

class WeatherRepository @Inject constructor(
    private val weatherApi: WeatherApiService
) : IWeatherRepository {

    private var cachedWeatherData: WeatherData? = null
    
    override suspend fun getWeatherData(location: Location): WeatherData? {
        return try {
            val response = weatherApi.getCurrentWeather(location.latitude, location.longitude)
            val weatherData = parseWeatherData(response)
            cachedWeatherData = weatherData
            weatherData
        } catch (e: Exception) {
            Log.e("WeatherRepository", "Error fetching weather", e)
            return null
        }
    }
    
    override suspend fun getWeatherByCity(cityName: String): WeatherData? {
        return try {
            val response = weatherApi.getWeatherByCity(cityName)
            parseWeatherData(response)
        } catch (e: Exception) {
            Log.e("WeatherRepository", "Error fetching weather by city", e)
            return null
        }
    }

    private fun parseWeatherData(response: WeatherResponse): WeatherData {
        val main = response.main
        val wind = response.wind
        val sys = response.sys
        val weather = response.weather.first()
        val clouds = response.clouds
        
        return WeatherData(
            cityName = response.name,
            country = sys.country,
            temperature = main.temp,
            feelsLike = main.feelsLike,
            minTemp = main.temp,
            maxTemp = main.temp,
            humidity = main.humidity,
            pressure = main.pressure,
            windSpeed = wind.speed,
            windDirection = wind.deg,
            description = weather.description,
            icon = weather.icon,
            cloudiness = clouds?.all ?: 0,
            sunriseTime = sys.sunrise,
            sunsetTime = sys.sunset,
            timezone = response.timezone ?: 0,
            timestamp = response.dt,
            rawApiData = response.toString(),
            rain = response.rain?.oneHour,
            snow = response.snow?.oneHour
        )
    }
}
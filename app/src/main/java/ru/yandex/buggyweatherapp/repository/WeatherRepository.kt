package ru.yandex.buggyweatherapp.repository

import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import ru.yandex.buggyweatherapp.api.RetrofitInstance
import ru.yandex.buggyweatherapp.model.Location
import ru.yandex.buggyweatherapp.model.WeatherData

class WeatherRepository {

    private val weatherApi = RetrofitInstance.weatherApi

    private var cachedWeatherData: WeatherData? = null

    fun getWeatherData(location: Location, callback: (WeatherData?, Exception?) -> Unit) {
        callback(cachedWeatherData, null)
        weatherApi.getCurrentWeather(location.latitude, location.longitude)
            .enqueue(
                object : Callback<JsonObject> {
                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        if (response.isSuccessful && response.body() != null) {
                            try {
                                val json = response.body()!!
                                val weatherData = parseWeatherData(json)
                                cachedWeatherData = weatherData
                                callback(weatherData, null)
                            } catch (e: Exception) {
                                callback(null, e)
                            }
                        } else {
                            callback(null, Exception("API Error: ${response.code()}"))
                        }
                    }

                    override fun onFailure(call: Call<JsonObject>, throwable: Throwable) {
                        callback(null, Exception(throwable))
                    }
                }
            )
    }

    fun getWeatherByCity(cityName: String, callback: (WeatherData?, Exception?) -> Unit) {
        callback(cachedWeatherData, null)
        weatherApi.getWeatherByCity(cityName)
            .enqueue(
                object : Callback<JsonObject> {
                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        if (response.isSuccessful && response.body() != null) {
                            try {
                                val json = response.body()!!
                                val weatherData = parseWeatherData(json)
                                cachedWeatherData = weatherData
                                callback(weatherData, null)
                            } catch (e: Exception) {
                                callback(null, e)
                            }
                        } else {
                            callback(null, Exception("API Error: ${response.code()}"))
                        }
                    }

                    override fun onFailure(call: Call<JsonObject>, throwable: Throwable) {
                        callback(null, Exception(throwable))
                    }
                }
            )
    }

    private fun parseWeatherData(json: JsonObject): WeatherData {
        val main = json.getAsJsonObject("main")
        val wind = json.getAsJsonObject("wind")
        val sys = json.getAsJsonObject("sys")
        val weather = json.getAsJsonArray("weather")
            .get(0).asJsonObject
        val clouds = json.getAsJsonObject("clouds")

        return WeatherData(
            cityName = json.get("name").asString,
            country = sys.get("country").asString,
            temperature = main.get("temp").asDouble,
            feelsLike = main.get("feels_like").asDouble,
            minTemp = main.get("temp_min").asDouble,
            maxTemp = main.get("temp_max").asDouble,
            humidity = main.get("humidity").asInt,
            pressure = main.get("pressure").asInt,
            windSpeed = wind.get("speed").asDouble,
            windDirection = if (wind.has("deg")) wind.get("deg").asInt else 0,
            description = weather.get("description").asString,
            icon = weather.get("icon").asString,
            cloudiness = clouds.get("all").asInt,
            sunriseTime = sys.get("sunrise").asLong,
            sunsetTime = sys.get("sunset").asLong,
            timezone = json.get("timezone").asInt,
            timestamp = json.get("dt").asLong,
            rawApiData = json.toString(),
            rain = if (json.has("rain") && json.getAsJsonObject("rain")
                    .has("1h"))
                json.getAsJsonObject("rain")
                    .get("1h").asDouble else null,
            snow = if (json.has("snow") && json.getAsJsonObject("snow")
                    .has("1h"))
                json.getAsJsonObject("snow")
                    .get("1h").asDouble else null
        )
    }
}
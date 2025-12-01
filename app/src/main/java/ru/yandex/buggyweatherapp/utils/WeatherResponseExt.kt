package ru.yandex.buggyweatherapp.utils

import com.google.gson.Gson
import ru.yandex.buggyweatherapp.model.WeatherData
import ru.yandex.buggyweatherapp.model.WeatherResponse

fun WeatherResponse.toDomain() = WeatherData(
    cityName = cityName.orEmpty(),
    country = anotherInfo?.country.orEmpty(),
    temperature = main?.temp ?: 0.0,
    feelsLike = main?.feelsLike ?: 0.0,
    minTemp = main?.tempMin ?: 0.0,
    maxTemp = main?.tempMax ?: 0.0,
    humidity = main?.humidity ?: 0,
    pressure = main?.pressure ?: 0,
    windSpeed = wind?.speed ?: 0.0,
    windDirection = wind?.direction ?: 0,
    description = weatherConditions?.firstOrNull()?.description.orEmpty(),
    icon = weatherConditions?.firstOrNull()?.icon,
    rain = rain?.oneHour,
    snow = snow?.oneHour,
    cloudiness = clouds?.all ?: 0,
    sunriseTime = anotherInfo?.sunrise ?: 0,
    sunsetTime = anotherInfo?.sunset ?: 0,
    timezone = timezone ?: 0,
    timestamp = dt ?: (System.currentTimeMillis() / 1000),
    rawApiData = Gson().toJson(this)
)
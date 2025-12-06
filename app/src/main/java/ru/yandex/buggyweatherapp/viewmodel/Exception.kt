package ru.yandex.buggyweatherapp.viewmodel

import androidx.annotation.StringRes
import ru.yandex.buggyweatherapp.R

sealed class Exception(@StringRes val resId: Int) {
    data object UnableGetCurrentLocation: Exception(resId = R.string.location_error)
    data object CityNameCannotBeEmpty: Exception(resId = R.string.city_name_cannot_be_empty)

    data object CannotGetWeatherDate: Exception(resId = R.string.cannot_get_weather_data)
    data object LocationPermissionNoGranted: Exception(resId = R.string.no_location_permission)
    data class Unknown(val msg: String): Exception(resId = R.string.network_error)
}
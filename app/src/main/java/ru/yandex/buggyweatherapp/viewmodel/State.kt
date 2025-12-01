package ru.yandex.buggyweatherapp.viewmodel

import ru.yandex.buggyweatherapp.model.WeatherData

sealed class State {
    data object Initial: State()
    data object Loading: State()
    data class Error(val exception: Exception): State()
    data class Success(val data: WeatherData): State()
}
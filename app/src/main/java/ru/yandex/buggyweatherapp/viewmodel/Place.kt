package ru.yandex.buggyweatherapp.viewmodel

import ru.yandex.buggyweatherapp.model.Location

sealed class Place {
    data object None: Place()
    data class Coordinates(val location: Location): Place()
    data class CityName(val name: String): Place()
}
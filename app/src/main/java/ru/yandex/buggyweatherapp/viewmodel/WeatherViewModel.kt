package ru.yandex.buggyweatherapp.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.yandex.buggyweatherapp.model.Location
import ru.yandex.buggyweatherapp.model.WeatherData
import ru.yandex.buggyweatherapp.repository.LocationRepository
import ru.yandex.buggyweatherapp.repository.WeatherRepository

class WeatherViewModel : ViewModel() {

    private val weatherRepository by lazy { WeatherRepository() }
    private val locationRepository by lazy { LocationRepository() }

    private val currentLocation = MutableLiveData<Location?>()

    val weatherData = MutableLiveData<WeatherData?>()
    val isLoading = MutableLiveData<Boolean>()
    val error = MutableLiveData<String?>()
    val cityName = MutableLiveData<String?>()

    fun initialize() {
        fetchCurrentLocationWeather()

        viewModelScope.launch {
            while (true) {
                delay(60_000)
                currentLocation.value?.let { location ->
                    getWeatherForLocation(location)
                }
            }
        }
    }

    fun fetchCurrentLocationWeather() {
        isLoading.value = true
        error.value = null

        locationRepository.getCurrentLocation { location ->
            if (location != null) {
                currentLocation.value = location

                val cityNameFromLocation = locationRepository.getCityNameFromLocation(location)
                cityName.value = cityNameFromLocation

                getWeatherForLocation(location)
            } else {
                isLoading.value = false
                error.value = "Unable to get current location"
            }
        }
    }

    private fun getWeatherForLocation(location: Location) {
        isLoading.value = true
        error.value = null

        weatherRepository.getWeatherData(location) { data, exception ->
            isLoading.value = false
            if (data != null) {
                weatherData.value = data
                error.value = null
            } else {
                weatherData.value = null
                error.value = exception?.message ?: "Unknown error"
            }
        }
    }

    fun searchWeatherByCity(city: String) {
        if (city.isBlank()) {
            error.value = "City name cannot be empty"
            return
        }

        isLoading.value = true
        error.value = null

        weatherRepository.getWeatherByCity(city) { data, exception ->
            isLoading.value = false
            if (data != null) {
                weatherData.value = data
                cityName.value = data.cityName
                currentLocation.value = Location(0.0, 0.0, data.cityName)
                error.value = null
            } else {
                weatherData.value = null
                error.value = exception?.message ?: "Unknown error"
            }
        }
    }

    fun toggleFavorite() {
        weatherData.value?.let {
            it.isFavorite = !it.isFavorite
            weatherData.value = it
        }
    }
}
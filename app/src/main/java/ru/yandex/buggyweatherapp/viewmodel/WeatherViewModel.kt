package ru.yandex.buggyweatherapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.yandex.buggyweatherapp.model.Location
import ru.yandex.buggyweatherapp.model.WeatherData
import ru.yandex.buggyweatherapp.repository.LocationRepository
import ru.yandex.buggyweatherapp.repository.WeatherRepository
import ru.yandex.buggyweatherapp.utils.timer
import kotlin.time.Duration.Companion.minutes

@HiltViewModel
class WeatherViewModel @Inject constructor (
    private val weatherRepository: WeatherRepository,
    private val locationRepository: LocationRepository
) : ViewModel() {
    private var getWeatherJob: Job? = null

    private val place = MutableStateFlow<Place>(Place.None)
    private val _state = MutableStateFlow<State>(State.Initial)
    val state = _state.asStateFlow()

    init {
        startAutoRefresh()
    }

    fun fetchCurrentLocationWeather() {
        viewModelScope.launch {
            _state.value = State.Loading

            val location = locationRepository.getCurrentLocation()
            if (location == null) {
                _state.value = State.Error(exception = Exception.UnableGetCurrentLocation)
                return@launch
            }

            getWeatherForLocation(location)
        }
    }
    
    private fun getWeatherForLocation(location: Location) {

        getWeatherJob = viewModelScope.launch {
            place.value = Place.Coordinates(location = location)

            _state.update { if (it is State.Error) State.Loading else it }

            try {
                val weather = weatherRepository.getWeatherByLocation(location = location)
                val cityName = locationRepository.getCityNameFromLocation(location = location)
                _state.value = mapToState(cityName, weather)
            } catch (e: java.lang.Exception) {
                _state.value = State.Error(exception = Exception.Unknown(e.toString()))
            }
        }
    }
    
    fun searchWeatherByCity(city: String) {
        val cityName = city.trim()

        if (cityName.isBlank()) {
            _state.value = State.Error(exception = Exception.CityNameCannotBeEmpty)
        }

        getWeatherJob = viewModelScope.launch {
            place.value = Place.CityName(name = cityName)

            _state.update { if (it is State.Error) State.Loading else it }

            try {
                val weather = weatherRepository.getWeatherByCity(cityName = cityName)
                _state.value = mapToState(cityName, weather)
            } catch (e: java.lang.Exception) {
                _state.value = State.Error(exception = Exception.Unknown(e.toString()))
            }
        }
    }

    private fun mapToState(cityName: String?, weather: WeatherData?): State {
        if (weather == null) {
            return State.Error(exception = Exception.CannotGetWeatherDate)
        }

        return State.Success(
            weather.copy(
                cityName = cityName ?: weather.cityName,
                icon = weather.icon?.let { WEATHER_ICON_URI_PATTERN.format(it) }
            )
        )
    }

    private fun startAutoRefresh() {
        timer(interval = REFRESH_INTERVAL_MIN.minutes)
            .onEach {
                when (val place = place.value) {
                    is Place.CityName -> searchWeatherByCity(city = place.name)
                    is Place.Coordinates -> getWeatherForLocation(location = place.location)
                    Place.None -> {}
                }
            }
            .launchIn(viewModelScope)
    }

    fun toggleFavorite() {
        val state = _state.value
        if (state !is State.Success) return
        val data = state.data
        _state.value = state.copy(data = data.copy(isFavorite = !data.isFavorite))
    }

    fun locationPermissionDenied() {
        _state.value = State.Error(exception = Exception.LocationPermissionNoGranted)
    }

    companion object {
        private const val REFRESH_INTERVAL_MIN = 1
        private const val WEATHER_ICON_URI_PATTERN = "https://openweathermap.org/img/wn/%s@2x.png"
    }
}
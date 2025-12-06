package ru.yandex.buggyweatherapp.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.yandex.buggyweatherapp.ui.components.LocationSearch
import ru.yandex.buggyweatherapp.ui.components.RequestLocationPermissionsEffect
import ru.yandex.buggyweatherapp.ui.components.WeatherCard
import ru.yandex.buggyweatherapp.viewmodel.State
import ru.yandex.buggyweatherapp.viewmodel.WeatherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    modifier: Modifier = Modifier,
    viewModel: WeatherViewModel = viewModel(),
) {
    var requestLocationKey by remember { mutableIntStateOf(0) }

    RequestLocationPermissionsEffect(
        trigger = requestLocationKey,
        onGranted = viewModel::fetchCurrentLocationWeather,
        onDenied = viewModel::locationPermissionDenied
    )

    val state = viewModel.state.collectAsState()
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LocationSearch(onCitySearch = viewModel::searchWeatherByCity) {
            requestLocationKey++
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        when (val state = state.value) {
            State.Initial,
            State.Loading -> {
                Text("Loading weather data...")
            }

            is State.Error -> {
                Text(
                    text = stringResource(state.exception.resId),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(8.dp)
                )
            }
            is State.Success -> {
                WeatherCard(
                    weather = state.data,
                    onFavoriteClick = { viewModel.toggleFavorite() },
                    onRefreshClick = { viewModel.fetchCurrentLocationWeather() }
                )
            }
        }
    }
}
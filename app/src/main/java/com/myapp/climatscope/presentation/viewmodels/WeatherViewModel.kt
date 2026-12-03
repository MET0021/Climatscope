package com.myapp.climatscope.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.myapp.climatscope.domain.entities.Weather
import com.myapp.climatscope.domain.usecases.GetWeatherUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** État immuable de l'écran météo : une seule valeur possible à la fois. */
sealed interface WeatherUiState {
    /** Aucune ville sélectionnée. */
    data object Empty : WeatherUiState

    data class Loading(val cityName: String) : WeatherUiState

    data class Success(val cityName: String, val weather: Weather) : WeatherUiState

    data class Error(val cityName: String, val message: String) : WeatherUiState
}

class WeatherViewModel(
    private val getWeatherUseCase: GetWeatherUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Empty)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun loadWeatherForCity(cityName: String) {
        if (cityName.isBlank()) return

        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading(cityName)
            val result = runCatching { getWeatherUseCase(cityName) }
                .getOrElse { Result.failure(it) }
            _uiState.value = result.fold(
                onSuccess = { weather -> WeatherUiState.Success(cityName, weather) },
                onFailure = { error ->
                    WeatherUiState.Error(
                        cityName = cityName,
                        message = error.message ?: UNKNOWN_ERROR
                    )
                }
            )
        }
    }

    /** Affiche directement une météo obtenue par géolocalisation. */
    fun setLocationWeather(weather: Weather, locationDescription: String) {
        _uiState.value = WeatherUiState.Success(locationDescription, weather)
    }

    fun refreshWeather() {
        cityNameOrNull()?.let { loadWeatherForCity(it) }
    }

    fun clearWeather() {
        _uiState.value = WeatherUiState.Empty
    }

    /** Revient à l'état vide après l'affichage d'une erreur. */
    fun clearError() {
        if (_uiState.value is WeatherUiState.Error) {
            _uiState.value = WeatherUiState.Empty
        }
    }

    private fun cityNameOrNull(): String? = when (val state = _uiState.value) {
        WeatherUiState.Empty -> null
        is WeatherUiState.Loading -> state.cityName
        is WeatherUiState.Success -> state.cityName
        is WeatherUiState.Error -> state.cityName
    }

    private companion object {
        const val UNKNOWN_ERROR = "Erreur lors du chargement de la météo"
    }
}

class WeatherViewModelFactory(
    private val getWeatherUseCase: GetWeatherUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WeatherViewModel(getWeatherUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

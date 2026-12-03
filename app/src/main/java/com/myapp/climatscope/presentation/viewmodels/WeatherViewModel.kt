package com.myapp.climatscope.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.myapp.climatscope.domain.entities.Forecast
import com.myapp.climatscope.domain.entities.Weather
import com.myapp.climatscope.domain.usecases.GetForecastUseCase
import com.myapp.climatscope.domain.usecases.GetWeatherUseCase
import com.myapp.climatscope.presentation.UiErrorKind
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** État immuable de l'écran météo : une seule valeur possible à la fois. */
sealed interface WeatherUiState {
    /** Aucune ville sélectionnée. */
    data object Empty : WeatherUiState

    data class Loading(val cityName: String) : WeatherUiState

    /**
     * Météo affichée. [forecast] arrive après coup : il peut être absent si son chargement
     * a échoué, sans remettre en cause la météo actuelle.
     */
    data class Success(
        val cityName: String,
        val weather: Weather,
        val updatedAtMillis: Long,
        val forecast: Forecast? = null,
        /** Vrai pendant une actualisation déclenchée par l'utilisateur : les données restent affichées. */
        val isRefreshing: Boolean = false,
        /** Échec de la dernière actualisation ; les données précédentes restent affichées. */
        val refreshError: UiErrorKind? = null
    ) : WeatherUiState

    data class Error(val cityName: String, val kind: UiErrorKind) : WeatherUiState
}

class WeatherViewModel(
    private val getWeatherUseCase: GetWeatherUseCase,
    private val getForecastUseCase: GetForecastUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Empty)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun loadWeatherForCity(cityName: String) {
        if (cityName.isBlank()) return
        _uiState.value = WeatherUiState.Loading(cityName)
        fetchWeather(cityName)
    }

    /** Affiche directement une météo obtenue par géolocalisation. */
    fun setLocationWeather(weather: Weather, locationDescription: String) {
        showWeather(locationDescription, weather)
    }

    /**
     * Actualise la ville courante. Si des données sont déjà affichées, elles restent visibles
     * pendant le chargement, et un échec n'en efface pas l'affichage.
     */
    fun refreshWeather() {
        val city = cityNameOrNull() ?: return
        when (val current = _uiState.value) {
            is WeatherUiState.Success -> {
                _uiState.value = current.copy(isRefreshing = true, refreshError = null)
                fetchWeather(city)
            }
            else -> loadWeatherForCity(city)
        }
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

    private fun fetchWeather(cityName: String) {
        viewModelScope.launch {
            val result = runCatching { getWeatherUseCase(cityName) }
                .getOrElse { Result.failure(it) }
            result.fold(
                onSuccess = { weather -> showWeather(cityName, weather) },
                onFailure = { error -> onFetchFailed(cityName, UiErrorKind.from(error)) }
            )
        }
    }

    private fun onFetchFailed(cityName: String, kind: UiErrorKind) {
        val current = _uiState.value
        _uiState.value = if (current is WeatherUiState.Success) {
            current.copy(isRefreshing = false, refreshError = kind)
        } else {
            WeatherUiState.Error(cityName = cityName, kind = kind)
        }
    }

    private fun showWeather(cityName: String, weather: Weather) {
        val success = WeatherUiState.Success(
            cityName = cityName,
            weather = weather,
            updatedAtMillis = System.currentTimeMillis()
        )
        _uiState.value = success
        loadForecast(success)
    }

    /** Charge les prévisions sans bloquer l'affichage ; ignoré si la ville a changé entre-temps. */
    private fun loadForecast(shown: WeatherUiState.Success) {
        viewModelScope.launch {
            getForecastUseCase(shown.weather.latitude, shown.weather.longitude).onSuccess { forecast ->
                _uiState.update { current ->
                    if (current is WeatherUiState.Success && current.weather == shown.weather) {
                        current.copy(forecast = forecast)
                    } else {
                        current
                    }
                }
            }
        }
    }

    private fun cityNameOrNull(): String? = when (val state = _uiState.value) {
        WeatherUiState.Empty -> null
        is WeatherUiState.Loading -> state.cityName
        is WeatherUiState.Success -> state.cityName
        is WeatherUiState.Error -> state.cityName
    }
}

class WeatherViewModelFactory(
    private val getWeatherUseCase: GetWeatherUseCase,
    private val getForecastUseCase: GetForecastUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WeatherViewModel(getWeatherUseCase, getForecastUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

package com.myapp.climatscope.presentation.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myapp.climatscope.ClimatScopeApplication
import com.myapp.climatscope.R
import com.myapp.climatscope.domain.entities.City
import com.myapp.climatscope.presentation.components.home.*
import com.myapp.climatscope.presentation.theme.Spacing
import com.myapp.climatscope.presentation.viewmodels.CitiesUiState
import com.myapp.climatscope.presentation.viewmodels.CityViewModel
import com.myapp.climatscope.presentation.viewmodels.WeatherUiState
import com.myapp.climatscope.presentation.viewmodels.WeatherViewModel
import kotlinx.coroutines.launch
import androidx.compose.foundation.isSystemInDarkTheme
import com.myapp.climatscope.presentation.theme.moodFromIconUrl
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
import com.myapp.climatscope.presentation.theme.motionTween
import com.myapp.climatscope.presentation.theme.rememberReduceMotion
import com.myapp.climatscope.presentation.components.home.ForecastSection
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import com.myapp.climatscope.presentation.components.home.OfflineBanner

/** Ville affichée quand la géolocalisation n'est pas disponible. */
private const val FALLBACK_CITY = "Paris"

private val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    weatherViewModel: WeatherViewModel,
    cityViewModel: CityViewModel = viewModel()
) {
    val cityUiState by cityViewModel.uiState.collectAsStateWithLifecycle()
    val weatherUiState by weatherViewModel.uiState.collectAsStateWithLifecycle()
    var showCitySheet by rememberSaveable { mutableStateOf(false) }
    var locationDenied by rememberSaveable { mutableStateOf(false) }

    val app = LocalContext.current.applicationContext as ClimatScopeApplication
    val scope = rememberCoroutineScope()

    /** Charge la météo de la position actuelle ; en cas d'échec, se replie sur [FALLBACK_CITY]. */
    fun loadMyLocationWeather() {
        scope.launch {
            app.dependencyContainer.getWeatherByLocationUseCase().invoke().fold(
                onSuccess = { (weather, _, cityName) ->
                    weatherViewModel.setLocationWeather(weather, cityName)
                },
                onFailure = { weatherViewModel.loadWeatherForCity(FALLBACK_CITY) }
            )
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.values.any { it }
        locationDenied = !granted
        if (granted) loadMyLocationWeather()
    }

    // Au premier lancement, demander la position plutôt que charger une ville par défaut.
    LaunchedEffect(Unit) {
        if (weatherUiState is WeatherUiState.Empty) {
            locationPermissionLauncher.launch(LOCATION_PERMISSIONS)
        }
    }

    val accent = (weatherUiState as? WeatherUiState.Success)
        ?.let { moodFromIconUrl(it.weather.iconUrl).accent }
        ?: MaterialTheme.colorScheme.primary
    val accentAlpha = if (isSystemInDarkTheme()) 0.3f else 0.16f
    val reduceMotion = rememberReduceMotion()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(accent.copy(alpha = accentAlpha), MaterialTheme.colorScheme.background)
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HomeTopBar(
                onLocationClick = {
                    if (app.dependencyContainer.locationService.hasLocationPermission()) {
                        locationDenied = false
                        loadMyLocationWeather()
                    } else {
                        locationPermissionLauncher.launch(LOCATION_PERMISSIONS)
                    }
                },
                onCitiesClick = { showCitySheet = true }
            )

            PullToRefreshBox(
                isRefreshing = (weatherUiState as? WeatherUiState.Success)?.isRefreshing == true,
                onRefresh = { weatherViewModel.refreshWeather() },
                modifier = Modifier.fillMaxSize()
            ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = Spacing.screenGutter,
                    end = Spacing.screenGutter,
                    bottom = Spacing.l
                ),
                verticalArrangement = Arrangement.spacedBy(Spacing.l)
            ) {
                item {
                    WeatherHero(
                        state = weatherUiState,
                        locationDenied = locationDenied,
                        onRetry = { weatherViewModel.refreshWeather() },
                        onAllowLocation = { locationPermissionLauncher.launch(LOCATION_PERMISSIONS) },
                        onChooseCity = { showCitySheet = true }
                    )
                }

                item {
                    Column {
                        AnimatedVisibility(
                            visible = weatherUiState is WeatherUiState.Success,
                            enter = if (reduceMotion) EnterTransition.None else fadeIn(motionTween(false)) + expandVertically(),
                            exit = ExitTransition.None
                        ) {
                            (weatherUiState as? WeatherUiState.Success)?.let { success ->
                                WeatherMetricsRow(weather = success.weather)
                            }
                        }
                    }
                }

                (weatherUiState as? WeatherUiState.Success)?.forecast?.let { forecast ->
                    item { ForecastSection(forecast = forecast) }
                }

                item {
                    FavoriteCitiesSection(
                        cities = (cityUiState as? CitiesUiState.Success)?.cities.orEmpty(),
                        onCityClick = { weatherViewModel.loadWeatherForCity(it.name) },
                        onAddCityClick = { showCitySheet = true }
                    )
                }
            }
            }
        }
    }

    if (showCitySheet) {
        HomeCityBottomSheet(
            cities = (cityUiState as? CitiesUiState.Success)?.cities.orEmpty(),
            isLoading = cityUiState.isBusy(),
            onCitySelected = { city: City ->
                weatherViewModel.loadWeatherForCity(city.name)
                showCitySheet = false
            },
            onAddCity = { cityViewModel.createCity(it) },
            onDeleteCity = { cityViewModel.deleteCity(it) },
            onDismiss = { showCitySheet = false }
        )
    }
}

@Composable
private fun WeatherHero(
    state: WeatherUiState,
    locationDenied: Boolean,
    onRetry: () -> Unit,
    onAllowLocation: () -> Unit,
    onChooseCity: () -> Unit
) {
    when (state) {
        is WeatherUiState.Loading -> WeatherLoading()
        is WeatherUiState.Error -> WeatherError(
            message = stringResource(state.kind.messageRes),
            onRetry = onRetry
        )
        is WeatherUiState.Success -> Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
            if (state.isFromCache) {
                OfflineBanner()
            }
            CurrentWeatherCard(
                weather = state.weather,
                cityName = state.cityName,
                updatedAtMillis = state.updatedAtMillis,
                onRefresh = onRetry
            )
            if (state.refreshError != null) {
                Text(
                    text = stringResource(R.string.weather_refresh_failed),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        WeatherUiState.Empty -> if (locationDenied) {
            LocationDenied(onAllowLocation = onAllowLocation, onChooseCity = onChooseCity)
        } else {
            NoCitySelected()
        }
    }
}

private fun CitiesUiState.isBusy(): Boolean = when (this) {
    CitiesUiState.Loading -> true
    is CitiesUiState.Success -> isUpdating
    else -> false
}

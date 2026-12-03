package com.myapp.climatscope.presentation.viewmodels

import app.cash.turbine.test
import com.myapp.climatscope.data.remote.MissingApiKeyException
import com.myapp.climatscope.domain.entities.Forecast
import com.myapp.climatscope.domain.entities.ForecastSlot
import com.myapp.climatscope.domain.repositories.CachedWeather
import com.myapp.climatscope.domain.usecases.GetCachedWeatherUseCase
import com.myapp.climatscope.domain.usecases.GetForecastUseCase
import com.myapp.climatscope.domain.usecases.GetWeatherUseCase
import com.myapp.climatscope.domain.usecases.SaveCachedWeatherUseCase
import com.myapp.climatscope.presentation.UiErrorKind
import com.myapp.climatscope.testing.FakeWeatherCacheRepository
import com.myapp.climatscope.testing.FakeWeatherRepository
import com.myapp.climatscope.testing.MainDispatcherRule
import com.myapp.climatscope.testing.sampleWeather
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class WeatherViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val weatherRepository = FakeWeatherRepository()
    private val cacheRepository = FakeWeatherCacheRepository()

    private fun createViewModel() = WeatherViewModel(
        getWeatherUseCase = GetWeatherUseCase(weatherRepository),
        getForecastUseCase = GetForecastUseCase(weatherRepository),
        saveCachedWeatherUseCase = SaveCachedWeatherUseCase(cacheRepository),
        getCachedWeatherUseCase = GetCachedWeatherUseCase(cacheRepository)
    )

    @Test
    fun `chargement puis succes avec previsions et mise en cache`() = runTest {
        val forecast = Forecast(listOf(ForecastSlot(0L, 12.0, "pluie", "", 0.5)), 0)
        weatherRepository.forecastResult = Result.success(forecast)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(WeatherUiState.Empty, awaitItem())
            viewModel.loadWeatherForCity("Paris")
            assertEquals(WeatherUiState.Loading("Paris"), awaitItem())
            advanceUntilIdle()
            val success = expectMostRecentItem() as WeatherUiState.Success
            assertEquals("Paris", success.cityName)
            assertEquals(sampleWeather(), success.weather)
            assertEquals(forecast, success.forecast)
            assertEquals(false, success.isFromCache)
        }
        assertNotNull(cacheRepository.entries["paris"])
    }

    @Test
    fun `erreur reseau sans cache affiche une erreur reseau`() = runTest {
        weatherRepository.weatherResult = Result.failure(IOException("offline"))
        val viewModel = createViewModel()

        viewModel.loadWeatherForCity("Paris")
        advanceUntilIdle()

        assertEquals(
            WeatherUiState.Error(cityName = "Paris", kind = UiErrorKind.Network),
            viewModel.uiState.value
        )
    }

    @Test
    fun `erreur reseau avec cache affiche le dernier releve hors ligne`() = runTest {
        cacheRepository.entries["paris"] = CachedWeather(
            cityName = "Paris",
            weather = sampleWeather(description = "pluie"),
            forecast = null,
            updatedAtMillis = 1_000L
        )
        weatherRepository.weatherResult = Result.failure(IOException("offline"))
        val viewModel = createViewModel()

        viewModel.loadWeatherForCity("Paris")
        advanceUntilIdle()

        val state = viewModel.uiState.value as WeatherUiState.Success
        assertEquals("pluie", state.weather.description)
        assertEquals(1_000L, state.updatedAtMillis)
        assertTrue(state.isFromCache)
    }

    @Test
    fun `echec d'actualisation garde les donnees affichees et signale l'erreur`() = runTest {
        val viewModel = createViewModel()
        viewModel.loadWeatherForCity("Paris")
        advanceUntilIdle()
        val before = viewModel.uiState.value as WeatherUiState.Success

        weatherRepository.weatherResult = Result.failure(MissingApiKeyException())
        viewModel.refreshWeather()
        advanceUntilIdle()

        val after = viewModel.uiState.value as WeatherUiState.Success
        assertEquals(before.weather, after.weather)
        assertEquals(UiErrorKind.MissingApiKey, after.refreshError)
        assertEquals(false, after.isRefreshing)
    }

    @Test
    fun `une ville vide est ignoree`() = runTest {
        val viewModel = createViewModel()

        viewModel.loadWeatherForCity("   ")
        advanceUntilIdle()

        assertEquals(WeatherUiState.Empty, viewModel.uiState.value)
        assertTrue(weatherRepository.requestedCities.isEmpty())
    }

    @Test
    fun `clearError revient a l'etat vide apres une erreur`() = runTest {
        weatherRepository.weatherResult = Result.failure(IOException("offline"))
        val viewModel = createViewModel()
        viewModel.loadWeatherForCity("Paris")
        advanceUntilIdle()

        viewModel.clearError()

        assertEquals(WeatherUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `refreshWeather sans ville ne fait aucun appel`() = runTest {
        val viewModel = createViewModel()

        viewModel.refreshWeather()
        advanceUntilIdle()

        assertEquals(WeatherUiState.Empty, viewModel.uiState.value)
        assertNull(cacheRepository.entries["paris"])
        assertTrue(weatherRepository.requestedCities.isEmpty())
    }
}

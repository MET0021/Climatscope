package com.myapp.climatscope.presentation.viewmodels

import com.myapp.climatscope.data.remote.GeocodingResponse
import com.myapp.climatscope.domain.usecases.SearchCitiesUseCase
import com.myapp.climatscope.presentation.UiErrorKind
import com.myapp.climatscope.testing.FakeWeatherRepository
import com.myapp.climatscope.testing.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class CitySearchViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val repository = FakeWeatherRepository()
    private val viewModel = CitySearchViewModel(SearchCitiesUseCase(repository))

    private val lyon = GeocodingResponse(name = "Lyon", lat = 45.76, lon = 4.83, country = "FR")

    @Test
    fun `requete trop courte - pas d'appel reseau, etat inactif`() = runTest {
        viewModel.searchCities("L")
        advanceUntilIdle()

        assertEquals(CitySearchUiState.Idle, viewModel.uiState.value)
        assertEquals(0, repository.searchCalls)
    }

    @Test
    fun `resultats trouves`() = runTest {
        repository.searchResult = Result.success(listOf(lyon))
        viewModel.searchCities("Lyon")
        advanceUntilIdle()

        assertEquals(CitySearchUiState.Success(listOf(lyon)), viewModel.uiState.value)
    }

    @Test
    fun `aucun resultat`() = runTest {
        viewModel.searchCities("Xyzzy")
        advanceUntilIdle()

        assertEquals(CitySearchUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `erreur reseau`() = runTest {
        repository.searchResult = Result.failure(IOException("offline"))
        viewModel.searchCities("Lyon")
        advanceUntilIdle()

        assertEquals(CitySearchUiState.Error(UiErrorKind.Network), viewModel.uiState.value)
    }
}

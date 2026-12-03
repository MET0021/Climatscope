package com.myapp.climatscope.presentation.viewmodels

import com.myapp.climatscope.domain.entities.City
import com.myapp.climatscope.domain.usecases.CreateCityUseCase
import com.myapp.climatscope.domain.usecases.DeleteCityUseCase
import com.myapp.climatscope.domain.usecases.GetAllCitiesUseCase
import com.myapp.climatscope.presentation.UiErrorKind
import com.myapp.climatscope.testing.FakeCityRepository
import com.myapp.climatscope.testing.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CityViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private fun createViewModel(repository: FakeCityRepository) = CityViewModel(
        getAllCitiesUseCase = GetAllCitiesUseCase(repository),
        createCityUseCase = CreateCityUseCase(repository),
        deleteCityUseCase = DeleteCityUseCase(repository)
    )

    @Test
    fun `sans ville enregistree, l'etat est vide`() = runTest {
        val viewModel = createViewModel(FakeCityRepository())
        advanceUntilIdle()

        assertEquals(CitiesUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `les villes enregistrees sont chargees a l'initialisation`() = runTest {
        val viewModel = createViewModel(FakeCityRepository(listOf(City(1, "Paris"))))
        advanceUntilIdle()

        val state = viewModel.uiState.value as CitiesUiState.Success
        assertEquals(listOf("Paris"), state.cities.map { it.name })
        assertFalse(state.isUpdating)
    }

    @Test
    fun `ajout - le nom est nettoye puis la liste est rechargee`() = runTest {
        val repository = FakeCityRepository()
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.createCity("  Lyon  ")
        advanceUntilIdle()

        assertEquals(listOf("Lyon"), repository.cities.map { it.name })
        assertEquals(listOf("Lyon"), (viewModel.uiState.value as CitiesUiState.Success).cities.map { it.name })
    }

    @Test
    fun `echec d'ajout passe en erreur de stockage`() = runTest {
        val repository = FakeCityRepository().apply { nextCreateSucceeds = false }
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.createCity("Lyon")
        advanceUntilIdle()

        assertEquals(CitiesUiState.Error(UiErrorKind.Storage), viewModel.uiState.value)
    }

    @Test
    fun `suppression retire la ville de la liste`() = runTest {
        val paris = City(1, "Paris")
        val repository = FakeCityRepository(listOf(paris, City(2, "Lyon")))
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.deleteCity(paris)
        advanceUntilIdle()

        val state = viewModel.uiState.value as CitiesUiState.Success
        assertEquals(listOf("Lyon"), state.cities.map { it.name })
        assertFalse(state.isUpdating)
    }

    @Test
    fun `un nom vide n'appelle pas le depot`() = runTest {
        val repository = FakeCityRepository()
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.createCity("   ")
        advanceUntilIdle()

        assertTrue(repository.cities.isEmpty())
        assertEquals(CitiesUiState.Empty, viewModel.uiState.value)
    }
}

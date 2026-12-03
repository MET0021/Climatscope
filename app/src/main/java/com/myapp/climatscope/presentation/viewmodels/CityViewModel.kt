package com.myapp.climatscope.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.myapp.climatscope.domain.entities.City
import com.myapp.climatscope.domain.usecases.CreateCityUseCase
import com.myapp.climatscope.domain.usecases.DeleteCityUseCase
import com.myapp.climatscope.domain.usecases.GetAllCitiesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** État immuable de la liste des villes favorites. */
sealed interface CitiesUiState {
    data object Loading : CitiesUiState

    /** Au moins une ville. [isUpdating] est vrai pendant un ajout ou une suppression. */
    data class Success(val cities: List<City>, val isUpdating: Boolean = false) : CitiesUiState

    data object Empty : CitiesUiState

    data class Error(val message: String) : CitiesUiState
}

class CityViewModel(
    private val getAllCitiesUseCase: GetAllCitiesUseCase,
    private val createCityUseCase: CreateCityUseCase,
    private val deleteCityUseCase: DeleteCityUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<CitiesUiState>(CitiesUiState.Loading)
    val uiState: StateFlow<CitiesUiState> = _uiState.asStateFlow()

    init {
        loadCities()
    }

    fun loadCities() {
        viewModelScope.launch {
            _uiState.value = CitiesUiState.Loading
            _uiState.value = runCatching { getAllCitiesUseCase() }.fold(
                onSuccess = { cities -> if (cities.isEmpty()) CitiesUiState.Empty else CitiesUiState.Success(cities) },
                onFailure = { CitiesUiState.Error(it.message ?: LOAD_ERROR) }
            )
        }
    }

    fun createCity(cityName: String) {
        if (cityName.isBlank()) return
        mutate(
            errorMessage = CREATE_ERROR,
            action = { createCityUseCase(cityName.trim()) }
        )
    }

    fun deleteCity(city: City) {
        mutate(
            errorMessage = DELETE_ERROR,
            action = { deleteCityUseCase(city) }
        )
    }

    /** Exécute une modification puis recharge la liste ; en cas d'échec, passe en erreur. */
    private fun mutate(errorMessage: String, action: suspend () -> Boolean) {
        viewModelScope.launch {
            _uiState.value = CitiesUiState.Success(currentCities(), isUpdating = true)
            val success = runCatching { action() }.getOrDefault(false)
            if (success) {
                loadCities()
            } else {
                _uiState.value = CitiesUiState.Error(errorMessage)
            }
        }
    }

    private fun currentCities(): List<City> = when (val state = _uiState.value) {
        is CitiesUiState.Success -> state.cities
        else -> emptyList()
    }

    private companion object {
        const val LOAD_ERROR = "Erreur lors du chargement des villes"
        const val CREATE_ERROR = "Erreur lors de la création de la ville"
        const val DELETE_ERROR = "Erreur lors de la suppression de la ville"
    }
}

class CityViewModelFactory(
    private val getAllCitiesUseCase: GetAllCitiesUseCase,
    private val createCityUseCase: CreateCityUseCase,
    private val deleteCityUseCase: DeleteCityUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CityViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CityViewModel(getAllCitiesUseCase, createCityUseCase, deleteCityUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

package com.myapp.climatscope.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.myapp.climatscope.data.remote.GeocodingResponse
import com.myapp.climatscope.domain.usecases.SearchCitiesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** État immuable de la recherche de villes. */
sealed interface CitySearchUiState {
    /** Requête trop courte ou effacée. */
    data object Idle : CitySearchUiState

    data object Loading : CitySearchUiState

    data class Success(val cities: List<GeocodingResponse>) : CitySearchUiState

    data object Empty : CitySearchUiState

    data class Error(val message: String) : CitySearchUiState
}

class CitySearchViewModel(
    private val searchCitiesUseCase: SearchCitiesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<CitySearchUiState>(CitySearchUiState.Idle)
    val uiState: StateFlow<CitySearchUiState> = _uiState.asStateFlow()

    fun searchCities(query: String) {
        if (query.length < MIN_QUERY_LENGTH) {
            clearResults()
            return
        }

        viewModelScope.launch {
            _uiState.value = CitySearchUiState.Loading
            val result = runCatching { searchCitiesUseCase(query) }
                .getOrElse { Result.failure(it) }
            _uiState.value = result.fold(
                onSuccess = { cities ->
                    if (cities.isEmpty()) CitySearchUiState.Empty else CitySearchUiState.Success(cities)
                },
                onFailure = { CitySearchUiState.Error(it.message ?: SEARCH_ERROR) }
            )
        }
    }

    fun clearResults() {
        _uiState.value = CitySearchUiState.Idle
    }

    private companion object {
        const val MIN_QUERY_LENGTH = 2
        const val SEARCH_ERROR = "Erreur de recherche"
    }
}

class CitySearchViewModelFactory(
    private val searchCitiesUseCase: SearchCitiesUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CitySearchViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CitySearchViewModel(searchCitiesUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

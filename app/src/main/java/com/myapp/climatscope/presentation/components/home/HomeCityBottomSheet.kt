package com.myapp.climatscope.presentation.components.home

import androidx.compose.runtime.Composable
import com.myapp.climatscope.domain.entities.City
import com.myapp.climatscope.presentation.components.EnhancedCityBottomSheet

/** Feuille de gestion des villes, ouverte depuis l'accueil. */
@Composable
fun HomeCityBottomSheet(
    cities: List<City>,
    isLoading: Boolean,
    onCitySelected: (City) -> Unit,
    onAddCity: (String) -> Unit,
    onDeleteCity: (City) -> Unit,
    onDismiss: () -> Unit
) {
    EnhancedCityBottomSheet(
        cities = cities,
        isLoading = isLoading,
        onCitySelected = onCitySelected,
        onAddCity = onAddCity,
        onDeleteCity = onDeleteCity,
        onDismiss = onDismiss
    )
}

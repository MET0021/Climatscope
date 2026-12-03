package com.myapp.climatscope.presentation.components.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.myapp.climatscope.R
import com.myapp.climatscope.domain.entities.City
import com.myapp.climatscope.presentation.theme.ClimatScopeTheme
import com.myapp.climatscope.presentation.theme.DarkPreview
import com.myapp.climatscope.presentation.theme.LargeFontPreview
import com.myapp.climatscope.presentation.theme.LightPreview
import com.myapp.climatscope.presentation.theme.Corners
import com.myapp.climatscope.presentation.theme.Spacing
import androidx.compose.material3.Icon
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment

@Composable
fun FavoriteCitiesSection(
    cities: List<City>,
    onCityClick: (City) -> Unit,
    onAddCityClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.cities_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() }
            )
            TextButton(onClick = onAddCityClick) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(Spacing.xxs))
                Text(stringResource(R.string.action_add))
            }
        }

        Spacer(modifier = Modifier.height(Spacing.s))

        if (cities.isEmpty()) {
            Text(
                text = stringResource(R.string.home_cities_empty_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                items(cities, key = { it.id }) { city ->
                    CityChip(city = city, onClick = { onCityClick(city) })
                }
            }
        }
    }
}

@Composable
private fun CityChip(city: City, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.width(120.dp),
        shape = RoundedCornerShape(Corners.medium),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(Spacing.m),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.LocationCity,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(Spacing.xs))
            Text(
                text = city.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@LightPreview
@DarkPreview
@Composable
private fun FavoriteCitiesSectionPreview() {
    ClimatScopeTheme {
        FavoriteCitiesSection(
            cities = listOf(City(1, "Paris"), City(2, "Londres"), City(3, "Tokyo")),
            onCityClick = {},
            onAddCityClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

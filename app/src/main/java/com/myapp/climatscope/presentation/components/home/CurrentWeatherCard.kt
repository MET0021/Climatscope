package com.myapp.climatscope.presentation.components.home

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.myapp.climatscope.R
import com.myapp.climatscope.domain.entities.Weather
import com.myapp.climatscope.presentation.theme.ClimatScopeTheme
import com.myapp.climatscope.presentation.theme.DarkPreview
import com.myapp.climatscope.presentation.theme.LargeFontPreview
import com.myapp.climatscope.presentation.theme.LightPreview
import com.myapp.climatscope.presentation.theme.Corners
import com.myapp.climatscope.presentation.theme.Spacing
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.remember
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun CurrentWeatherCard(
    weather: Weather,
    cityName: String,
    updatedAtMillis: Long,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val updatedAt = remember(updatedAtMillis) {
        Instant.ofEpochMilli(updatedAtMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalTime()
            .format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
    }
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Corners.large),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(Spacing.l),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = cityName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = weather.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.action_refresh)
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.l))

            Text(
                text = "${weather.temperature.toInt()}°",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Light,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = stringResource(R.string.weather_feels_like, weather.feelsLike.toInt()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = stringResource(R.string.weather_updated_at, updatedAt),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = stringResource(
                    R.string.weather_min_max,
                    weather.tempMin.toInt(),
                    weather.tempMax.toInt()
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@LightPreview
@DarkPreview
@LargeFontPreview
@Composable
private fun CurrentWeatherCardPreview() {
    ClimatScopeTheme {
        CurrentWeatherCard(
            weather = Weather(
                description = "ciel dégagé",
                temperature = 18.4,
                humidity = 60,
                pressure = 1015,
                iconUrl = "",
                windSpeed = 3.0,
                feelsLike = 17.0
            ),
            cityName = "Paris",
            updatedAtMillis = System.currentTimeMillis(),
            onRefresh = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

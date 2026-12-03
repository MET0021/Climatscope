package com.myapp.climatscope.presentation.components.home

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Icon
import com.myapp.climatscope.R
import com.myapp.climatscope.domain.entities.Weather
import com.myapp.climatscope.presentation.theme.ClimatScopeTheme
import com.myapp.climatscope.presentation.theme.DarkPreview
import com.myapp.climatscope.presentation.theme.LargeFontPreview
import com.myapp.climatscope.presentation.theme.LightPreview
import com.myapp.climatscope.presentation.theme.Corners
import com.myapp.climatscope.presentation.theme.Spacing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.myapp.climatscope.presentation.theme.metersPerSecondToKmh

@Composable
fun WeatherMetricsRow(weather: Weather, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        MetricCard(
            title = stringResource(R.string.weather_humidity),
            value = stringResource(R.string.weather_humidity_value, weather.humidity),
            icon = Icons.Default.Opacity,
            modifier = Modifier.weight(1f)
        )
        MetricCard(
            title = stringResource(R.string.weather_pressure),
            value = stringResource(R.string.weather_pressure_value, weather.pressure),
            icon = Icons.Default.BarChart,
            modifier = Modifier.weight(1f)
        )
        MetricCard(
            title = stringResource(R.string.weather_wind),
            value = stringResource(R.string.weather_wind_value, metersPerSecondToKmh(weather.windSpeed)),
            icon = Icons.Default.Air,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val label = stringResource(R.string.a11y_metric, title, value)
    Card(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = label },
        shape = RoundedCornerShape(Corners.medium),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(Spacing.m),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(Spacing.xs))
            Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@LightPreview
@DarkPreview
@Composable
private fun WeatherMetricsRowPreview() {
    ClimatScopeTheme {
        WeatherMetricsRow(
            weather = Weather(
                description = "pluie légère",
                temperature = 12.0,
                humidity = 80,
                pressure = 1008,
                iconUrl = "",
                windSpeed = 6.0
            ),
            modifier = Modifier.padding(16.dp)
        )
    }
}

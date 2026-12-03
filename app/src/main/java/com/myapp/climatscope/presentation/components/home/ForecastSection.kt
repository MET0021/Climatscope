package com.myapp.climatscope.presentation.components.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.myapp.climatscope.R
import com.myapp.climatscope.domain.entities.DailyForecast
import com.myapp.climatscope.domain.entities.Forecast
import com.myapp.climatscope.domain.entities.ForecastSlot
import com.myapp.climatscope.domain.entities.nextHours
import com.myapp.climatscope.domain.entities.toDailyForecasts
import com.myapp.climatscope.presentation.theme.ClimatScopeTheme
import com.myapp.climatscope.presentation.theme.Corners
import com.myapp.climatscope.presentation.theme.DarkPreview
import com.myapp.climatscope.presentation.theme.LightPreview
import com.myapp.climatscope.presentation.theme.Spacing
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

/** Prévisions de l'accueil : les prochaines heures, puis les prochains jours. */
@Composable
fun ForecastSection(forecast: Forecast, modifier: Modifier = Modifier) {
    val zone = remember(forecast.timezoneOffsetSeconds) {
        ZoneOffset.ofTotalSeconds(forecast.timezoneOffsetSeconds)
    }
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.forecast_hourly_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(modifier = Modifier.height(Spacing.s))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            items(forecast.nextHours(count = 8)) { slot ->
                HourlyItem(slot = slot, zone = zone)
            }
        }

        Spacer(modifier = Modifier.height(Spacing.l))

        Text(
            text = stringResource(R.string.forecast_daily_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(modifier = Modifier.height(Spacing.s))
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            forecast.toDailyForecasts().take(5).forEach { day ->
                DailyRow(day = day, today = LocalDate.now(zone))
            }
        }
    }
}

@Composable
private fun HourlyItem(slot: ForecastSlot, zone: ZoneId) {
    val time = Instant.ofEpochMilli(slot.timestampMillis).atZone(zone).toLocalTime()
        .format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
    val temperature = slot.temperature.toInt()
    val label = stringResource(R.string.forecast_hour_description, time, temperature, slot.description)
    Column(
        modifier = Modifier
            .width(64.dp)
            .semantics(mergeDescendants = true) { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = time, style = MaterialTheme.typography.labelMedium)
        AsyncImage(
            model = slot.iconUrl,
            contentDescription = null,
            modifier = Modifier.size(40.dp)
        )
        Text(text = "$temperature°", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DailyRow(day: DailyForecast, today: LocalDate) {
    val dayName = when (day.date) {
        today -> stringResource(R.string.forecast_today)
        else -> day.date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
            .replaceFirstChar { it.titlecase(Locale.getDefault()) }
    }
    val label = stringResource(
        R.string.forecast_day_description,
        dayName,
        day.min.toInt(),
        day.max.toInt(),
        day.description
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = label },
        shape = RoundedCornerShape(Corners.medium),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.m, vertical = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dayName,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            AsyncImage(
                model = day.iconUrl,
                contentDescription = null,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = "${day.min.toInt()}° / ${day.max.toInt()}°",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.End,
                modifier = Modifier.width(96.dp)
            )
        }
    }
}

@LightPreview
@DarkPreview
@Composable
private fun ForecastSectionPreview() {
    ClimatScopeTheme {
        val start = Instant.parse("2026-06-01T06:00:00Z").toEpochMilli()
        val slots = (0 until 40).map { i ->
            ForecastSlot(
                timestampMillis = start + i * 3 * 3_600_000L,
                temperature = 14.0 + (i % 8),
                description = "ciel dégagé",
                iconUrl = "",
                precipitationProbability = 0.0
            )
        }
        ForecastSection(
            forecast = Forecast(slots = slots, timezoneOffsetSeconds = 0),
            modifier = Modifier.padding(16.dp)
        )
    }
}

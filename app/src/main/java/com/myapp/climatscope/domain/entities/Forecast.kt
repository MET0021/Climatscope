package com.myapp.climatscope.domain.entities

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

/** Prévision pour un créneau de 3 heures. */
data class ForecastSlot(
    val timestampMillis: Long,
    val temperature: Double,
    val description: String,
    val iconUrl: String,
    val precipitationProbability: Double
)

/** Prévisions sur 5 jours, par créneaux de 3 heures, dans le fuseau horaire de la ville. */
data class Forecast(
    val slots: List<ForecastSlot>,
    val timezoneOffsetSeconds: Int
)

data class DailyForecast(
    val date: LocalDate,
    val min: Double,
    val max: Double,
    val description: String,
    val iconUrl: String
)

/** Les créneaux des prochaines heures, pour l'affichage heure par heure. */
fun Forecast.nextHours(count: Int): List<ForecastSlot> = slots.take(count)

/**
 * Regroupe les créneaux par jour local. L'icône et la description retenues
 * sont celles du créneau le plus proche de midi.
 */
fun Forecast.toDailyForecasts(): List<DailyForecast> {
    val zone = ZoneOffset.ofTotalSeconds(timezoneOffsetSeconds)
    val noon = LocalTime.NOON
    return slots
        .groupBy { Instant.ofEpochMilli(it.timestampMillis).atZone(zone).toLocalDate() }
        .map { (date, daySlots) ->
            val representative = daySlots.minBy { slot ->
                val time = Instant.ofEpochMilli(slot.timestampMillis).atZone(zone).toLocalTime()
                kotlin.math.abs(java.time.Duration.between(noon, time).toMinutes())
            }
            DailyForecast(
                date = date,
                min = daySlots.minOf { it.temperature },
                max = daySlots.maxOf { it.temperature },
                description = representative.description,
                iconUrl = representative.iconUrl
            )
        }
        .sortedBy { it.date }
}

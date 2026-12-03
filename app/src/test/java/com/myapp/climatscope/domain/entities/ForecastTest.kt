package com.myapp.climatscope.domain.entities

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class ForecastTest {

    private fun slot(iso: String, temperature: Double, description: String) = ForecastSlot(
        timestampMillis = Instant.parse(iso).toEpochMilli(),
        temperature = temperature,
        description = description,
        iconUrl = "https://example.test/$description.png",
        precipitationProbability = 0.0
    )

    @Test
    fun `regroupe par jour, min et max, icone du creneau proche de midi`() {
        val forecast = Forecast(
            slots = listOf(
                slot("2026-12-03T06:00:00Z", 2.0, "brume"),     // 07:00 local
                slot("2026-12-03T11:00:00Z", 8.0, "soleil"),    // 12:00 local : le plus proche de midi
                slot("2026-12-03T17:00:00Z", 5.0, "nuageux")    // 18:00 local
            ),
            timezoneOffsetSeconds = 3600
        )

        val daily = forecast.toDailyForecasts()

        assertEquals(1, daily.size)
        assertEquals(LocalDate.of(2026, 12, 3), daily[0].date)
        assertEquals(2.0, daily[0].min, 0.0)
        assertEquals(8.0, daily[0].max, 0.0)
        assertEquals("soleil", daily[0].description)
    }

    @Test
    fun `le jour est calcule dans le fuseau de la ville`() {
        // 23:30 UTC = 00:30 le lendemain à Paris (UTC+1)
        val forecast = Forecast(
            slots = listOf(slot("2026-12-03T23:30:00Z", 4.0, "pluie")),
            timezoneOffsetSeconds = 3600
        )

        assertEquals(LocalDate.of(2026, 12, 4), forecast.toDailyForecasts().single().date)
    }

    @Test
    fun `les jours sont tries chronologiquement`() {
        val forecast = Forecast(
            slots = listOf(
                slot("2026-12-05T12:00:00Z", 1.0, "neige"),
                slot("2026-12-03T12:00:00Z", 2.0, "soleil")
            ),
            timezoneOffsetSeconds = 0
        )

        val dates = forecast.toDailyForecasts().map { it.date }

        assertEquals(listOf(LocalDate.of(2026, 12, 3), LocalDate.of(2026, 12, 5)), dates)
    }

    @Test
    fun `nextHours garde les premiers creneaux`() {
        val forecast = Forecast(
            slots = (0..4).map { slot("2026-12-03T0$it:00:00Z", it.toDouble(), "ciel") },
            timezoneOffsetSeconds = 0
        )

        assertEquals(3, forecast.nextHours(3).size)
    }
}

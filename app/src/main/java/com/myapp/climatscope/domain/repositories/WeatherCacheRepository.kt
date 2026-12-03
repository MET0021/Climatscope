package com.myapp.climatscope.domain.repositories

import com.myapp.climatscope.domain.entities.Forecast
import com.myapp.climatscope.domain.entities.Weather

/** Dernier relevé connu d'une ville, conservé pour un affichage hors ligne. */
data class CachedWeather(
    val cityName: String,
    val weather: Weather,
    val forecast: Forecast?,
    val updatedAtMillis: Long
)

interface WeatherCacheRepository {
    suspend fun save(cachedWeather: CachedWeather)
    suspend fun load(cityName: String): CachedWeather?
}

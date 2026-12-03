package com.myapp.climatscope.data.local.cache

import com.google.gson.Gson
import com.myapp.climatscope.domain.entities.Forecast
import com.myapp.climatscope.domain.entities.ForecastSlot
import com.myapp.climatscope.domain.entities.Weather
import com.myapp.climatscope.domain.repositories.CachedWeather
import com.myapp.climatscope.domain.repositories.WeatherCacheRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WeatherCacheRepositoryImpl(
    private val dao: WeatherCacheDao,
    private val gson: Gson = Gson()
) : WeatherCacheRepository {

    override suspend fun save(cachedWeather: CachedWeather) = withContext(Dispatchers.IO) {
        val dto = cachedWeather.toDto()
        dao.upsert(
            WeatherCacheEntity(
                cityKey = cacheKey(cachedWeather.cityName),
                payload = gson.toJson(dto)
            )
        )
    }

    override suspend fun load(cityName: String): CachedWeather? = withContext(Dispatchers.IO) {
        val entity = dao.find(cacheKey(cityName)) ?: return@withContext null
        runCatching { gson.fromJson(entity.payload, WeatherCacheDto::class.java)?.toDomain() }
            .getOrNull() // Un enregistrement illisible est ignoré plutôt que de faire planter l'app.
    }

    private fun cacheKey(cityName: String): String = cityName.trim().lowercase()
}

private fun CachedWeather.toDto() = WeatherCacheDto(
    cityName = cityName,
    updatedAtMillis = updatedAtMillis,
    weather = WeatherDto(
        description = weather.description,
        temperature = weather.temperature,
        feelsLike = weather.feelsLike,
        tempMin = weather.tempMin,
        tempMax = weather.tempMax,
        humidity = weather.humidity,
        pressure = weather.pressure,
        windSpeed = weather.windSpeed,
        iconUrl = weather.iconUrl,
        latitude = weather.latitude,
        longitude = weather.longitude
    ),
    forecast = forecast?.let { f ->
        ForecastDto(
            timezoneOffsetSeconds = f.timezoneOffsetSeconds,
            slots = f.slots.map { s ->
                ForecastSlotDto(s.timestampMillis, s.temperature, s.description, s.iconUrl, s.precipitationProbability)
            }
        )
    }
)

private fun WeatherCacheDto.toDomain() = CachedWeather(
    cityName = cityName,
    updatedAtMillis = updatedAtMillis,
    weather = Weather(
        description = weather.description,
        temperature = weather.temperature,
        humidity = weather.humidity,
        pressure = weather.pressure,
        iconUrl = weather.iconUrl,
        windSpeed = weather.windSpeed,
        feelsLike = weather.feelsLike,
        tempMin = weather.tempMin,
        tempMax = weather.tempMax,
        latitude = weather.latitude,
        longitude = weather.longitude
    ),
    forecast = forecast?.let { f ->
        Forecast(
            slots = f.slots.map { s ->
                ForecastSlot(s.timestampMillis, s.temperature, s.description, s.iconUrl, s.precipitationProbability)
            },
            timezoneOffsetSeconds = f.timezoneOffsetSeconds
        )
    }
)

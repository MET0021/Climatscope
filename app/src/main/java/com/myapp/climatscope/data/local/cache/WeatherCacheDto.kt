package com.myapp.climatscope.data.local.cache

import com.google.gson.annotations.SerializedName

/**
 * Format persistant du cache. Les noms JSON sont explicites pour rester lisibles
 * après obfuscation R8 (les règles ProGuard conservent ce package).
 */
data class WeatherCacheDto(
    @SerializedName("cityName") val cityName: String,
    @SerializedName("updatedAtMillis") val updatedAtMillis: Long,
    @SerializedName("weather") val weather: WeatherDto,
    @SerializedName("forecast") val forecast: ForecastDto?
)

data class WeatherDto(
    @SerializedName("description") val description: String,
    @SerializedName("temperature") val temperature: Double,
    @SerializedName("feelsLike") val feelsLike: Double,
    @SerializedName("tempMin") val tempMin: Double,
    @SerializedName("tempMax") val tempMax: Double,
    @SerializedName("humidity") val humidity: Int,
    @SerializedName("pressure") val pressure: Int,
    @SerializedName("windSpeed") val windSpeed: Double,
    @SerializedName("iconUrl") val iconUrl: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double
)

data class ForecastDto(
    @SerializedName("timezoneOffsetSeconds") val timezoneOffsetSeconds: Int,
    @SerializedName("slots") val slots: List<ForecastSlotDto>
)

data class ForecastSlotDto(
    @SerializedName("timestampMillis") val timestampMillis: Long,
    @SerializedName("temperature") val temperature: Double,
    @SerializedName("description") val description: String,
    @SerializedName("iconUrl") val iconUrl: String,
    @SerializedName("precipitationProbability") val precipitationProbability: Double
)

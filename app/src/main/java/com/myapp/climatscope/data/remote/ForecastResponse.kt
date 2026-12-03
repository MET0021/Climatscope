package com.myapp.climatscope.data.remote

import com.google.gson.annotations.SerializedName

/** Réponse de l'endpoint /data/2.5/forecast (créneaux de 3 heures sur 5 jours). */
data class ForecastResponse(
    @SerializedName("list") val list: List<ForecastItem>,
    @SerializedName("city") val city: ForecastCity? = null
)

data class ForecastItem(
    @SerializedName("dt") val timestampSeconds: Long,
    @SerializedName("main") val main: ForecastMain,
    @SerializedName("weather") val weather: List<WeatherInfo>,
    @SerializedName("pop") val precipitationProbability: Double = 0.0
)

data class ForecastMain(
    @SerializedName("temp") val temperature: Double
)

data class ForecastCity(
    @SerializedName("timezone") val timezoneOffsetSeconds: Int
)

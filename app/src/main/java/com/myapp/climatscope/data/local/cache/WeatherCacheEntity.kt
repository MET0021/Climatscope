package com.myapp.climatscope.data.local.cache

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    /** Nom de ville normalisé (minuscules, sans espaces superflus). */
    @PrimaryKey val cityKey: String,
    /** Charge utile JSON de [WeatherCacheDto]. */
    val payload: String
)

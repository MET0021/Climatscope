package com.myapp.climatscope.data.local.cache

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [WeatherCacheEntity::class], version = 1, exportSchema = false)
abstract class WeatherCacheDatabase : RoomDatabase() {
    abstract fun weatherCacheDao(): WeatherCacheDao

    companion object {
        fun create(context: Context): WeatherCacheDatabase =
            Room.databaseBuilder(context, WeatherCacheDatabase::class.java, "weather_cache.db").build()
    }
}

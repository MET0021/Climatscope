package com.myapp.climatscope.domain.usecases

import com.myapp.climatscope.domain.repositories.CachedWeather
import com.myapp.climatscope.domain.repositories.WeatherCacheRepository

class SaveCachedWeatherUseCase(
    private val cacheRepository: WeatherCacheRepository
) {
    suspend operator fun invoke(cachedWeather: CachedWeather) = cacheRepository.save(cachedWeather)
}

class GetCachedWeatherUseCase(
    private val cacheRepository: WeatherCacheRepository
) {
    suspend operator fun invoke(cityName: String): CachedWeather? = cacheRepository.load(cityName)
}

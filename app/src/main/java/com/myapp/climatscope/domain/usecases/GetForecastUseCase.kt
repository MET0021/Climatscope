package com.myapp.climatscope.domain.usecases

import com.myapp.climatscope.domain.entities.Forecast
import com.myapp.climatscope.domain.repositories.WeatherRepository

class GetForecastUseCase(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(latitude: Double, longitude: Double): Result<Forecast> =
        weatherRepository.getForecast(latitude, longitude)
}

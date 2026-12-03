package com.myapp.climatscope.testing

import com.myapp.climatscope.data.remote.GeocodingResponse
import com.myapp.climatscope.domain.entities.City
import com.myapp.climatscope.domain.entities.Forecast
import com.myapp.climatscope.domain.entities.Weather
import com.myapp.climatscope.domain.repositories.CachedWeather
import com.myapp.climatscope.domain.repositories.CityRepository
import com.myapp.climatscope.domain.repositories.WeatherCacheRepository
import com.myapp.climatscope.domain.repositories.WeatherRepository

/** Données de test : aucun appel réseau, ni base de données réelle. */

fun sampleWeather(
    description: String = "ciel dégagé",
    temperature: Double = 18.0,
    iconUrl: String = "https://openweathermap.org/img/wn/01d.png",
    latitude: Double = 48.85,
    longitude: Double = 2.35
) = Weather(
    description = description,
    temperature = temperature,
    humidity = 60,
    pressure = 1015,
    iconUrl = iconUrl,
    windSpeed = 3.0,
    feelsLike = temperature - 1,
    tempMin = temperature - 3,
    tempMax = temperature + 2,
    latitude = latitude,
    longitude = longitude
)

class FakeWeatherRepository : WeatherRepository {
    var weatherResult: Result<Weather> = Result.success(sampleWeather())
    var forecastResult: Result<Forecast> = Result.success(Forecast(emptyList(), 0))
    var searchResult: Result<List<GeocodingResponse>> = Result.success(emptyList())
    val requestedCities = mutableListOf<String>()
    var searchCalls = 0

    override suspend fun getWeatherForCity(cityName: String): Result<Weather> {
        requestedCities += cityName
        return weatherResult
    }

    override suspend fun getWeatherByCoordinates(latitude: Double, longitude: Double): Result<Weather> =
        weatherResult

    override suspend fun getForecast(latitude: Double, longitude: Double): Result<Forecast> = forecastResult

    override suspend fun searchCities(query: String): Result<List<GeocodingResponse>> {
        searchCalls++
        return searchResult
    }

    override suspend fun getCityNameByCoordinates(latitude: Double, longitude: Double): Result<String> =
        Result.success("Paris")
}

class FakeWeatherCacheRepository : WeatherCacheRepository {
    val entries = mutableMapOf<String, CachedWeather>()

    override suspend fun save(cachedWeather: CachedWeather) {
        entries[cachedWeather.cityName.lowercase()] = cachedWeather
    }

    override suspend fun load(cityName: String): CachedWeather? = entries[cityName.lowercase()]
}

class FakeCityRepository(initial: List<City> = emptyList()) : CityRepository {
    val cities = initial.toMutableList()
    var nextCreateSucceeds = true
    var nextDeleteSucceeds = true

    override suspend fun getAllCities(): List<City> = cities.toList()

    override suspend fun createCity(city: City): Boolean {
        if (!nextCreateSucceeds) return false
        cities += city.copy(id = (cities.size + 1).toLong())
        return true
    }

    override suspend fun deleteCity(city: City): Boolean {
        if (!nextDeleteSucceeds) return false
        return cities.removeAll { it.id == city.id }
    }
}

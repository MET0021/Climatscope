package com.myapp.climatscope.presentation.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherVisualsTest {

    @Test
    fun `le code d'icone donne l'ambiance, jour comme nuit`() {
        assertEquals(WeatherMood.Clear, moodFromIconUrl("https://openweathermap.org/img/wn/01d.png"))
        assertEquals(WeatherMood.ClearNight, moodFromIconUrl("https://openweathermap.org/img/wn/01n.png"))
        assertEquals(WeatherMood.Rain, moodFromIconUrl("https://openweathermap.org/img/wn/10d@2x.png"))
        assertEquals(WeatherMood.Storm, moodFromIconUrl("https://openweathermap.org/img/wn/11d.png"))
        assertEquals(WeatherMood.Snow, moodFromIconUrl("https://openweathermap.org/img/wn/13d.png"))
        assertEquals(WeatherMood.Mist, moodFromIconUrl("https://openweathermap.org/img/wn/50d.png"))
    }

    @Test
    fun `code inconnu ou absent - ambiance nuageuse par defaut`() {
        assertEquals(WeatherMood.Cloudy, moodFromIconUrl(""))
        assertEquals(WeatherMood.Cloudy, moodFromIconUrl("https://example.test/unknown.png"))
    }

    @Test
    fun `vent converti de m-s en km-h`() {
        assertEquals(36, metersPerSecondToKmh(10.0))
        assertEquals(4, metersPerSecondToKmh(1.0))
        assertEquals(0, metersPerSecondToKmh(0.0))
    }
}

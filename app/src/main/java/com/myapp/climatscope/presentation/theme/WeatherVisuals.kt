package com.myapp.climatscope.presentation.theme

import androidx.compose.ui.graphics.Color

/** Ambiance visuelle dérivée de la météo : sert à teinter le fond de l'accueil. */
enum class WeatherMood(val accent: Color) {
    Clear(Color(0xFFF59E0B)),
    ClearNight(Color(0xFF6366F1)),
    Cloudy(Color(0xFF64748B)),
    Rain(Color(0xFF0EA5E9)),
    Storm(Color(0xFF7C3AED)),
    Snow(Color(0xFF38BDF8)),
    Mist(Color(0xFF94A3B8))
}

/**
 * Déduit l'ambiance à partir du code d'icône OpenWeather (ex. « 10d » = pluie, jour).
 * Le suffixe « d » ou « n » donne le moment de la journée, fourni par l'API.
 */
fun moodFromIconUrl(iconUrl: String): WeatherMood {
    val code = iconUrl.substringAfterLast('/').substringBefore('.')
    val isNight = code.endsWith('n')
    val group = code.takeWhile { it.isDigit() }.toIntOrNull() ?: return WeatherMood.Cloudy
    return when (group) {
        1 -> if (isNight) WeatherMood.ClearNight else WeatherMood.Clear
        2, 3, 4 -> WeatherMood.Cloudy
        9, 10 -> WeatherMood.Rain
        11 -> WeatherMood.Storm
        13 -> WeatherMood.Snow
        50 -> WeatherMood.Mist
        else -> WeatherMood.Cloudy
    }
}

/** L'API renvoie le vent en m/s (unités métriques) ; l'affichage se fait en km/h. */
fun metersPerSecondToKmh(metersPerSecond: Double): Int = Math.round(metersPerSecond * 3.6).toInt()

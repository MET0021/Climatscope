package com.myapp.climatscope.presentation.components.home

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.myapp.climatscope.R
import com.myapp.climatscope.presentation.theme.ClimatScopeTheme
import com.myapp.climatscope.testing.sampleWeather
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Tests Compose sur JVM (Robolectric) des composants de l'écran d'accueil. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class HomeComponentsTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `le bouton reessayer de l'erreur declenche onRetry`() {
        var retries = 0
        composeRule.setContent {
            ClimatScopeTheme {
                WeatherError(message = "Hors ligne", onRetry = { retries++ })
            }
        }

        composeRule.onNodeWithText(composeRule.activity.getString(R.string.action_retry)).performClick()

        assertEquals(1, retries)
    }

    @Test
    fun `la carte meteo affiche le nom de la ville`() {
        composeRule.setContent {
            ClimatScopeTheme {
                CurrentWeatherCard(
                    weather = sampleWeather(),
                    cityName = "Paris",
                    updatedAtMillis = 0L,
                    onRefresh = {}
                )
            }
        }

        composeRule.onNodeWithText("Paris", useUnmergedTree = true).assertIsDisplayed()
    }
}

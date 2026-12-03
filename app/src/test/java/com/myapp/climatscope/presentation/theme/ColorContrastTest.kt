package com.myapp.climatscope.presentation.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

/** Vérifie que les couples texte / fond atteignent le ratio WCAG AA (4.5:1) pour le texte normal. */
class ColorContrastTest {

    private fun contrast(a: Color, b: Color): Double {
        val l1 = a.luminance().toDouble()
        val l2 = b.luminance().toDouble()
        val (light, dark) = if (l1 > l2) l1 to l2 else l2 to l1
        return (light + 0.05) / (dark + 0.05)
    }

    private fun assertAa(scheme: ColorScheme, name: String) {
        val pairs = listOf(
            "onPrimary/primary" to (scheme.onPrimary to scheme.primary),
            "onPrimaryContainer/primaryContainer" to (scheme.onPrimaryContainer to scheme.primaryContainer),
            "onSecondary/secondary" to (scheme.onSecondary to scheme.secondary),
            "onSecondaryContainer/secondaryContainer" to (scheme.onSecondaryContainer to scheme.secondaryContainer),
            "onTertiary/tertiary" to (scheme.onTertiary to scheme.tertiary),
            "onBackground/background" to (scheme.onBackground to scheme.background),
            "onSurface/surface" to (scheme.onSurface to scheme.surface),
            "onSurfaceVariant/surfaceVariant" to (scheme.onSurfaceVariant to scheme.surfaceVariant),
            "onError/error" to (scheme.onError to scheme.error)
        )
        pairs.forEach { (label, colors) ->
            val ratio = contrast(colors.first, colors.second)
            assertTrue("$name $label : contraste $ratio < 4.5", ratio >= 4.5)
        }
    }

    @Test
    fun `theme clair conforme WCAG AA`() = assertAa(LightColorScheme, "clair")

    @Test
    fun `theme sombre conforme WCAG AA`() = assertAa(DarkColorScheme, "sombre")
}

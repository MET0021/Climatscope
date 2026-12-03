package com.myapp.climatscope.presentation.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ClimatScopeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// ========== THEME PREVIEWS ==========

@Preview(
    name = "Colors - Light Theme",
    showBackground = true,
    widthDp = 360,
    heightDp = 400
)
@Composable
private fun LightThemeColorsPreview() {
    ClimatScopeTheme(darkTheme = false) {
        ThemeColorsPalette()
    }
}

@Preview(
    name = "Colors - Dark Theme",
    showBackground = true,
    widthDp = 360,
    heightDp = 400,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun DarkThemeColorsPreview() {
    ClimatScopeTheme(darkTheme = true) {
        ThemeColorsPalette()
    }
}

@Preview(
    name = "Typography",
    showBackground = true
)
@Composable
private fun TypographyPreview() {
    ClimatScopeTheme {
        TypographyShowcase()
    }
}

@Preview(
    name = "Material Components",
    showBackground = true
)
@Composable
private fun MaterialComponentsPreview() {
    ClimatScopeTheme {
        MaterialComponentsShowcase()
    }
}

@Composable
private fun ThemeColorsPalette() {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Palette de Couleurs",
            style = MaterialTheme.typography.headlineSmall
        )

        ColorCard("Primary", MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)
        ColorCard("Secondary", MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.onSecondary)
        ColorCard("Surface", MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.onSurface)
        ColorCard("Background", MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.onBackground)
        ColorCard("Error", MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.onError)
    }
}

@Composable
private fun ColorCard(name: String, backgroundColor: Color, contentColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth().height(60.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            contentAlignment = androidx.compose.ui.Alignment.CenterStart
        ) {
            Text(
                text = name,
                color = contentColor,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun TypographyShowcase() {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Display Large", style = MaterialTheme.typography.displayLarge)
        Text("Headline Large", style = MaterialTheme.typography.headlineLarge)
        Text("Title Large", style = MaterialTheme.typography.titleLarge)
        Text("Body Large", style = MaterialTheme.typography.bodyLarge)
        Text("Body Medium", style = MaterialTheme.typography.bodyMedium)
        Text("Label Small", style = MaterialTheme.typography.labelSmall)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MaterialComponentsShowcase() {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Composants Material3",
            style = MaterialTheme.typography.headlineSmall
        )

        Button(onClick = {}) {
            Text("Button Primary")
        }

        OutlinedButton(onClick = {}) {
            Text("Outlined Button")
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Ceci est une Card Material3",
                modifier = Modifier.padding(16.dp)
            )
        }

        OutlinedTextField(
            value = "Exemple de texte",
            onValueChange = {},
            label = { Text("TextField") }
        )
    }
}

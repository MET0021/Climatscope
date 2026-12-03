package com.myapp.climatscope.presentation.theme

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

/** Aperçus réutilisables : clair, sombre, et grande police (taille de police système à 200 %). */
@Preview(name = "Clair", showBackground = true, widthDp = 360)
annotation class LightPreview

@Preview(name = "Sombre", showBackground = true, widthDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
annotation class DarkPreview

@Preview(name = "Grande police (200 %)", showBackground = true, widthDp = 360, fontScale = 2f)
annotation class LargeFontPreview

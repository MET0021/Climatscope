package com.myapp.climatscope.presentation.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Espacements : une seule échelle pour toute l'app. */
object Spacing {
    val xxs: Dp = 4.dp
    val xs: Dp = 8.dp
    val s: Dp = 12.dp
    val m: Dp = 16.dp
    val l: Dp = 24.dp
    val xl: Dp = 32.dp

    /** Marge latérale d'écran, identique sur tous les écrans. */
    val screenGutter: Dp = 16.dp

    /** Taille minimale d'une cible tactile (recommandation Material / WCAG 2.5.5). */
    val minTouchTarget: Dp = 48.dp
}

/** Rayons de coins. */
object Corners {
    val small: Dp = 8.dp
    val medium: Dp = 16.dp
    val large: Dp = 24.dp
}

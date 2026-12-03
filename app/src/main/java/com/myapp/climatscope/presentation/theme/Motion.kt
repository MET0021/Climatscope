package com.myapp.climatscope.presentation.theme

import android.provider.Settings
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Vrai si l'utilisateur a désactivé les animations dans les réglages système
 * (« Supprimer les animations » / échelle d'animation à 0).
 */
@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        } catch (e: Exception) {
            false
        }
    }
}

/** Durée standard des transitions, nulle si les animations sont désactivées. */
fun motionDurationMillis(reduceMotion: Boolean, millis: Int = 300): Int = if (reduceMotion) 0 else millis

fun <T> motionTween(reduceMotion: Boolean, millis: Int = 300) =
    tween<T>(durationMillis = motionDurationMillis(reduceMotion, millis))

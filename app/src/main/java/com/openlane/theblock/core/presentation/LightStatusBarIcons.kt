package com.openlane.theblock.core.presentation

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Keeps the status bar icons white while enabled, for screens that draw a dark hero or photo behind the
// status bar in both themes. Restores the previous setting when disabled or when the caller leaves.
@Composable
fun LightStatusBarIcons(enabled: Boolean = true) {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(view, enabled) {
        if (!enabled) return@DisposableEffect onDispose {}
        val controller = WindowCompat.getInsetsController((view.context as Activity).window, view)
        val previous = controller.isAppearanceLightStatusBars
        controller.isAppearanceLightStatusBars = false
        onDispose { controller.isAppearanceLightStatusBars = previous }
    }
}

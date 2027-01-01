package com.abhii.instaarchive.ui.components

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.staticCompositionLocalOf

val LocalHapticEnabled = staticCompositionLocalOf { true }

fun performSoftHaptic(view: View, enabled: Boolean) {
    if (!enabled) return
    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
}

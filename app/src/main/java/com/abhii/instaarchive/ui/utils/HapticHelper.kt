package com.abhii.instaarchive.ui.utils

import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

object HapticHelper {
    fun triggerHaptic(haptic: HapticFeedback, enabled: Boolean, type: HapticFeedbackType = HapticFeedbackType.TextHandleMove) {
        if (enabled) {
            haptic.performHapticFeedback(type)
        }
    }
}

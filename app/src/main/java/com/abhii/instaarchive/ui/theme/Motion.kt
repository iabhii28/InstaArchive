package com.abhii.instaarchive.ui.theme

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset

/**
 * Material 3 Expressive / Google Pixel motion tokens.
 * Combines Emphasized Decelerate / Accelerate easing with physics-based springs
 * and fast exits so outgoing pages disappear crisply with zero ghosting.
 */
object MotionTokens {
    // Screen navigation (unified smooth Material 3 horizontal slide, subtle scale, and fade)
    const val SCREEN_ENTER_MS = 280
    const val SCREEN_ENTER_FADE_MS = 220
    const val SCREEN_ENTER_FADE_DELAY_MS = 25
    const val SCREEN_EXIT_MS = 180
    const val SCREEN_EXIT_FADE_MS = 95
    const val SCREEN_ENTER_SCALE = 0.965f
    const val SCREEN_EXIT_SCALE = 0.985f

    // Chrome bars (top bar / bottom nav)
    const val BAR_ENTER_MS = 220
    const val BAR_EXIT_MS = 120

    // Surfaces & overlays
    const val SHEET_BACKDROP_MS = 200
    const val DIALOG_ENTER_MS = 220
    const val SNACKBAR_ENTER_MS = 220
    const val DRAWER_EXPAND_MS = 260
    const val PRESS_MS = 120
    const val SWITCH_MS = 200
    const val NAV_PILL_MS = 240

    // Official Material 3 Emphasized curves (used across Pixel system apps)
    val M3EmphasizedDecelerate: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val M3EmphasizedAccelerate: Easing = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
    val M3StandardDecelerate: Easing = CubicBezierEasing(0.0f, 0.0f, 0.0f, 1.0f)
    val M3Ease: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val M3Spring: Easing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
    val M3PressEase: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    // Material 3 Expressive spatial & effects springs
    fun <T> spatialSpring(
        dampingRatio: Float = 0.84f,
        stiffness: Float = Spring.StiffnessMediumLow
    ): SpringSpec<T> = spring(dampingRatio = dampingRatio, stiffness = stiffness)

    fun expressiveFloatSpring(): SpringSpec<Float> = spring(
        dampingRatio = 0.78f,
        stiffness = Spring.StiffnessMedium
    )

    fun expressiveDpSpring(): SpringSpec<Dp> = spring(
        dampingRatio = 0.76f,
        stiffness = Spring.StiffnessMedium
    )

    fun crispOffsetSpring(): SpringSpec<IntOffset> = spring(
        dampingRatio = 0.88f,
        stiffness = Spring.StiffnessMediumLow
    )

    fun effectsFloatSpring(): SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )

    const val DIALOG_OFFSET_DP = 10f
    const val DIALOG_INITIAL_SCALE = 0.90f
    const val SNACKBAR_OFFSET_DP = 18f
    const val SNACKBAR_INITIAL_SCALE = 0.94f
}

private fun readAnimatorScale(context: Context): Float {
    return try {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
    } catch (_: Exception) {
        1f
    }
}

/**
 * Observes the Android system animator duration scale so all custom animations
 * respect "Remove animations" / animator_duration_scale == 0.
 */
@Composable
fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    var scale by remember(context) { mutableStateOf(readAnimatorScale(context)) }

    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                scale = readAnimatorScale(context)
            }
        }
        try {
            context.contentResolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
                false,
                observer
            )
        } catch (_: Exception) {
            // Leave initial scale value
        }
        onDispose {
            try {
                context.contentResolver.unregisterContentObserver(observer)
            } catch (_: Exception) {
                // Ignore
            }
        }
    }

    return scale > 0f
}

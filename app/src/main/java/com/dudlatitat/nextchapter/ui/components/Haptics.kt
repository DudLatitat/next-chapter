package com.dudlatitat.nextchapter.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

enum class HapticKind { Tap, Select, Success, Warning, Celebrate }

/**
 * Centralized haptic feedback helper honoring `LocalReduceMotion`.
 * Maps semantic actions to crisp Android platform constants without extra permissions.
 */
fun triggerHaptic(view: View, kind: HapticKind, reduceMotion: Boolean = false) {
    if (reduceMotion) return
    val constant = when (kind) {
        HapticKind.Tap -> HapticFeedbackConstants.CLOCK_TICK
        HapticKind.Select -> if (Build.VERSION.SDK_INT >= 27) HapticFeedbackConstants.TEXT_HANDLE_MOVE else HapticFeedbackConstants.CLOCK_TICK
        HapticKind.Success -> if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.KEYBOARD_TAP
        HapticKind.Warning -> if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS
        HapticKind.Celebrate -> HapticFeedbackConstants.LONG_PRESS
    }
    view.performHapticFeedback(constant)
}

@Composable
fun rememberHaptic(): (HapticKind) -> Unit {
    val view = LocalView.current
    val calm = LocalReduceMotion.current
    return remember(view, calm) { { kind -> triggerHaptic(view, kind, calm) } }
}

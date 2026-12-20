package com.tetris80.offline.ui.game

import kotlin.math.abs

enum class GestureAxis {
    UNDECIDED,
    HORIZONTAL,
    VERTICAL_DOWN,
    VERTICAL_UP
}

/**
 * Classificatore deterministico dei gesti touch sulla griglia.
 * Separa nettamente swipe rapido verso il basso (Hard Drop) dal trascinamento
 * prolungato verso il basso (Soft Drop) bloccando l'asse verticale per evitare
 * derive orizzontali involontarie del pollice.
 */
object TouchGestureClassifier {
    const val HARD_DROP_MAX_DURATION_MS = 350L
    const val HARD_DROP_LONG_SWIPE_MAX_MS = 480L
    const val SOFT_DROP_HOLD_DELAY_MS = 120L

    const val HARD_DROP_MIN_AVG_VELOCITY_DP = 420f
    const val HARD_DROP_MIN_PEAK_VELOCITY_DP = 650f
    const val HARD_DROP_LONG_SWIPE_MIN_VELOCITY_DP = 280f
    const val QUICK_FLICK_HORIZONTAL_DP = 420f

    fun isVerticalDownIntent(totalDx: Float, totalDy: Float, stepPx: Float): Boolean =
        totalDy >= stepPx * 0.75f && totalDy > abs(totalDx) * 1.25f

    fun isVerticalUpIntent(totalDx: Float, totalDy: Float, stepPx: Float): Boolean =
        totalDy <= -stepPx * 0.85f && abs(totalDy) > abs(totalDx) * 1.25f

    fun shouldTriggerHardDrop(
        hardDropEnabled: Boolean,
        axis: GestureAxis,
        movedHorizontally: Boolean,
        rotatedBySwipeUp: Boolean,
        totalDx: Float,
        totalDy: Float,
        elapsedMs: Long,
        peakDownVelocityPxPerSec: Float,
        stepPx: Float,
        density: Float
    ): Boolean {
        if (!hardDropEnabled || movedHorizontally || rotatedBySwipeUp) return false
        if (axis != GestureAxis.VERTICAL_DOWN && totalDy <= abs(totalDx) * 1.25f) return false
        if (totalDy < stepPx * 1.5f) return false

        val safeElapsedMs = elapsedMs.coerceAtLeast(1L)
        val avgDownVelocityDp = ((totalDy / safeElapsedMs) * 1000f) / density
        val peakDownVelocityDp = peakDownVelocityPxPerSec / density

        val isBriskFlick = safeElapsedMs <= HARD_DROP_MAX_DURATION_MS &&
            (avgDownVelocityDp >= HARD_DROP_MIN_AVG_VELOCITY_DP ||
                peakDownVelocityDp >= HARD_DROP_MIN_PEAK_VELOCITY_DP)

        val isDeliberateLongSwipe = safeElapsedMs <= HARD_DROP_LONG_SWIPE_MAX_MS &&
            totalDy >= stepPx * 4.0f &&
            avgDownVelocityDp >= HARD_DROP_LONG_SWIPE_MIN_VELOCITY_DP

        return isBriskFlick || isDeliberateLongSwipe
    }
}

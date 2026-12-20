package com.tetris80.offline.ui.game

import kotlin.math.abs

enum class GestureAxis {
    UNDECIDED,
    HORIZONTAL,
    VERTICAL_DOWN,
    VERTICAL_UP
}

/**
 * Classificatore deterministico dei gesti touch sulla griglia:
 * - Swipe leggero / corto verso il basso (o trascinamento lento): Soft Drop (accelera la caduta).
 * - Swipe deciso e ampio verso il basso (o flick rapido): Hard Drop (piazza subito il blocco).
 */
object TouchGestureClassifier {
    const val HARD_DROP_FLICK_MAX_MS = 350L
    const val HARD_DROP_WIDE_SWIPE_MAX_MS = 650L
    const val SOFT_DROP_HOLD_DELAY_MS = 100L

    const val HARD_DROP_WIDE_MIN_CELLS = 4.2f
    const val HARD_DROP_FLICK_MIN_CELLS = 1.8f

    const val HARD_DROP_WIDE_MIN_AVG_VELOCITY_DP = 220f
    const val HARD_DROP_WIDE_MIN_PEAK_VELOCITY_DP = 500f
    const val HARD_DROP_FLICK_MIN_AVG_VELOCITY_DP = 400f
    const val HARD_DROP_FLICK_MIN_PEAK_VELOCITY_DP = 620f
    const val QUICK_FLICK_HORIZONTAL_DP = 420f

    fun isVerticalDownIntent(totalDx: Float, totalDy: Float, stepPx: Float): Boolean =
        totalDy >= stepPx * 0.75f && totalDy > abs(totalDx) * 1.2f

    fun isVerticalUpIntent(totalDx: Float, totalDy: Float, stepPx: Float): Boolean =
        totalDy <= -stepPx * 0.85f && abs(totalDy) > abs(totalDx) * 1.25f

    /**
     * Scatta immediatamente durante lo swipe se l'utente compie uno swipe deciso e ampio
     * verso il basso (>= 4.2 celle) a velocità sostenuta, piazzando subito il blocco.
     */
    fun shouldTriggerImmediateHardDrop(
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
        if (axis != GestureAxis.VERTICAL_DOWN) return false
        if (totalDy < stepPx * HARD_DROP_WIDE_MIN_CELLS) return false
        if (totalDy <= abs(totalDx) * 1.2f) return false

        val safeElapsedMs = elapsedMs.coerceAtLeast(1L)
        if (safeElapsedMs > HARD_DROP_WIDE_SWIPE_MAX_MS) return false

        val avgDownVelocityDp = ((totalDy / safeElapsedMs) * 1000f) / density
        val peakDownVelocityDp = peakDownVelocityPxPerSec / density

        return avgDownVelocityDp >= HARD_DROP_WIDE_MIN_AVG_VELOCITY_DP ||
            peakDownVelocityDp >= HARD_DROP_WIDE_MIN_PEAK_VELOCITY_DP
    }

    /**
     * Scatta al rilascio del dito se l'utente ha effettuato un flick rapido verso il basso
     * anche più corto (>= 1.8 celle). Uno swipe leggero/lento invece resta puro Soft Drop.
     */
    fun shouldTriggerHardDropOnRelease(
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
        if (axis != GestureAxis.VERTICAL_DOWN && totalDy <= abs(totalDx) * 1.2f) return false
        if (totalDy < stepPx * HARD_DROP_FLICK_MIN_CELLS) return false

        val safeElapsedMs = elapsedMs.coerceAtLeast(1L)
        val avgDownVelocityDp = ((totalDy / safeElapsedMs) * 1000f) / density
        val peakDownVelocityDp = peakDownVelocityPxPerSec / density

        val isBriskFlick = safeElapsedMs <= HARD_DROP_FLICK_MAX_MS &&
            (avgDownVelocityDp >= HARD_DROP_FLICK_MIN_AVG_VELOCITY_DP ||
                peakDownVelocityDp >= HARD_DROP_FLICK_MIN_PEAK_VELOCITY_DP)

        val isWideDecisiveSwipe = safeElapsedMs <= HARD_DROP_WIDE_SWIPE_MAX_MS &&
            totalDy >= stepPx * HARD_DROP_WIDE_MIN_CELLS &&
            (avgDownVelocityDp >= HARD_DROP_WIDE_MIN_AVG_VELOCITY_DP ||
                peakDownVelocityDp >= HARD_DROP_WIDE_MIN_PEAK_VELOCITY_DP)

        return isBriskFlick || isWideDecisiveSwipe
    }
}

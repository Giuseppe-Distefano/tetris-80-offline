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
 * - Swipe verso il basso: Soft Drop a velocità progressiva (in base a quanto si trascina giù),
 *   combinabile con scorrimento orizzontale senza staccare il dito.
 * - Swipe verso l'alto: Hard Drop (se abilitato nelle impostazioni, piazza subito il blocco).
 * - Tap sulla griglia: rotazione oraria di 90°.
 */
object TouchGestureClassifier {
    const val HARD_DROP_SWIPE_UP_MIN_CELLS = 1.0f
    const val SOFT_DROP_START_CELLS = 0.75f
    const val SOFT_DROP_MAX_SPEED_CELLS = 4.5f
    const val SOFT_DROP_LATERAL_MIN_RATIO = 0.5f
    const val QUICK_FLICK_HORIZONTAL_DP = 420f

    fun isVerticalDownIntent(totalDx: Float, totalDy: Float, stepPx: Float): Boolean =
        totalDy >= stepPx * SOFT_DROP_START_CELLS && totalDy > abs(totalDx) * 1.2f

    fun isVerticalUpIntent(totalDx: Float, totalDy: Float, stepPx: Float): Boolean =
        totalDy <= -stepPx * HARD_DROP_SWIPE_UP_MIN_CELLS && abs(totalDy) > abs(totalDx) * 1.25f

    /**
     * Calcola l'intensità del Soft Drop in [0f..1f] in funzione dello spostamento verso il basso:
     * - < 0.75 celle: 0f (Soft Drop fermo / disattivato)
     * - 0.75 celle .. 4.5 celle: progressione lineare da 0.05f (caduta lenta) a 1.0f (caduta rapida)
     */
    fun computeSoftDropIntensity(totalDy: Float, stepPx: Float): Float {
        if (stepPx <= 0f) return 0f
        val startPx = stepPx * SOFT_DROP_START_CELLS
        if (totalDy < startPx) return 0f
        val maxPx = stepPx * SOFT_DROP_MAX_SPEED_CELLS
        val progress = ((totalDy - startPx) / (maxPx - startPx)).coerceIn(0f, 1f)
        return 0.05f + 0.95f * progress
    }

    /**
     * Durante il Soft Drop, consente comunque lo spostamento orizzontale senza staccare il dito
     * purché il movimento del singolo frame abbia una componente laterale intenzionale
     * (evita derive accidentali durante una discesa dritta).
     */
    fun shouldAccumulateHorizontalDuringSoftDrop(deltaX: Float, deltaY: Float): Boolean =
        abs(deltaX) > 0f && abs(deltaX) >= abs(deltaY) * SOFT_DROP_LATERAL_MIN_RATIO

    /**
     * Scatta immediatamente quando l'utente compie uno swipe verso l'alto (almeno 1 cella)
     * con Hard Drop abilitato e senza aver già iniziato un trascinamento orizzontale o verso il basso.
     */
    fun shouldTriggerHardDropBySwipeUp(
        hardDropEnabled: Boolean,
        axis: GestureAxis,
        movedHorizontally: Boolean,
        totalDx: Float,
        totalDy: Float,
        stepPx: Float
    ): Boolean {
        if (!hardDropEnabled || movedHorizontally || axis != GestureAxis.UNDECIDED) return false
        return isVerticalUpIntent(totalDx, totalDy, stepPx)
    }
}

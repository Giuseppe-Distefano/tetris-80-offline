package com.tetris80.offline.ui.game

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TouchGestureClassifierTest {

    private val density = 3.0f // tipico schermo smartphone ~480dpi
    private val stepPx = 27f * density // ~81 px per colonna

    @Test
    fun `upward swipe triggers hard drop when enabled`() {
        val totalDx = 10f * density
        val totalDy = -36f * density // ~1.33 celle verso l'alto

        assertTrue(TouchGestureClassifier.isVerticalUpIntent(totalDx, totalDy, stepPx))
        assertTrue(
            TouchGestureClassifier.shouldTriggerHardDropBySwipeUp(
                hardDropEnabled = true,
                axis = GestureAxis.UNDECIDED,
                movedHorizontally = false,
                totalDx = totalDx,
                totalDy = totalDy,
                stepPx = stepPx
            )
        )
    }

    @Test
    fun `upward swipe never triggers hard drop when option is disabled`() {
        val totalDx = 0f
        val totalDy = -60f * density

        assertTrue(TouchGestureClassifier.isVerticalUpIntent(totalDx, totalDy, stepPx))
        assertFalse(
            TouchGestureClassifier.shouldTriggerHardDropBySwipeUp(
                hardDropEnabled = false,
                axis = GestureAxis.UNDECIDED,
                movedHorizontally = false,
                totalDx = totalDx,
                totalDy = totalDy,
                stepPx = stepPx
            )
        )
    }

    @Test
    fun `short upward micro-movement does not trigger hard drop`() {
        val totalDx = 2f * density
        val totalDy = -16f * density // < 1 cella

        assertFalse(TouchGestureClassifier.isVerticalUpIntent(totalDx, totalDy, stepPx))
        assertFalse(
            TouchGestureClassifier.shouldTriggerHardDropBySwipeUp(
                hardDropEnabled = true,
                axis = GestureAxis.UNDECIDED,
                movedHorizontally = false,
                totalDx = totalDx,
                totalDy = totalDy,
                stepPx = stepPx
            )
        )
    }

    @Test
    fun `mostly horizontal upward diagonal does not trigger hard drop`() {
        val totalDx = 50f * density
        val totalDy = -35f * density

        assertFalse(TouchGestureClassifier.isVerticalUpIntent(totalDx, totalDy, stepPx))
        assertFalse(
            TouchGestureClassifier.shouldTriggerHardDropBySwipeUp(
                hardDropEnabled = true,
                axis = GestureAxis.UNDECIDED,
                movedHorizontally = false,
                totalDx = totalDx,
                totalDy = totalDy,
                stepPx = stepPx
            )
        )
    }

    @Test
    fun `upward movement after horizontal drag or downward soft drop does not trigger hard drop`() {
        val totalDx = 5f * density
        val totalDy = -50f * density

        assertFalse(
            TouchGestureClassifier.shouldTriggerHardDropBySwipeUp(
                hardDropEnabled = true,
                axis = GestureAxis.HORIZONTAL,
                movedHorizontally = true,
                totalDx = totalDx,
                totalDy = totalDy,
                stepPx = stepPx
            )
        )
        assertFalse(
            TouchGestureClassifier.shouldTriggerHardDropBySwipeUp(
                hardDropEnabled = true,
                axis = GestureAxis.VERTICAL_DOWN,
                movedHorizontally = false,
                totalDx = totalDx,
                totalDy = totalDy,
                stepPx = stepPx
            )
        )
    }

    @Test
    fun `downward swipe is classified as soft drop intent and never triggers hard drop`() {
        val totalDx = 12f * density
        val totalDy = 130f * density // anche ampio e veloce resta solo Soft Drop

        assertTrue(TouchGestureClassifier.isVerticalDownIntent(totalDx, totalDy, stepPx))
        assertFalse(TouchGestureClassifier.isVerticalUpIntent(totalDx, totalDy, stepPx))
        assertFalse(
            TouchGestureClassifier.shouldTriggerHardDropBySwipeUp(
                hardDropEnabled = true,
                axis = GestureAxis.UNDECIDED,
                movedHorizontally = false,
                totalDx = totalDx,
                totalDy = totalDy,
                stepPx = stepPx
            )
        )
    }

    @Test
    fun `soft drop intensity scales smoothly with downward drag distance`() {
        val belowThreshold = TouchGestureClassifier.computeSoftDropIntensity(stepPx * 0.5f, stepPx)
        val gentle = TouchGestureClassifier.computeSoftDropIntensity(stepPx * 1.0f, stepPx)
        val medium = TouchGestureClassifier.computeSoftDropIntensity(stepPx * 2.5f, stepPx)
        val deep = TouchGestureClassifier.computeSoftDropIntensity(stepPx * 5.0f, stepPx)

        assertTrue(belowThreshold == 0f)
        assertTrue(gentle in 0.05f..0.25f)
        assertTrue(medium in 0.4f..0.65f)
        assertTrue(deep == 1.0f)
        assertTrue(gentle < medium && medium < deep)
    }

    @Test
    fun `horizontal movement during soft drop ignores slight vertical tilt but allows lateral slide`() {
        // Leggera inclinazione durante una discesa dritta -> ignorata (niente deriva accidentale)
        assertFalse(TouchGestureClassifier.shouldAccumulateHorizontalDuringSoftDrop(deltaX = 3f, deltaY = 18f))

        // Spostamento orizzontale intenzionale a fine corsa (o diagonale marcata) -> consentito
        assertTrue(TouchGestureClassifier.shouldAccumulateHorizontalDuringSoftDrop(deltaX = 12f, deltaY = 0f))
        assertTrue(TouchGestureClassifier.shouldAccumulateHorizontalDuringSoftDrop(deltaX = -10f, deltaY = 6f))
    }
}

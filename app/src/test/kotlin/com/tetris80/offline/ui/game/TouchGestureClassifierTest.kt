package com.tetris80.offline.ui.game

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TouchGestureClassifierTest {

    private val density = 3.0f // tipico schermo smartphone ~480dpi
    private val stepPx = 27f * density // ~81 px per colonna

    @Test
    fun `natural quick thumb flick down triggers hard drop even with slight horizontal curve`() {
        val totalDx = 18f * density
        val totalDy = 95f * density // ~3.5 celle
        val elapsedMs = 175L // ~542 dp/s medi
        val peakVel = 780f * density

        assertTrue(TouchGestureClassifier.isVerticalDownIntent(totalDx, totalDy, stepPx))
        assertTrue(
            TouchGestureClassifier.shouldTriggerHardDrop(
                hardDropEnabled = true,
                axis = GestureAxis.VERTICAL_DOWN,
                movedHorizontally = false,
                rotatedBySwipeUp = false,
                totalDx = totalDx,
                totalDy = totalDy,
                elapsedMs = elapsedMs,
                peakDownVelocityPxPerSec = peakVel,
                stepPx = stepPx,
                density = density
            )
        )
    }

    @Test
    fun `deliberate long downward swipe triggers hard drop`() {
        val totalDx = 10f * density
        val totalDy = 140f * density // > 4 celle
        val elapsedMs = 390L // ~359 dp/s

        assertTrue(
            TouchGestureClassifier.shouldTriggerHardDrop(
                hardDropEnabled = true,
                axis = GestureAxis.VERTICAL_DOWN,
                movedHorizontally = false,
                rotatedBySwipeUp = false,
                totalDx = totalDx,
                totalDy = totalDy,
                elapsedMs = elapsedMs,
                peakDownVelocityPxPerSec = 500f * density,
                stepPx = stepPx,
                density = density
            )
        )
    }

    @Test
    fun `prolonged hold downward drag stays soft drop and does not trigger hard drop`() {
        val totalDx = 8f * density
        val totalDy = 75f * density
        val elapsedMs = 680L // tenuto premuto per soft drop controllato

        assertFalse(
            TouchGestureClassifier.shouldTriggerHardDrop(
                hardDropEnabled = true,
                axis = GestureAxis.VERTICAL_DOWN,
                movedHorizontally = false,
                rotatedBySwipeUp = false,
                totalDx = totalDx,
                totalDy = totalDy,
                elapsedMs = elapsedMs,
                peakDownVelocityPxPerSec = 320f * density,
                stepPx = stepPx,
                density = density
            )
        )
    }

    @Test
    fun `fast downward flick never triggers hard drop when option is disabled`() {
        assertFalse(
            TouchGestureClassifier.shouldTriggerHardDrop(
                hardDropEnabled = false,
                axis = GestureAxis.VERTICAL_DOWN,
                movedHorizontally = false,
                rotatedBySwipeUp = false,
                totalDx = 0f,
                totalDy = 180f * density,
                elapsedMs = 110L,
                peakDownVelocityPxPerSec = 2000f * density,
                stepPx = stepPx,
                density = density
            )
        )
    }
}

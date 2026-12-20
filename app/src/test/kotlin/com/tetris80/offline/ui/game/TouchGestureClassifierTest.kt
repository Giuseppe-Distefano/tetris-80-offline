package com.tetris80.offline.ui.game

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TouchGestureClassifierTest {

    private val density = 3.0f // tipico schermo smartphone ~480dpi
    private val stepPx = 27f * density // ~81 px per colonna

    @Test
    fun `wide decisive downward swipe triggers immediate hard drop during gesture`() {
        val totalDx = 14f * density
        val totalDy = 130f * density // ~4.8 celle (ampio e deciso)
        val elapsedMs = 420L // ~310 dp/s

        assertTrue(TouchGestureClassifier.isVerticalDownIntent(totalDx, totalDy, stepPx))
        assertTrue(
            TouchGestureClassifier.shouldTriggerImmediateHardDrop(
                hardDropEnabled = true,
                axis = GestureAxis.VERTICAL_DOWN,
                movedHorizontally = false,
                rotatedBySwipeUp = false,
                totalDx = totalDx,
                totalDy = totalDy,
                elapsedMs = elapsedMs,
                peakDownVelocityPxPerSec = 480f * density,
                stepPx = stepPx,
                density = density
            )
        )
    }

    @Test
    fun `natural quick thumb flick down triggers hard drop on release`() {
        val totalDx = 18f * density
        val totalDy = 95f * density // ~3.5 celle
        val elapsedMs = 175L // ~542 dp/s medi
        val peakVel = 780f * density

        assertTrue(
            TouchGestureClassifier.shouldTriggerHardDropOnRelease(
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
    fun `light short downward swipe stays soft drop and does not trigger hard drop`() {
        val totalDx = 6f * density
        val totalDy = 55f * density // ~2 celle, leggero
        val elapsedMs = 320L // ~172 dp/s

        assertFalse(
            TouchGestureClassifier.shouldTriggerImmediateHardDrop(
                hardDropEnabled = true,
                axis = GestureAxis.VERTICAL_DOWN,
                movedHorizontally = false,
                rotatedBySwipeUp = false,
                totalDx = totalDx,
                totalDy = totalDy,
                elapsedMs = elapsedMs,
                peakDownVelocityPxPerSec = 240f * density,
                stepPx = stepPx,
                density = density
            )
        )
        assertFalse(
            TouchGestureClassifier.shouldTriggerHardDropOnRelease(
                hardDropEnabled = true,
                axis = GestureAxis.VERTICAL_DOWN,
                movedHorizontally = false,
                rotatedBySwipeUp = false,
                totalDx = totalDx,
                totalDy = totalDy,
                elapsedMs = elapsedMs,
                peakDownVelocityPxPerSec = 240f * density,
                stepPx = stepPx,
                density = density
            )
        )
    }

    @Test
    fun `slow prolonged downward drag stays soft drop and does not trigger hard drop`() {
        val totalDx = 8f * density
        val totalDy = 135f * density // 5 celle, ma molto lento
        val elapsedMs = 1400L // ~96 dp/s

        assertFalse(
            TouchGestureClassifier.shouldTriggerImmediateHardDrop(
                hardDropEnabled = true,
                axis = GestureAxis.VERTICAL_DOWN,
                movedHorizontally = false,
                rotatedBySwipeUp = false,
                totalDx = totalDx,
                totalDy = totalDy,
                elapsedMs = elapsedMs,
                peakDownVelocityPxPerSec = 180f * density,
                stepPx = stepPx,
                density = density
            )
        )
        assertFalse(
            TouchGestureClassifier.shouldTriggerHardDropOnRelease(
                hardDropEnabled = true,
                axis = GestureAxis.VERTICAL_DOWN,
                movedHorizontally = false,
                rotatedBySwipeUp = false,
                totalDx = totalDx,
                totalDy = totalDy,
                elapsedMs = elapsedMs,
                peakDownVelocityPxPerSec = 180f * density,
                stepPx = stepPx,
                density = density
            )
        )
    }

    @Test
    fun `fast downward swipe never triggers hard drop when option is disabled`() {
        assertFalse(
            TouchGestureClassifier.shouldTriggerImmediateHardDrop(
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
        assertFalse(
            TouchGestureClassifier.shouldTriggerHardDropOnRelease(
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

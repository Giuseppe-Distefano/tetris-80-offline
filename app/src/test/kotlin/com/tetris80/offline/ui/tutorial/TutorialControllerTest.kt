package com.tetris80.offline.ui.tutorial

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TutorialControllerTest {

    @Test
    fun `full interactive walkthrough advances through all 7 steps to completion`() {
        val controller = TutorialController()

        // Step 1: OVERVIEW_HUD -> tap sulla griglia
        assertEquals(TutorialStep.OVERVIEW_HUD, controller.uiState.value.step)
        controller.onGridTap()
        assertEquals(TutorialStep.TRY_MOVE, controller.uiState.value.step)

        // Step 2: TRY_MOVE -> spostamento orizzontale
        controller.onMoveHorizontal(1)
        assertTrue(controller.uiState.value.stepJustCompleted)
        controller.onFrameTick(500L)
        assertEquals(TutorialStep.TRY_ROTATE, controller.uiState.value.step)

        // Step 3: TRY_ROTATE -> tap per ruotare
        controller.onGridTap()
        assertTrue(controller.uiState.value.stepJustCompleted)
        controller.onFrameTick(500L)
        assertEquals(TutorialStep.TRY_SOFT_DROP, controller.uiState.value.step)

        // Step 4: TRY_SOFT_DROP -> trascinamento verso il basso per almeno 2 righe
        controller.onSoftDropSpeed(1.0f)
        repeat(4) { controller.onFrameTick(100L) }
        assertTrue(controller.uiState.value.stepJustCompleted)
        controller.onFrameTick(500L)
        assertEquals(TutorialStep.TRY_HOLD, controller.uiState.value.step)

        // Step 5: TRY_HOLD -> tocca riquadro HOLD
        controller.onHold()
        assertNotNull(controller.uiState.value.engineState.heldPiece)
        assertTrue(controller.uiState.value.stepJustCompleted)
        controller.onFrameTick(500L)
        assertEquals(TutorialStep.TRY_HARD_DROP, controller.uiState.value.step)

        // Step 6: TRY_HARD_DROP -> swipe verso l'alto
        controller.onHardDrop()
        assertTrue(controller.uiState.value.stepJustCompleted)
        controller.onFrameTick(500L)
        assertEquals(TutorialStep.TRY_SCORING, controller.uiState.value.step)

        // Step 7: TRY_SCORING -> hard drop del pezzo I allineato sulla colonna 9 -> Tetris (+1200+ punti)
        controller.onHardDrop()
        // Completa animazione line clear (160 ms)
        repeat(3) { controller.onFrameTick(100L) }
        assertTrue(controller.uiState.value.engineState.score >= 1200)
        assertEquals(4, controller.uiState.value.engineState.linesCleared)
        assertTrue(controller.uiState.value.stepJustCompleted)

        // Avanza a COMPLETED
        controller.onFrameTick(700L)
        assertEquals(TutorialStep.COMPLETED, controller.uiState.value.step)
        assertTrue(controller.uiState.value.isCompleted)
    }

    @Test
    fun `skipToEnd jumps directly to COMPLETED and restart resets to step 1`() {
        val controller = TutorialController()
        controller.onGridTap() // Step 2
        assertEquals(TutorialStep.TRY_MOVE, controller.uiState.value.step)

        controller.skipToEnd()
        assertEquals(TutorialStep.COMPLETED, controller.uiState.value.step)
        assertTrue(controller.uiState.value.isCompleted)

        controller.restart()
        assertEquals(TutorialStep.OVERVIEW_HUD, controller.uiState.value.step)
        assertFalse(controller.uiState.value.isCompleted)
    }

    @Test
    fun `scoring step resets cleanly if player locks piece without clearing lines`() {
        val controller = TutorialController()
        // Raggiungi TRY_SCORING
        controller.onGridTap()
        controller.onMoveHorizontal(1); controller.onFrameTick(500L)
        controller.onGridTap(); controller.onFrameTick(500L)
        controller.onSoftDropSpeed(1.0f); repeat(4) { controller.onFrameTick(100L) }; controller.onFrameTick(500L)
        controller.onHold(); controller.onFrameTick(500L)
        controller.onHardDrop(); controller.onFrameTick(500L)
        assertEquals(TutorialStep.TRY_SCORING, controller.uiState.value.step)

        // Sposta il pezzo I fuori dalla colonna 9 e fai hard drop -> nessuna linea eliminata
        controller.onMoveHorizontal(-2)
        controller.onHardDrop()

        // Deve rimanere su TRY_SCORING con lo stato ripristinato per permettere di riprovare
        assertEquals(TutorialStep.TRY_SCORING, controller.uiState.value.step)
        assertEquals(0, controller.uiState.value.engineState.linesCleared)
    }
}

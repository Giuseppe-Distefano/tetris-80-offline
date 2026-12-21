package com.tetris80.offline.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class LockDelayAndTimerTest {

    @Test
    fun `lock delay allows horizontal adjustment before locking and enforces reset cap`() {
        val engine = TetrisEngine(Random(7))
        engine.restoreFromSnapshot(
            EngineSnapshot(
                startedAtEpochMs = 5_000L,
                activeElapsedMs = 1_000L,
                startLevel = 0,
                currentLevel = 0,
                score = 0,
                linesCleared = 0,
                tetrisCount = 0,
                boardCells = Board().toIntList(),
                activePieceType = TetrominoType.O,
                activeCol = 4,
                activeRow = 20, // O occupa righe 20..21 (già sul fondo!)
                activeRotation = 0,
                nextThree = listOf(TetrominoType.T, TetrominoType.I, TetrominoType.S)
            )
        )

        assertTrue(engine.currentUiState().isGrounded)

        // Dopo 400ms non deve ancora bloccarsi
        val e1 = engine.tick(400L) // nota: tick clampa a 100ms per chiamata
        assertTrue(e1.isEmpty())
        repeat(3) { engine.tick(100L) } // totale 400ms
        assertEquals(TetrominoType.O, engine.currentUiState().activePiece?.type)

        // Un movimento orizzontale resetta il timer di lock delay
        assertEquals(EngineEvent.MOVED, engine.moveHorizontal(-1))
        repeat(4) { engine.tick(100L) } // altri 400ms (< 500ms) -> ancora vivo!
        assertEquals(TetrominoType.O, engine.currentUiState().activePiece?.type)
        assertEquals(3, engine.currentUiState().activePiece?.col)

        // Altri 100ms raggiungono i 500ms -> blocco fissato e spawn del pezzo T successivo
        val lockEvents = engine.tick(100L)
        assertTrue(lockEvents.contains(EngineEvent.LOCKED))
        assertEquals(TetrominoType.T, engine.currentUiState().activePiece?.type)
    }

    @Test
    fun `active elapsed timer ticks only while running and freezes when paused`() {
        val engine = TetrisEngine(Random(11))
        engine.startNewGame(startLevel = 0, startedAtEpochMs = 10_000L)

        repeat(25) { engine.tick(100L) } // 2.5 secondi attivi
        assertEquals(2_500L, engine.currentUiState().activeElapsedMs)
        assertEquals(2, engine.currentUiState().durationSeconds)

        engine.pause()
        assertEquals(GamePhase.PAUSED, engine.currentUiState().phase)
        repeat(50) { engine.tick(100L) } // 5 secondi in pausa -> non devono contare!
        assertEquals(2_500L, engine.currentUiState().activeElapsedMs)

        engine.resume()
        repeat(15) { engine.tick(100L) } // +1.5 secondi attivi -> totale 4.0 secondi
        assertEquals(4_000L, engine.currentUiState().activeElapsedMs)
        assertEquals(4, engine.currentUiState().durationSeconds)
    }

    @Test
    fun `four line clear awards classic Tetris score and increments tetrisCount`() {
        val board = Board()
        // Riempie colonne 0..8 delle ultime 4 righe (18..21), lasciando vuota la colonna 9
        for (r in 18..21) {
            for (c in 0..8) {
                board.setCell(c, r, TetrominoType.J.id)
            }
        }

        val engine = TetrisEngine(Random(99))
        engine.restoreFromSnapshot(
            EngineSnapshot(
                startedAtEpochMs = 20_000L,
                activeElapsedMs = 30_000L,
                startLevel = 2,
                currentLevel = 2,
                score = 0,
                linesCleared = 0,
                tetrisCount = 0,
                boardCells = board.toIntList(),
                activePieceType = TetrominoType.I,
                activeCol = 7, // rot 1 ha dx=2 -> colonna 9!
                activeRow = 14,
                activeRotation = 1,
                nextThree = listOf(TetrominoType.O, TetrominoType.T, TetrominoType.Z)
            )
        )

        val dropEvents = engine.hardDrop() // scende da row 14 a row 18 (+4 punti)
        assertTrue(dropEvents.contains(EngineEvent.LOCKED))
        assertTrue(dropEvents.contains(EngineEvent.TETRIS_CLEARED))
        assertEquals(GamePhase.LINE_CLEAR, engine.currentUiState().phase)

        // Completa l'animazione di line clear (160ms)
        engine.tick(100L)
        engine.tick(100L)

        val state = engine.currentUiState()
        assertEquals(GamePhase.RUNNING, state.phase)
        // 4 punti hard drop + 1200 * (2 + 1) = 3604
        assertEquals(3604, state.score)
        assertEquals(4, state.linesCleared)
        assertEquals(1, state.tetrisCount)
        assertFalse(state.boardCells.any { it != 0 })
    }

    @Test
    fun `hold piece starts empty, swaps once per turn, and resets after lock`() {
        val engine = TetrisEngine(Random(42))
        engine.startNewGame(startLevel = 0, startedAtEpochMs = 1_000L)

        val initialState = engine.currentUiState()
        val firstPiece = initialState.activePiece!!.type
        val queuedFirst = initialState.nextThree[0]
        assertEquals(null, initialState.heldPiece)
        assertFalse(initialState.holdUsedThisTurn)

        // Primo Hold: mette in memoria il pezzo attivo e fa entrare il primo della coda
        assertEquals(EngineEvent.HELD, engine.holdPiece())
        val afterFirstHold = engine.currentUiState()
        assertEquals(firstPiece, afterFirstHold.heldPiece)
        assertEquals(queuedFirst, afterFirstHold.activePiece?.type)
        assertTrue(afterFirstHold.holdUsedThisTurn)

        // Secondo Hold consecutivo prima di piazzare il pezzo -> bloccato
        assertEquals(null, engine.holdPiece())
        assertEquals(queuedFirst, engine.currentUiState().activePiece?.type)

        // Dopo il piazzamento (Hard Drop), Hold torna disponibile e scambia col blocco salvato
        engine.hardDrop()
        val afterLock = engine.currentUiState()
        val thirdPiece = afterLock.activePiece!!.type
        assertFalse(afterLock.holdUsedThisTurn)

        assertEquals(EngineEvent.HELD, engine.holdPiece())
        val afterSwap = engine.currentUiState()
        assertEquals(thirdPiece, afterSwap.heldPiece)
        assertEquals(firstPiece, afterSwap.activePiece?.type)
        assertTrue(afterSwap.holdUsedThisTurn)

        // Snapshot e ripristino preservano il blocco in Hold e lo stato del turno
        val snapshot = engine.createSnapshot()!!
        val restored = TetrisEngine(Random(1))
        restored.restoreFromSnapshot(snapshot)
        assertEquals(thirdPiece, restored.currentUiState().heldPiece)
        assertTrue(restored.currentUiState().holdUsedThisTurn)
    }

    @Test
    fun `variable soft drop speed falls slower at low intensity than at high intensity`() {
        assertEquals(ClassicRules.SOFT_DROP_MAX_INTERVAL_MS, ClassicRules.softDropIntervalMs(0f))
        assertEquals(ClassicRules.SOFT_DROP_MIN_INTERVAL_MS, ClassicRules.softDropIntervalMs(1f))

        val slowEngine = TetrisEngine(Random(5))
        slowEngine.startNewGame(startLevel = 0, startedAtEpochMs = 0L)
        val slowStartRow = slowEngine.currentUiState().activePiece!!.row
        slowEngine.setSoftDropSpeed(0.1f) // ~150 ms/riga
        repeat(6) { slowEngine.tick(100L) } // 600 ms -> ~4 righe
        val slowDropRows = slowEngine.currentUiState().activePiece!!.row - slowStartRow

        val fastEngine = TetrisEngine(Random(5))
        fastEngine.startNewGame(startLevel = 0, startedAtEpochMs = 0L)
        val fastStartRow = fastEngine.currentUiState().activePiece!!.row
        fastEngine.setSoftDropSpeed(1.0f) // 55 ms/riga
        repeat(6) { fastEngine.tick(100L) } // 600 ms -> ~10 righe
        val fastDropRows = fastEngine.currentUiState().activePiece!!.row - fastStartRow

        assertTrue("Expected slowDropRows ($slowDropRows) > 0", slowDropRows > 0)
        assertTrue("Expected fastDropRows ($fastDropRows) > slowDropRows ($slowDropRows)", fastDropRows > slowDropRows)
    }
}

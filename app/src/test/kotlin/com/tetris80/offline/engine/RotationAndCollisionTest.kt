package com.tetris80.offline.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RotationAndCollisionTest {

    @Test
    fun `all 7 tetrominoes have exactly 4 cells in all 4 rotations`() {
        for (type in TetrominoType.entries) {
            for (rot in 0..3) {
                val cells = type.cells(rot)
                assertEquals("${type.name} rot $rot must have 4 cells", 4, cells.size)
                assertEquals("${type.name} rot $rot cells must be distinct", 4, cells.toSet().size)
            }
        }
    }

    @Test
    fun `board clears full rows and shifts upper rows down accurately`() {
        val board = Board()
        // Riempie interamente righe 20 e 21, e mette un blocco testimone in riga 19 col 4
        for (c in 0 until Board.WIDTH) {
            board.setCell(c, 20, TetrominoType.I.id)
            board.setCell(c, 21, TetrominoType.T.id)
        }
        board.setCell(4, 19, TetrominoType.O.id)

        val full = board.findFullRows()
        assertEquals(listOf(20, 21), full)

        val cleared = board.clearRows(full)
        assertEquals(2, cleared)
        // Il blocco testimone in (4, 19) deve essere sceso in (4, 21)
        assertEquals(TetrominoType.O.id, board.getCell(4, 21))
        assertEquals(0, board.getCell(4, 19))
        assertEquals(0, board.getCell(0, 21))
    }

    @Test
    fun `wall kick allows clockwise rotation of I piece against right border`() {
        val engine = TetrisEngine(Random(42))
        engine.startNewGame(startLevel = 0, startedAtEpochMs = 1000L)

        // Ripristina uno stato controllato con pezzo I verticale sul bordo destro (col 7, rot 1 -> cells x=9)
        val emptyBoard = Board().toIntList()
        engine.restoreFromSnapshot(
            EngineSnapshot(
                startedAtEpochMs = 1000L,
                activeElapsedMs = 0L,
                startLevel = 0,
                currentLevel = 0,
                score = 0,
                linesCleared = 0,
                tetrisCount = 0,
                boardCells = emptyBoard,
                activePieceType = TetrominoType.I,
                activeCol = 7,
                activeRow = 5,
                activeRotation = 1,
                nextThree = listOf(TetrominoType.T, TetrominoType.O, TetrominoType.L)
            )
        )

        val event = engine.rotateClockwise()
        assertNotNull("I piece near right wall should rotate via horizontal wall-kick", event)
        assertEquals(EngineEvent.ROTATED, event)
        val rotated = engine.currentUiState().activePiece!!
        assertEquals(2, rotated.rotation)
        assertTrue(rotated.absoluteCells().all { (c, r) -> c in 0 until Board.WIDTH && r in 0 until Board.TOTAL_HEIGHT })
    }

    @Test
    fun `ghost row projects piece to lowest valid row`() {
        val board = Board()
        // Ostacolo alla riga 18 colonna 4
        board.setCell(4, 18, TetrominoType.J.id)
        val piece = ActivePiece(TetrominoType.O, col = 3, row = 2, rotation = 0)
        // O occupa col 4..5 e row+0..row+1 -> la riga più bassa valida è 16 (occupa 16..17)
        assertEquals(16, board.computeGhostRow(piece))
        assertFalse(board.isValidPosition(piece.copy(row = 17)))
    }
}

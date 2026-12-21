package com.tetris80.offline.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EngineStressAndEdgeCaseTest {

    @Test
    fun `lock delay cap prevents infinite horizontal stalling on same row`() {
        val engine = TetrisEngine(Random(123))
        engine.restoreFromSnapshot(
            EngineSnapshot(
                startedAtEpochMs = 1_000L,
                activeElapsedMs = 0L,
                startLevel = 0,
                currentLevel = 0,
                score = 0,
                linesCleared = 0,
                tetrisCount = 0,
                boardCells = Board().toIntList(),
                activePieceType = TetrominoType.O,
                activeCol = 4,
                activeRow = 20,
                activeRotation = 0,
                nextThree = listOf(TetrominoType.I, TetrominoType.T, TetrominoType.L)
            )
        )

        // Oscilla continuamente destra/sinistra ogni 200ms: dopo MAX_LOCK_RESETS (8) deve fissarsi!
        var locked = false
        var dir = -1
        for (attempt in 1..25) {
            engine.moveHorizontal(dir)
            dir = -dir
            val events = engine.tick(100L) + engine.tick(100L)
            if (events.contains(EngineEvent.LOCKED)) {
                locked = true
                break
            }
        }
        assertTrue("Piece must lock once MAX_LOCK_RESETS is exhausted", locked)
        assertEquals(TetrominoType.I, engine.currentUiState().activePiece?.type)
    }

    @Test
    fun `step reset refreshes lock reset counter when piece drops off a ledge`() {
        val board = Board()
        // Crea una mensola sotto col 4..5 alla riga 12
        board.setCell(5, 12, TetrominoType.J.id)
        board.setCell(6, 12, TetrominoType.J.id)

        val engine = TetrisEngine(Random(55))
        engine.restoreFromSnapshot(
            EngineSnapshot(
                startedAtEpochMs = 1_000L,
                activeElapsedMs = 0L,
                startLevel = 0,
                currentLevel = 0,
                score = 0,
                linesCleared = 0,
                tetrisCount = 0,
                boardCells = board.toIntList(),
                activePieceType = TetrominoType.O, // occupa col+1..col+2 (5..6), row..row+1 (10..11)
                activeCol = 4,
                activeRow = 10,
                activeRotation = 0,
                nextThree = listOf(TetrominoType.T, TetrominoType.I, TetrominoType.S)
            )
        )

        assertTrue(engine.currentUiState().isGrounded)
        // Consuma alcuni reset sulla mensola oscillando tra col 4 e col 5
        repeat(3) {
            engine.tick(100L)
            engine.moveHorizontal(1)
            engine.tick(100L)
            engine.moveHorizontal(-1)
        }

        // Ora scivola a sinistra fuori dalla mensola (col 2 -> occupa 3..4, libero sotto!)
        engine.moveHorizontal(-1)
        engine.moveHorizontal(-1)
        assertTrue(!engine.currentUiState().isGrounded)

        // Scende fino al fondo (riga 20)
        var guard = 0
        while (!engine.currentUiState().isGrounded && guard < 120) {
            engine.tick(100L)
            guard++
        }
        assertEquals(20, engine.currentUiState().activePiece?.row)

        // Sul nuovo pavimento deve avere di nuovo i reset disponibili per almeno 400ms + mossa + 400ms
        repeat(4) { engine.tick(100L) }
        assertEquals(EngineEvent.MOVED, engine.moveHorizontal(-1))
        repeat(4) { engine.tick(100L) }
        assertEquals(TetrominoType.O, engine.currentUiState().activePiece?.type)
    }

    @Test
    fun `soft drop awards 1 point per cell descended and natural gravity awards 0`() {
        val engine = TetrisEngine(Random(88))
        engine.startNewGame(startLevel = 0, startedAtEpochMs = 1_000L)

        // Caduta naturale per 1 riga (800ms al livello 0) -> 0 punti
        repeat(8) { engine.tick(100L) }
        val rowAfterNatural = engine.currentUiState().activePiece!!.row
        assertEquals(TetrisEngine.SPAWN_ROW + 1, rowAfterNatural)
        assertEquals(0, engine.currentUiState().score)

        // Attiva soft drop (velocità media ~107ms/riga): in 400ms scende di almeno 3 righe -> +1 punto/riga
        engine.setSoftDrop(true)
        repeat(4) { engine.tick(100L) }
        engine.setSoftDrop(false)
        val state = engine.currentUiState()
        val descended = state.activePiece!!.row - rowAfterNatural
        assertTrue(descended >= 3)
        assertEquals(descended, state.score)
    }

    @Test
    fun `snapshot during paused line clear finalizes row removal while preserving paused state`() {
        val board = Board()
        for (c in 0..8) {
            board.setCell(c, 21, TetrominoType.L.id)
        }

        val engine = TetrisEngine(Random(77))
        engine.restoreFromSnapshot(
            EngineSnapshot(
                startedAtEpochMs = 1_000L,
                activeElapsedMs = 5_000L,
                startLevel = 1,
                currentLevel = 1,
                score = 100,
                linesCleared = 0,
                tetrisCount = 0,
                boardCells = board.toIntList(),
                activePieceType = TetrominoType.I,
                activeCol = 7, // rot 1 -> col 9
                activeRow = 18,
                activeRotation = 1,
                nextThree = listOf(TetrominoType.T, TetrominoType.O, TetrominoType.Z)
            )
        )

        engine.hardDrop()
        assertEquals(GamePhase.LINE_CLEAR, engine.currentUiState().phase)

        // Metti in pausa proprio durante i 160ms di flash e crea lo snapshot
        engine.pause()
        assertEquals(GamePhase.PAUSED, engine.currentUiState().phase)
        val snap = engine.createSnapshot()
        assertNotNull(snap)
        // Punteggio: 100 + 40 * (1 + 1) = 180
        assertEquals(180, snap!!.score)
        assertEquals(1, snap.linesCleared)
        // Il motore deve restare in PAUSED!
        assertEquals(GamePhase.PAUSED, engine.currentUiState().phase)
    }

    @Test
    fun `nes randomizer produces all 7 pieces with healthy anti-repeat distribution`() {
        val gen = PieceGenerator(Random(2026))
        val counts = mutableMapOf<TetrominoType, Int>()
        var consecutiveRepeats = 0
        var prev: TetrominoType? = null

        repeat(7_000) {
            val p = gen.nextPiece()
            counts[p] = (counts[p] ?: 0) + 1
            if (p == prev) consecutiveRepeats++
            prev = p
            assertEquals(3, gen.peekNextThree().size)
        }

        assertEquals(7, counts.size)
        for ((type, count) in counts) {
            // Atteso ~1000 per pezzo; verifichiamo range sano [800..1200]
            assertTrue("${type.name} count out of expected range: $count", count in 800..1200)
        }
        // In un dado uniforme puro 1/7 le ripetizioni sarebbero ~1000 (14.3%); col reroll NES sono ~3.5% (< 400)
        assertTrue("Expected reduced consecutive repeats, got $consecutiveRepeats", consecutiveRepeats < 450)
    }

    @Test
    fun `stress test 50 complete games with random inputs pauses and snapshot roundtrips`() {
        val rng = Random(987654)
        val startLevels = listOf(0, 4, 8, 13, 19)

        for (gameIdx in 0 until 50) {
            var engine = TetrisEngine(Random(gameIdx * 31 + 7))
            val startLvl = startLevels[gameIdx % startLevels.size]
            engine.startNewGame(startLevel = startLvl, startedAtEpochMs = 1_000_000L + gameIdx)

            var steps = 0
            while (engine.currentUiState().phase != GamePhase.GAME_OVER && steps < 20_000) {
                steps++
                when (rng.nextInt(12)) {
                    0, 1 -> engine.moveHorizontal(-1)
                    2, 3 -> engine.moveHorizontal(1)
                    4, 5 -> engine.rotateClockwise()
                    6 -> engine.setSoftDrop(rng.nextBoolean())
                    7 -> engine.hardDrop()
                    8 -> {
                        // Ciclo pausa + snapshot + restore in un nuovo engine!
                        engine.pause()
                        val elapsedBefore = engine.currentUiState().activeElapsedMs
                        engine.tick(100L)
                        assertEquals(elapsedBefore, engine.currentUiState().activeElapsedMs)
                        val snap = engine.createSnapshot()
                        if (snap != null) {
                            val freshEngine = TetrisEngine(Random(gameIdx * 17 + steps))
                            freshEngine.restoreFromSnapshot(snap)
                            engine = freshEngine
                        } else {
                            engine.resume()
                        }
                    }
                    else -> Unit
                }

                engine.tick(rng.nextLong(16L, 85L))

                val st = engine.currentUiState()
                assertEquals(3, st.nextThree.size)
                val active = st.activePiece
                if (active != null && st.phase != GamePhase.GAME_OVER) {
                    for ((c, r) in active.absoluteCells()) {
                        assertTrue("Col out of bounds: $c", c in 0 until Board.WIDTH)
                        assertTrue("Row out of bounds: $r", r in 0 until Board.TOTAL_HEIGHT)
                        if (!st.isSpawnBlocked) {
                            assertEquals(
                                "Active piece overlaps locked cell at ($c,$r)",
                                0,
                                st.boardCells[r * Board.WIDTH + c]
                            )
                        }
                    }
                }
            }

            assertEquals(
                "Game $gameIdx should terminate cleanly in GAME_OVER within step budget",
                GamePhase.GAME_OVER,
                engine.currentUiState().phase
            )
            assertTrue(engine.currentUiState().activeElapsedMs > 0L)
        }
    }

    @Test
    fun `blocked spawn grants 500ms grace window before game over`() {
        val board = Board()
        // Riempie le colonne centrali 3..6 fino alla cima (righe 0..21), lasciando libere 0..2 e 7..9
        for (r in 0 until Board.TOTAL_HEIGHT) {
            for (c in 3..6) {
                board.setCell(c, r, TetrominoType.J.id)
            }
        }
        // Lascia spazio per far bloccare un pezzo O in col 0..1 sul fondo (riga 20..21)
        val engine = TetrisEngine(Random(10))
        engine.restoreFromSnapshot(
            EngineSnapshot(
                startedAtEpochMs = 1_000L,
                activeElapsedMs = 5_000L,
                startLevel = 0,
                currentLevel = 0,
                score = 0,
                linesCleared = 0,
                tetrisCount = 0,
                boardCells = board.toIntList(),
                activePieceType = TetrominoType.O,
                activeCol = -1, // O occupa col+1..col+2 -> col 0..1
                activeRow = 20,
                activeRotation = 0,
                nextThree = listOf(TetrominoType.O, TetrominoType.T, TetrominoType.I)
            )
        )

        // Blocca il pezzo O -> spawna il nuovo pezzo O al centro sopra la torre piena
        val lockEvents = engine.hardDrop()
        assertTrue(lockEvents.contains(EngineEvent.LOCKED))
        assertTrue("Game must NOT end immediately on blocked spawn", !lockEvents.contains(EngineEvent.GAME_OVER))

        val spawnedState = engine.currentUiState()
        assertEquals(GamePhase.RUNNING, spawnedState.phase)
        assertTrue(spawnedState.isSpawnBlocked)
        assertTrue(spawnedState.isGrounded)
        assertNotNull(spawnedState.activePiece)

        // Dopo 400ms senza mosse è ancora vivo!
        repeat(4) { engine.tick(100L) }
        assertEquals(GamePhase.RUNNING, engine.currentUiState().phase)

        // Al raggiungimento dei 500ms senza aver trovato una posizione libera -> Game Over
        val overEvents = engine.tick(100L)
        assertTrue(overEvents.contains(EngineEvent.GAME_OVER))
        assertEquals(GamePhase.GAME_OVER, engine.currentUiState().phase)
    }

    @Test
    fun `player can rescue a blocked spawn piece by sliding it into an open side column within 500ms`() {
        val board = Board()
        // Torre centrale piena in colonne 3..6, ma colonne 0..2 completamente vuote!
        for (r in 0 until Board.TOTAL_HEIGHT) {
            for (c in 3..6) {
                board.setCell(c, r, TetrominoType.Z.id)
            }
        }
        val engine = TetrisEngine(Random(20))
        engine.restoreFromSnapshot(
            EngineSnapshot(
                startedAtEpochMs = 1_000L,
                activeElapsedMs = 2_000L,
                startLevel = 0,
                currentLevel = 0,
                score = 0,
                linesCleared = 0,
                tetrisCount = 0,
                boardCells = board.toIntList(),
                activePieceType = TetrominoType.O,
                activeCol = 6, // col 7..8 libere
                activeRow = 20,
                activeRotation = 0,
                nextThree = listOf(TetrominoType.O, TetrominoType.T, TetrominoType.L)
            )
        )

        engine.hardDrop()
        assertTrue(engine.currentUiState().isSpawnBlocked)
        assertEquals(GamePhase.RUNNING, engine.currentUiState().phase)

        // Entro 300ms il giocatore sposta il blocco O di 3 colonne a sinistra (da col 3 -> col 0 -> celle 1..2 libere!)
        engine.tick(100L)
        engine.moveHorizontal(-1)
        engine.tick(100L)
        engine.moveHorizontal(-1)
        engine.tick(100L)
        engine.moveHorizontal(-1)

        val rescued = engine.currentUiState()
        assertEquals(GamePhase.RUNNING, rescued.phase)
        assertTrue("Piece moved into open column must no longer be spawn-blocked", !rescued.isSpawnBlocked)
        assertTrue("Piece above open well should be falling freely", !rescued.isGrounded)
        assertNotNull(rescued.ghostRow)
    }
}

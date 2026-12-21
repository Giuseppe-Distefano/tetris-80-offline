package com.tetris80.offline.engine

import kotlin.random.Random

/**
 * Motore deterministico del Tetris anni '80 (100% puro Kotlin, nessuna dipendenza Android).
 * Gestisce gravità NES, punteggi classici, lock delay di 500 ms con cap sui reset,
 * animazione eliminazione righe e contatore del tempo effettivo di gioco.
 */
class TetrisEngine(
    random: Random = Random.Default
) {
    private val generator = PieceGenerator(random)
    private var board = Board()

    private var activePiece: ActivePiece? = null
    private var heldPiece: TetrominoType? = null
    private var holdUsedThisTurn: Boolean = false
    private var phase: GamePhase = GamePhase.PAUSED
    private var clearingRows: List<Int> = emptyList()

    private var startLevel: Int = 0
    private var currentLevel: Int = 0
    private var score: Int = 0
    private var linesCleared: Int = 0
    private var tetrisCount: Int = 0
    private var startedAtEpochMs: Long = 0L
    private var activeElapsedMs: Long = 0L

    private var gravityAccumulatorMs: Long = 0L
    private var lineClearTimerMs: Long = 0L
    private var isGrounded: Boolean = false
    private var isSpawnBlocked: Boolean = false
    private var lockTimerMs: Long = 0L
    private var lockResetCount: Int = 0
    private var lowestRowReached: Int = SPAWN_ROW
    private var softDropActive: Boolean = false
    private var softDropIntensity: Float = 0f

    fun startNewGame(
        startLevel: Int,
        startedAtEpochMs: Long = System.currentTimeMillis()
    ) {
        board = Board()
        generator.reset()
        this.startLevel = startLevel.coerceIn(
            ClassicRules.MIN_START_LEVEL,
            ClassicRules.MAX_START_LEVEL
        )
        this.currentLevel = this.startLevel
        this.score = 0
        this.linesCleared = 0
        this.tetrisCount = 0
        this.startedAtEpochMs = startedAtEpochMs
        this.activeElapsedMs = 0L
        this.clearingRows = emptyList()
        this.heldPiece = null
        this.holdUsedThisTurn = false
        this.softDropActive = false
        this.softDropIntensity = 0f
        resetPieceTimers()
        phase = GamePhase.RUNNING
        spawnNextPiece()
    }

    fun restoreFromSnapshot(snapshot: EngineSnapshot) {
        board = Board.fromIntList(snapshot.boardCells)
        generator.restoreQueue(snapshot.nextThree)
        startLevel = snapshot.startLevel.coerceIn(
            ClassicRules.MIN_START_LEVEL,
            ClassicRules.MAX_START_LEVEL
        )
        currentLevel = snapshot.currentLevel.coerceAtLeast(startLevel)
        score = snapshot.score.coerceAtLeast(0)
        linesCleared = snapshot.linesCleared.coerceAtLeast(0)
        tetrisCount = snapshot.tetrisCount.coerceAtLeast(0)
        startedAtEpochMs = snapshot.startedAtEpochMs
        activeElapsedMs = snapshot.activeElapsedMs.coerceAtLeast(0L)
        clearingRows = emptyList()
        heldPiece = snapshot.heldPieceType
        holdUsedThisTurn = snapshot.holdUsedThisTurn
        softDropActive = false
        softDropIntensity = 0f
        resetPieceTimers()

        val restoredPiece = ActivePiece(
            type = snapshot.activePieceType,
            col = snapshot.activeCol,
            row = snapshot.activeRow,
            rotation = Math.floorMod(snapshot.activeRotation, 4)
        )
        if (board.isValidPosition(restoredPiece)) {
            activePiece = restoredPiece
            isSpawnBlocked = false
            phase = GamePhase.RUNNING
            updateGroundedState()
        } else if (board.isWithinBounds(restoredPiece)) {
            activePiece = restoredPiece
            isSpawnBlocked = true
            isGrounded = true
            phase = GamePhase.RUNNING
        } else {
            activePiece = null
            isSpawnBlocked = false
            phase = GamePhase.GAME_OVER
        }
    }

    fun pause() {
        if (phase == GamePhase.RUNNING || phase == GamePhase.LINE_CLEAR) {
            softDropActive = false
            softDropIntensity = 0f
            phase = GamePhase.PAUSED
        }
    }

    fun resume() {
        if (phase == GamePhase.PAUSED) {
            phase = if (clearingRows.isNotEmpty()) GamePhase.LINE_CLEAR else GamePhase.RUNNING
        }
    }

    fun setSoftDrop(active: Boolean) {
        if (phase != GamePhase.RUNNING || !active) {
            softDropActive = false
            softDropIntensity = 0f
            return
        }
        softDropActive = true
        softDropIntensity = 0.5f
    }

    /**
     * Imposta la velocità continua del Soft Drop con intensità in [0f..1f].
     * Valori <= 0 disattivano il Soft Drop.
     */
    fun setSoftDropSpeed(intensity: Float) {
        if (phase != GamePhase.RUNNING || intensity <= 0f) {
            softDropActive = false
            softDropIntensity = 0f
            return
        }
        softDropActive = true
        softDropIntensity = intensity.coerceIn(0.01f, 1f)
    }

    /**
     * Funzione Hold: mette da parte il blocco attivo e lo sostituisce con quello in memoria
     * (o con il prossimo in coda se il riquadro Hold era vuoto).
     * Consentita una volta per ciascun blocco piazzato.
     */
    fun holdPiece(): EngineEvent? {
        if (phase != GamePhase.RUNNING || holdUsedThisTurn) return null
        val current = activePiece ?: return null
        val previouslyHeld = heldPiece
        heldPiece = current.type
        holdUsedThisTurn = true
        softDropActive = false
        softDropIntensity = 0f
        if (previouslyHeld != null) {
            spawnPiece(previouslyHeld)
        } else {
            spawnNextPiece()
        }
        return EngineEvent.HELD
    }

    fun moveHorizontal(deltaCol: Int): EngineEvent? {
        if (phase != GamePhase.RUNNING || deltaCol == 0) return null
        val piece = activePiece ?: return null
        val candidate = piece.moved(dCol = deltaCol)

        if (isSpawnBlocked) {
            if (!board.isWithinBounds(candidate)) return null
            activePiece = candidate
            if (board.isValidPosition(candidate)) {
                isSpawnBlocked = false
                lowestRowReached = candidate.row
                lockResetCount = 0
                onPieceAdjustedWhileGrounded()
            } else {
                refreshLockDelayWhileBlocked()
            }
            return EngineEvent.MOVED
        }

        if (!board.isValidPosition(candidate)) return null

        activePiece = candidate
        onPieceAdjustedWhileGrounded()
        return EngineEvent.MOVED
    }

    fun rotateClockwise(): EngineEvent? {
        if (phase != GamePhase.RUNNING) return null
        val piece = activePiece ?: return null

        if (isSpawnBlocked) {
            // 1. Prova prima a trovare una rotazione in una posizione valida (senza sovrapposizioni)
            for (kickDx in piece.type.wallKickOffsets()) {
                val candidate = piece.rotatedClockwise(kickDx = kickDx)
                if (board.isValidPosition(candidate)) {
                    activePiece = candidate
                    isSpawnBlocked = false
                    lowestRowReached = candidate.row
                    lockResetCount = 0
                    onPieceAdjustedWhileGrounded()
                    return EngineEvent.ROTATED
                }
            }
            // 2. Altrimenti consente comunque la rotazione entro i bordi durante la finestra di 500 ms
            for (kickDx in piece.type.wallKickOffsets()) {
                val candidate = piece.rotatedClockwise(kickDx = kickDx)
                if (board.isWithinBounds(candidate)) {
                    activePiece = candidate
                    refreshLockDelayWhileBlocked()
                    return EngineEvent.ROTATED
                }
            }
            return null
        }

        for (kickDx in piece.type.wallKickOffsets()) {
            val candidate = piece.rotatedClockwise(kickDx = kickDx)
            if (board.isValidPosition(candidate)) {
                activePiece = candidate
                onPieceAdjustedWhileGrounded()
                return EngineEvent.ROTATED
            }
        }
        return null
    }

    /**
     * Hard Drop opzionale: porta il blocco istantaneamente alla riga ghost
     * assegnando +1 punto per cella (parità con il punteggio Soft Drop anni '80).
     */
    fun hardDrop(): List<EngineEvent> {
        if (phase != GamePhase.RUNNING) return emptyList()
        val piece = activePiece ?: return emptyList()
        if (isSpawnBlocked) {
            softDropActive = false
            softDropIntensity = 0f
            return triggerGameOver()
        }
        val ghostRow = board.computeGhostRow(piece)
        val distance = (ghostRow - piece.row).coerceAtLeast(0)
        if (distance > 0) {
            score += distance
            activePiece = piece.copy(row = ghostRow)
        }
        softDropActive = false
        softDropIntensity = 0f
        return lockActivePiece()
    }

    /**
     * Avanza la simulazione di [deltaMs] millisecondi.
     * Il tempo effettivo di gioco aumenta esclusivamente in RUNNING o LINE_CLEAR.
     */
    fun tick(deltaMs: Long): List<EngineEvent> {
        if (deltaMs <= 0L) return emptyList()
        if (phase == GamePhase.PAUSED || phase == GamePhase.GAME_OVER) return emptyList()

        val clampedDt = deltaMs.coerceAtMost(ClassicRules.MAX_FRAME_DELTA_MS)
        activeElapsedMs += clampedDt

        if (phase == GamePhase.LINE_CLEAR) {
            lineClearTimerMs += clampedDt
            if (lineClearTimerMs >= ClassicRules.LINE_CLEAR_ANIM_MS) {
                return finishLineClear()
            }
            return emptyList()
        }

        val events = mutableListOf<EngineEvent>()
        val piece = activePiece ?: return events

        if (isSpawnBlocked) {
            isGrounded = true
            lockTimerMs += clampedDt
            if (lockTimerMs >= ClassicRules.LOCK_DELAY_MS) {
                events.addAll(triggerGameOver())
            }
            return events
        }

        val canFall = board.isValidPosition(piece.moved(dRow = 1))
        if (!canFall) {
            isGrounded = true
            lockTimerMs += clampedDt
            if (lockTimerMs >= ClassicRules.LOCK_DELAY_MS) {
                events.addAll(lockActivePiece())
            }
            return events
        }

        isGrounded = false
        val stepInterval = if (softDropActive) {
            minOf(
                ClassicRules.softDropIntervalMs(softDropIntensity),
                ClassicRules.gravityIntervalMs(currentLevel)
            )
        } else {
            ClassicRules.gravityIntervalMs(currentLevel)
        }

        gravityAccumulatorMs += clampedDt
        while (gravityAccumulatorMs >= stepInterval && phase == GamePhase.RUNNING) {
            val current = activePiece ?: break
            val nextDown = current.moved(dRow = 1)
            if (board.isValidPosition(nextDown)) {
                gravityAccumulatorMs -= stepInterval
                activePiece = nextDown
                if (nextDown.row > lowestRowReached) {
                    lowestRowReached = nextDown.row
                    lockResetCount = 0
                }
                if (softDropActive) {
                    score += 1
                }
                if (!board.isValidPosition(nextDown.moved(dRow = 1))) {
                    isGrounded = true
                    lockTimerMs = 0L
                    gravityAccumulatorMs = 0L
                    break
                }
            } else {
                isGrounded = true
                gravityAccumulatorMs = 0L
                break
            }
        }
        return events
    }

    fun isGameActive(): Boolean = phase != GamePhase.GAME_OVER && activePiece != null

    fun currentUiState(): EngineUiState {
        val piece = activePiece
        val ghostRow = if (piece != null && !isSpawnBlocked && phase != GamePhase.GAME_OVER) {
            board.computeGhostRow(piece)
        } else {
            null
        }
        return EngineUiState(
            boardCells = board.snapshotCells(),
            activePiece = piece,
            ghostRow = ghostRow,
            nextThree = generator.peekNextThree(),
            heldPiece = heldPiece,
            holdUsedThisTurn = holdUsedThisTurn,
            clearingRows = clearingRows,
            score = score,
            startLevel = startLevel,
            currentLevel = currentLevel,
            linesCleared = linesCleared,
            tetrisCount = tetrisCount,
            startedAtEpochMs = startedAtEpochMs,
            activeElapsedMs = activeElapsedMs,
            phase = phase,
            isGrounded = isGrounded,
            isSpawnBlocked = isSpawnBlocked
        )
    }

    fun createSnapshot(): EngineSnapshot? {
        if (phase == GamePhase.GAME_OVER) return null
        // Se eravamo nel breve flash di eliminazione righe, finalizziamo prima di salvare
        if (clearingRows.isNotEmpty()) {
            finishLineClear()
            if (phase == GamePhase.GAME_OVER) return null
        }
        val piece = activePiece ?: return null
        return EngineSnapshot(
            startedAtEpochMs = startedAtEpochMs,
            activeElapsedMs = activeElapsedMs,
            startLevel = startLevel,
            currentLevel = currentLevel,
            score = score,
            linesCleared = linesCleared,
            tetrisCount = tetrisCount,
            boardCells = board.toIntList(),
            activePieceType = piece.type,
            activeCol = piece.col,
            activeRow = piece.row,
            activeRotation = piece.rotation,
            nextThree = generator.peekNextThree(),
            heldPieceType = heldPiece,
            holdUsedThisTurn = holdUsedThisTurn
        )
    }

    private fun onPieceAdjustedWhileGrounded() {
        val piece = activePiece ?: return
        val canFall = board.isValidPosition(piece.moved(dRow = 1))
        if (canFall) {
            isGrounded = false
            lockTimerMs = 0L
        } else if (isGrounded) {
            if (lockResetCount < ClassicRules.MAX_LOCK_RESETS) {
                lockTimerMs = 0L
                lockResetCount++
            }
        } else {
            isGrounded = true
            lockTimerMs = 0L
        }
    }

    private fun updateGroundedState() {
        val piece = activePiece ?: return
        isGrounded = !board.isValidPosition(piece.moved(dRow = 1))
    }

    private fun lockActivePiece(): List<EngineEvent> {
        val piece = activePiece ?: return emptyList()
        val events = mutableListOf(EngineEvent.LOCKED)
        board.lockPiece(piece)
        activePiece = null
        holdUsedThisTurn = false
        softDropActive = false
        softDropIntensity = 0f
        resetPieceTimers()

        val fullRows = board.findFullRows()
        if (fullRows.isNotEmpty()) {
            clearingRows = fullRows
            lineClearTimerMs = 0L
            phase = GamePhase.LINE_CLEAR
            events.add(
                if (fullRows.size == 4) EngineEvent.TETRIS_CLEARED else EngineEvent.LINES_CLEARED
            )
        } else {
            if (!spawnNextPiece()) {
                events.add(EngineEvent.GAME_OVER)
            }
        }
        return events
    }

    private fun finishLineClear(): List<EngineEvent> {
        val wasPaused = (phase == GamePhase.PAUSED)
        val events = mutableListOf<EngineEvent>()
        val clearedCount = board.clearRows(clearingRows)
        clearingRows = emptyList()
        lineClearTimerMs = 0L

        if (clearedCount > 0) {
            score += ClassicRules.lineClearScore(clearedCount, currentLevel)
            linesCleared += clearedCount
            if (clearedCount == 4) {
                tetrisCount += 1
            }
            val newLevel = ClassicRules.computeLevel(startLevel, linesCleared)
            if (newLevel > currentLevel) {
                currentLevel = newLevel
                events.add(EngineEvent.LEVEL_UP)
            }
        }

        if (!spawnNextPiece()) {
            events.add(EngineEvent.GAME_OVER)
        } else {
            phase = if (wasPaused) GamePhase.PAUSED else GamePhase.RUNNING
        }
        return events
    }

    private fun refreshLockDelayWhileBlocked() {
        isGrounded = true
        if (lockResetCount < ClassicRules.MAX_LOCK_RESETS) {
            lockTimerMs = 0L
            lockResetCount++
        }
    }

    private fun triggerGameOver(): List<EngineEvent> {
        activePiece = null
        isSpawnBlocked = false
        isGrounded = false
        softDropActive = false
        softDropIntensity = 0f
        phase = GamePhase.GAME_OVER
        return listOf(EngineEvent.GAME_OVER)
    }

    private fun spawnNextPiece(): Boolean = spawnPiece(generator.nextPiece())

    private fun spawnPiece(nextType: TetrominoType): Boolean {
        val standardSpawn = ActivePiece(
            type = nextType,
            col = SPAWN_COL,
            row = SPAWN_ROW,
            rotation = 0
        )
        val upperBufferSpawn = ActivePiece(
            type = nextType,
            col = SPAWN_COL,
            row = 0,
            rotation = 0
        )
        resetPieceTimers()
        return when {
            board.isValidPosition(standardSpawn) -> {
                activePiece = standardSpawn
                isSpawnBlocked = false
                updateGroundedState()
                true
            }
            board.isValidPosition(upperBufferSpawn) -> {
                activePiece = upperBufferSpawn
                lowestRowReached = 0
                isSpawnBlocked = false
                updateGroundedState()
                true
            }
            else -> {
                // Concede al giocatore la finestra di 500 ms (lock delay) per spostare
                // o ruotare quest'ultimo blocco in uno spazio libero prima del Game Over.
                activePiece = standardSpawn
                isSpawnBlocked = true
                isGrounded = true
                lockTimerMs = 0L
                true
            }
        }
    }

    private fun resetPieceTimers() {
        gravityAccumulatorMs = 0L
        isGrounded = false
        isSpawnBlocked = false
        lockTimerMs = 0L
        lockResetCount = 0
        lowestRowReached = activePiece?.row ?: SPAWN_ROW
    }

    companion object {
        const val SPAWN_COL = 3
        const val SPAWN_ROW = 1
    }
}

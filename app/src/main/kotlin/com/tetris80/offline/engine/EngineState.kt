package com.tetris80.offline.engine

enum class GamePhase {
    RUNNING,
    PAUSED,
    LINE_CLEAR,
    GAME_OVER
}

enum class EngineEvent {
    MOVED,
    ROTATED,
    HELD,
    LOCKED,
    LINES_CLEARED,
    TETRIS_CLEARED,
    LEVEL_UP,
    GAME_OVER
}

/**
 * Snapshot immutabile per il rendering Compose a 60/120 Hz.
 */
data class EngineUiState(
    val boardCells: IntArray,
    val activePiece: ActivePiece?,
    val ghostRow: Int?,
    val nextThree: List<TetrominoType>,
    val heldPiece: TetrominoType? = null,
    val holdUsedThisTurn: Boolean = false,
    val clearingRows: List<Int>,
    val score: Int,
    val startLevel: Int,
    val currentLevel: Int,
    val linesCleared: Int,
    val tetrisCount: Int,
    val startedAtEpochMs: Long,
    val activeElapsedMs: Long,
    val phase: GamePhase,
    val isGrounded: Boolean,
    val isSpawnBlocked: Boolean = false
) {
    val durationSeconds: Int get() = (activeElapsedMs / 1000L).toInt()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EngineUiState) return false
        return boardCells.contentEquals(other.boardCells) &&
            activePiece == other.activePiece &&
            ghostRow == other.ghostRow &&
            nextThree == other.nextThree &&
            heldPiece == other.heldPiece &&
            holdUsedThisTurn == other.holdUsedThisTurn &&
            clearingRows == other.clearingRows &&
            score == other.score &&
            startLevel == other.startLevel &&
            currentLevel == other.currentLevel &&
            linesCleared == other.linesCleared &&
            tetrisCount == other.tetrisCount &&
            startedAtEpochMs == other.startedAtEpochMs &&
            activeElapsedMs == other.activeElapsedMs &&
            phase == other.phase &&
            isGrounded == other.isGrounded &&
            isSpawnBlocked == other.isSpawnBlocked
    }

    override fun hashCode(): Int {
        var result = boardCells.contentHashCode()
        result = 31 * result + (activePiece?.hashCode() ?: 0)
        result = 31 * result + (ghostRow ?: 0)
        result = 31 * result + nextThree.hashCode()
        result = 31 * result + (heldPiece?.hashCode() ?: 0)
        result = 31 * result + holdUsedThisTurn.hashCode()
        result = 31 * result + clearingRows.hashCode()
        result = 31 * result + score
        result = 31 * result + startLevel
        result = 31 * result + currentLevel
        result = 31 * result + linesCleared
        result = 31 * result + tetrisCount
        result = 31 * result + startedAtEpochMs.hashCode()
        result = 31 * result + activeElapsedMs.hashCode()
        result = 31 * result + phase.hashCode()
        result = 31 * result + isGrounded.hashCode()
        result = 31 * result + isSpawnBlocked.hashCode()
        return result
    }
}

/**
 * DTO puro del motore per il salvataggio e il ripristino fedele della partita.
 */
data class EngineSnapshot(
    val startedAtEpochMs: Long,
    val activeElapsedMs: Long,
    val startLevel: Int,
    val currentLevel: Int,
    val score: Int,
    val linesCleared: Int,
    val tetrisCount: Int,
    val boardCells: List<Int>,
    val activePieceType: TetrominoType,
    val activeCol: Int,
    val activeRow: Int,
    val activeRotation: Int,
    val nextThree: List<TetrominoType>,
    val heldPieceType: TetrominoType? = null,
    val holdUsedThisTurn: Boolean = false
)

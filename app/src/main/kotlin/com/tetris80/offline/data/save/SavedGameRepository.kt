package com.tetris80.offline.data.save

import com.tetris80.offline.engine.Board
import com.tetris80.offline.engine.EngineSnapshot
import com.tetris80.offline.engine.TetrominoType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class SavedGameDto(
    val schemaVersion: Int = 1,
    val savedAtEpochMs: Long,
    val startedAtEpochMs: Long,
    val activeElapsedMs: Long,
    val startLevel: Int,
    val currentLevel: Int,
    val score: Int,
    val linesCleared: Int,
    val tetrisCount: Int,
    val boardCells: List<Int>,
    val activePieceType: String,
    val activeCol: Int,
    val activeRow: Int,
    val activeRotation: Int,
    val nextQueue: List<String>,
    val heldPieceType: String? = null,
    val holdUsedThisTurn: Boolean = false
)

data class SavedGameSummary(
    val score: Int,
    val currentLevel: Int,
    val linesCleared: Int,
    val durationSeconds: Int,
    val savedAtEpochMs: Long
)

/**
 * Gestore persistenza atomica della partita in corso su file JSON locale.
 * Scrive su file temporaneo + rename atomico per prevenire corruzioni in caso
 * di spegnimento improvviso o chiusura forzata dell'app.
 */
class SavedGameRepository(
    private val storageDir: File
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val saveFile: File get() = File(storageDir, SAVE_FILE_NAME)
    private val tempFile: File get() = File(storageDir, "$SAVE_FILE_NAME.tmp")

    private val _summary = MutableStateFlow(readSummaryInternal())
    val savedSummary: StateFlow<SavedGameSummary?> = _summary.asStateFlow()

    fun refresh() {
        _summary.value = readSummaryInternal()
    }

    fun hasSavedGame(): Boolean = _summary.value != null

    @Synchronized
    fun saveSnapshot(snapshot: EngineSnapshot, savedAtEpochMs: Long = System.currentTimeMillis()) {
        if (!storageDir.exists()) storageDir.mkdirs()
        val dto = SavedGameDto(
            schemaVersion = 1,
            savedAtEpochMs = savedAtEpochMs,
            startedAtEpochMs = snapshot.startedAtEpochMs,
            activeElapsedMs = snapshot.activeElapsedMs,
            startLevel = snapshot.startLevel,
            currentLevel = snapshot.currentLevel,
            score = snapshot.score,
            linesCleared = snapshot.linesCleared,
            tetrisCount = snapshot.tetrisCount,
            boardCells = snapshot.boardCells,
            activePieceType = snapshot.activePieceType.name,
            activeCol = snapshot.activeCol,
            activeRow = snapshot.activeRow,
            activeRotation = snapshot.activeRotation,
            nextQueue = snapshot.nextThree.map { it.name },
            heldPieceType = snapshot.heldPieceType?.name,
            holdUsedThisTurn = snapshot.holdUsedThisTurn
        )
        val encoded = json.encodeToString(dto)
        tempFile.writeText(encoded)
        if (!tempFile.renameTo(saveFile)) {
            saveFile.writeText(encoded)
            tempFile.delete()
        }
        _summary.value = dto.toSummary()
    }

    @Synchronized
    fun loadSnapshot(): EngineSnapshot? {
        val dto = readDtoInternal() ?: return null
        if (dto.boardCells.size != Board.TOTAL_CELLS) return null
        return EngineSnapshot(
            startedAtEpochMs = dto.startedAtEpochMs,
            activeElapsedMs = dto.activeElapsedMs,
            startLevel = dto.startLevel,
            currentLevel = dto.currentLevel,
            score = dto.score,
            linesCleared = dto.linesCleared,
            tetrisCount = dto.tetrisCount,
            boardCells = dto.boardCells,
            activePieceType = TetrominoType.fromNameOrDefault(dto.activePieceType),
            activeCol = dto.activeCol,
            activeRow = dto.activeRow,
            activeRotation = dto.activeRotation,
            nextThree = dto.nextQueue.map { TetrominoType.fromNameOrDefault(it) },
            heldPieceType = dto.heldPieceType?.let { TetrominoType.fromNameOrDefault(it) },
            holdUsedThisTurn = dto.holdUsedThisTurn
        )
    }

    @Synchronized
    fun clearSavedGame() {
        if (saveFile.exists()) saveFile.delete()
        if (tempFile.exists()) tempFile.delete()
        _summary.value = null
    }

    private fun readSummaryInternal(): SavedGameSummary? = readDtoInternal()?.toSummary()

    private fun readDtoInternal(): SavedGameDto? {
        if (!saveFile.exists()) return null
        return runCatching {
            val content = saveFile.readText()
            val dto = json.decodeFromString<SavedGameDto>(content)
            if (dto.boardCells.size == Board.TOTAL_CELLS) dto else null
        }.getOrNull()
    }

    private fun SavedGameDto.toSummary(): SavedGameSummary = SavedGameSummary(
        score = score,
        currentLevel = currentLevel,
        linesCleared = linesCleared,
        durationSeconds = (activeElapsedMs / 1000L).toInt(),
        savedAtEpochMs = savedAtEpochMs
    )

    companion object {
        private const val SAVE_FILE_NAME = "saved_game.json"
    }
}

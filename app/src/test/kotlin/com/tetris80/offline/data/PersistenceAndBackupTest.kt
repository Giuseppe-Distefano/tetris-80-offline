package com.tetris80.offline.data

import com.tetris80.offline.data.backup.HistoryBackupCodec
import com.tetris80.offline.data.backup.HistoryBackupManager
import com.tetris80.offline.data.db.MatchDao
import com.tetris80.offline.data.db.MatchEntity
import com.tetris80.offline.data.save.SavedGameRepository
import com.tetris80.offline.engine.Board
import com.tetris80.offline.engine.EngineSnapshot
import com.tetris80.offline.engine.TetrominoType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PersistenceAndBackupTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `saved game repository persists restores and clears snapshot atomically`() {
        val repo = SavedGameRepository(tempFolder.root)
        assertFalse(repo.hasSavedGame())
        assertNull(repo.loadSnapshot())

        val board = Board().apply {
            setCell(0, 21, TetrominoType.L.id)
            setCell(9, 21, TetrominoType.Z.id)
        }
        val original = EngineSnapshot(
            startedAtEpochMs = 1_700_000_000_000L,
            activeElapsedMs = 123_456L,
            startLevel = 4,
            currentLevel = 7,
            score = 18_450,
            linesCleared = 33,
            tetrisCount = 4,
            boardCells = board.toIntList(),
            activePieceType = TetrominoType.T,
            activeCol = 4,
            activeRow = 6,
            activeRotation = 2,
            nextThree = listOf(TetrominoType.I, TetrominoType.S, TetrominoType.O)
        )

        repo.saveSnapshot(original, savedAtEpochMs = 1_700_000_500_000L)
        assertTrue(repo.hasSavedGame())
        assertEquals(123, repo.savedSummary.value?.durationSeconds)

        val restored = repo.loadSnapshot()
        assertNotNull(restored)
        assertEquals(original, restored)

        repo.clearSavedGame()
        assertFalse(repo.hasSavedGame())
        assertNull(repo.loadSnapshot())
    }

    @Test
    fun `history JSON export and import deduplicates existing matches`() = runTest {
        val fakeDao = InMemoryMatchDao()
        val m1 = MatchEntity(
            startedAtEpochMs = 1_700_100_000_000L,
            durationSeconds = 320,
            score = 24_800,
            startLevel = 3,
            reachedLevel = 8,
            linesCleared = 54,
            tetrisCount = 6
        )
        val m2 = MatchEntity(
            startedAtEpochMs = 1_700_200_000_000L,
            durationSeconds = 610,
            score = 81_200,
            startLevel = 6,
            reachedLevel = 14,
            linesCleared = 82,
            tetrisCount = 12
        )
        fakeDao.insert(m1)

        val backupJson = HistoryBackupCodec.encode(listOf(m1, m2), exportedAtEpochMs = 1_700_300_000_000L)
        val manager = HistoryBackupManager(fakeDao)

        // Prima importazione: m1 già presente (skippata), m2 importata
        val res1 = manager.importJson(backupJson)
        assertEquals(1, res1.importedCount)
        assertEquals(1, res1.skippedDuplicates)
        assertEquals(2, fakeDao.getAllSnapshot().size)

        // Seconda importazione identica: 0 importate, 2 skippate
        val res2 = manager.importJson(backupJson)
        assertEquals(0, res2.importedCount)
        assertEquals(2, res2.skippedDuplicates)
    }

    private class InMemoryMatchDao : MatchDao {
        private val items = MutableStateFlow<List<MatchEntity>>(emptyList())
        private var nextId = 1L

        override suspend fun insert(match: MatchEntity): Long {
            val id = nextId++
            items.value = items.value + match.copy(id = id)
            return id
        }

        override fun observeAllByRecent(): Flow<List<MatchEntity>> =
            items.map { it.sortedByDescending { m -> m.startedAtEpochMs } }

        override fun observeAllByScore(): Flow<List<MatchEntity>> =
            items.map { it.sortedByDescending { m -> m.score } }

        override fun observeAllByDuration(): Flow<List<MatchEntity>> =
            items.map { it.sortedByDescending { m -> m.durationSeconds } }

        override fun observeBestScore(): Flow<Int?> =
            items.map { list -> list.maxOfOrNull { it.score } }

        override suspend fun getAllSnapshot(): List<MatchEntity> =
            items.value.sortedBy { it.startedAtEpochMs }

        override suspend fun countBySignature(startedAt: Long, durationSeconds: Int, score: Int): Int =
            items.value.count {
                it.startedAtEpochMs == startedAt &&
                    it.durationSeconds == durationSeconds &&
                    it.score == score
            }

        override suspend fun deleteById(id: Long) {
            items.value = items.value.filterNot { it.id == id }
        }
    }
}

package com.tetris80.offline.ui.game

import com.tetris80.offline.data.db.MatchDao
import com.tetris80.offline.data.db.MatchEntity
import com.tetris80.offline.data.save.SavedGameRepository
import com.tetris80.offline.engine.GamePhase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class GameSessionControllerTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `abandon with save preserves state without writing history and game over records history once`() = runTest {
        val dao = FakeMatchDao()
        val saveRepo = SavedGameRepository(tempFolder.root)
        val controller = GameSessionController(dao, saveRepo, this)

        controller.startNewGame(startLevel = 5)
        repeat(20) { controller.onFrameTick(100L, currentDbBestScore = 0) }
        controller.hardDrop(currentDbBestScore = 0)
        val scoreBeforeSave = controller.uiState.value.score
        val elapsedBeforeSave = controller.uiState.value.activeElapsedMs
        assertTrue(scoreBeforeSave > 0)

        // Pausa -> Abbandona e salva stato
        controller.openPauseMenu()
        assertTrue(controller.showPauseMenu.value)
        controller.abandonAndSave()
        advanceUntilIdle()

        assertTrue("Saved game must exist after abandonAndSave", saveRepo.hasSavedGame())
        assertEquals("Abandoned game must NOT enter history", 0, dao.getAllSnapshot().size)

        // Riprendi partita salvata in un nuovo controller (come dopo riavvio app)
        val controller2 = GameSessionController(dao, saveRepo, this)
        assertTrue(controller2.resumeSavedGame())
        assertEquals(scoreBeforeSave, controller2.uiState.value.score)
        assertEquals(elapsedBeforeSave, controller2.uiState.value.activeElapsedMs)

        // Porta la partita a Game Over impilando hard drop al centro
        var safety = 0
        while (controller2.uiState.value.phase != GamePhase.GAME_OVER && safety < 50) {
            safety++
            controller2.onFrameTick(50L, currentDbBestScore = 0)
            controller2.hardDrop(currentDbBestScore = 0)
        }
        assertEquals(GamePhase.GAME_OVER, controller2.uiState.value.phase)
        assertTrue(controller2.isNewRecord.value)
        assertFalse("Saved game must be deleted on Game Over", saveRepo.hasSavedGame())

        // Attendi il salvataggio su Dispatchers.IO
        Thread.sleep(80)
        val recorded = dao.getAllSnapshot()
        assertEquals("Exactly 1 finished match must be recorded", 1, recorded.size)
        assertEquals(controller2.uiState.value.score, recorded.first().score)
        assertEquals(5, recorded.first().startLevel)
    }

    @Test
    fun `abandon without saving clears snapshot even after emergency background autosave`() = runTest {
        val dao = FakeMatchDao()
        val saveRepo = SavedGameRepository(tempFolder.root)
        val controller = GameSessionController(dao, saveRepo, TestScope(StandardTestDispatcher()))

        controller.startNewGame(startLevel = 2)
        repeat(10) { controller.onFrameTick(100L, currentDbBestScore = 0) }

        // Simula passaggio in background (anche dopo aver aperto il menu pausa!)
        controller.openPauseMenu()
        controller.onAppBackgrounded()
        assertTrue("Emergency autosave must write snapshot even when already paused", saveRepo.hasSavedGame())

        // L'utente rientra e sceglie "Abbandona senza salvare"
        controller.abandonWithoutSaving()
        assertFalse("Saved game must be completely removed", saveRepo.hasSavedGame())
        assertEquals(0, dao.getAllSnapshot().size)
    }

    @Test
    fun `corrupted saved_game json is handled gracefully without crash`() {
        val brokenFile = File(tempFolder.root, "saved_game.json")
        brokenFile.writeText("{ invalid_json: [1, 2, ")

        val saveRepo = SavedGameRepository(tempFolder.root)
        assertFalse(saveRepo.hasSavedGame())
        assertNull(saveRepo.loadSnapshot())
    }

    private class FakeMatchDao : MatchDao {
        private val list = MutableStateFlow<List<MatchEntity>>(emptyList())
        private var idSeq = 1L

        override suspend fun insert(match: MatchEntity): Long = synchronized(this) {
            val id = idSeq++
            list.value = list.value + match.copy(id = id)
            id
        }

        override fun observeAllByRecent(): Flow<List<MatchEntity>> = list
        override fun observeAllByScore(): Flow<List<MatchEntity>> = list
        override fun observeAllByDuration(): Flow<List<MatchEntity>> = list
        override fun observeBestScore(): Flow<Int?> = list.map { l -> l.maxOfOrNull { it.score } }
        override suspend fun getAllSnapshot(): List<MatchEntity> = list.value
        override suspend fun countBySignature(startedAt: Long, durationSeconds: Int, score: Int): Int =
            list.value.count {
                it.startedAtEpochMs == startedAt &&
                    it.durationSeconds == durationSeconds &&
                    it.score == score
            }
        override suspend fun deleteById(id: Long) {
            list.value = list.value.filterNot { it.id == id }
        }
    }
}

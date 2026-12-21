package com.tetris80.offline.ui.game

import com.tetris80.offline.data.db.MatchDao
import com.tetris80.offline.data.db.MatchEntity
import com.tetris80.offline.data.save.SavedGameRepository
import com.tetris80.offline.engine.EngineEvent
import com.tetris80.offline.engine.EngineUiState
import com.tetris80.offline.engine.GamePhase
import com.tetris80.offline.engine.TetrisEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Controller della sessione di gioco: coordina TetrisEngine, salvataggio atomico,
 * auto-save in background e registrazione nello storico SOLO a Game Over.
 */
class GameSessionController(
    private val matchDao: MatchDao,
    private val savedGameRepository: SavedGameRepository,
    private val scope: CoroutineScope
) {
    private val engine = TetrisEngine()
    private var gameOverRecorded = false
    private var sessionActive = false

    private val _uiState = MutableStateFlow(engine.currentUiState())
    val uiState: StateFlow<EngineUiState> = _uiState.asStateFlow()

    private val _showPauseMenu = MutableStateFlow(false)
    val showPauseMenu: StateFlow<Boolean> = _showPauseMenu.asStateFlow()

    private val _events = MutableSharedFlow<EngineEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<EngineEvent> = _events.asSharedFlow()

    private val _isNewRecord = MutableStateFlow(false)
    val isNewRecord: StateFlow<Boolean> = _isNewRecord.asStateFlow()

    fun startNewGame(startLevel: Int) {
        savedGameRepository.clearSavedGame()
        gameOverRecorded = false
        sessionActive = true
        _isNewRecord.value = false
        _showPauseMenu.value = false
        engine.startNewGame(startLevel = startLevel)
        _uiState.value = engine.currentUiState()
    }

    fun resumeSavedGame(): Boolean {
        val snapshot = savedGameRepository.loadSnapshot() ?: return false
        gameOverRecorded = false
        sessionActive = true
        _isNewRecord.value = false
        _showPauseMenu.value = false
        engine.restoreFromSnapshot(snapshot)
        _uiState.value = engine.currentUiState()
        return true
    }

    fun onFrameTick(deltaMs: Long, currentDbBestScore: Int) {
        val emitted = engine.tick(deltaMs)
        val state = engine.currentUiState()
        _uiState.value = state
        emitEvents(emitted)
        if (state.phase == GamePhase.GAME_OVER && !gameOverRecorded) {
            handleGameOver(state, currentDbBestScore)
        }
    }

    fun moveHorizontal(deltaCol: Int) {
        val event = engine.moveHorizontal(deltaCol)
        if (event != null) {
            _uiState.value = engine.currentUiState()
            _events.tryEmit(event)
        }
    }

    fun rotateClockwise() {
        val event = engine.rotateClockwise()
        if (event != null) {
            _uiState.value = engine.currentUiState()
            _events.tryEmit(event)
        }
    }

    fun setSoftDrop(active: Boolean) {
        engine.setSoftDrop(active)
    }

    fun setSoftDropSpeed(intensity: Float) {
        engine.setSoftDropSpeed(intensity)
    }

    fun holdPiece() {
        val event = engine.holdPiece()
        if (event != null) {
            _uiState.value = engine.currentUiState()
            _events.tryEmit(event)
        }
    }

    fun hardDrop(currentDbBestScore: Int) {
        val emitted = engine.hardDrop()
        val state = engine.currentUiState()
        _uiState.value = state
        emitEvents(emitted)
        if (state.phase == GamePhase.GAME_OVER && !gameOverRecorded) {
            handleGameOver(state, currentDbBestScore)
        }
    }

    fun openPauseMenu() {
        if (_uiState.value.phase == GamePhase.GAME_OVER) return
        engine.pause()
        _uiState.value = engine.currentUiState()
        _showPauseMenu.value = true
    }

    fun resumeFromPause() {
        _showPauseMenu.value = false
        engine.resume()
        _uiState.value = engine.currentUiState()
    }

    /**
     * Scelta menu pausa: abbandona salvando lo stato attuale (NON entra nello storico).
     */
    fun abandonAndSave() {
        engine.pause()
        val snapshot = engine.createSnapshot()
        if (snapshot != null) {
            savedGameRepository.saveSnapshot(snapshot)
        }
        sessionActive = false
        _showPauseMenu.value = false
        _uiState.value = engine.currentUiState()
    }

    /**
     * Scelta menu pausa: abbandona senza salvare (cancella eventuale stato salvato, NON entra nello storico).
     */
    fun abandonWithoutSaving() {
        engine.pause()
        sessionActive = false
        savedGameRepository.clearSavedGame()
        _showPauseMenu.value = false
        _uiState.value = engine.currentUiState()
    }

    /**
     * Auto-salvataggio d'emergenza quando l'app va in background / chiamata in arrivo,
     * anche se l'utente aveva già aperto il menu di pausa.
     */
    fun onAppBackgrounded() {
        val currentPhase = _uiState.value.phase
        if (sessionActive && currentPhase != GamePhase.GAME_OVER) {
            engine.pause()
            _showPauseMenu.value = true
            val snapshot = engine.createSnapshot()
            if (snapshot != null) {
                savedGameRepository.saveSnapshot(snapshot)
            }
            _uiState.value = engine.currentUiState()
        }
    }

    private fun handleGameOver(state: EngineUiState, currentDbBestScore: Int) {
        gameOverRecorded = true
        sessionActive = false
        _showPauseMenu.value = false
        _isNewRecord.value = state.score > 0 && state.score > currentDbBestScore
        savedGameRepository.clearSavedGame()

        val record = MatchEntity(
            startedAtEpochMs = state.startedAtEpochMs,
            durationSeconds = state.durationSeconds,
            score = state.score,
            startLevel = state.startLevel,
            reachedLevel = state.currentLevel,
            linesCleared = state.linesCleared,
            tetrisCount = state.tetrisCount
        )
        scope.launch(Dispatchers.IO) {
            matchDao.insert(record)
        }
    }

    private fun emitEvents(events: List<EngineEvent>) {
        for (event in events) {
            _events.tryEmit(event)
        }
    }
}

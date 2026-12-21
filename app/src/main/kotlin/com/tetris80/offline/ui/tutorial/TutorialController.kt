package com.tetris80.offline.ui.tutorial

import com.tetris80.offline.engine.Board
import com.tetris80.offline.engine.EngineEvent
import com.tetris80.offline.engine.EngineSnapshot
import com.tetris80.offline.engine.EngineUiState
import com.tetris80.offline.engine.GamePhase
import com.tetris80.offline.engine.TetrisEngine
import com.tetris80.offline.engine.TetrominoType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

enum class TutorialStep(val index: Int) {
    OVERVIEW_HUD(1),
    TRY_MOVE(2),
    TRY_ROTATE(3),
    TRY_SOFT_DROP(4),
    TRY_HOLD(5),
    TRY_HARD_DROP(6),
    TRY_SCORING(7),
    COMPLETED(7);

    companion object {
        const val TOTAL_PRACTICE_STEPS = 7
    }
}

enum class TutorialHighlight {
    HUD_OVERVIEW,
    GRID,
    HOLD_BOX,
    SCORE_BOX,
    NONE
}

data class TutorialUiState(
    val step: TutorialStep,
    val engineState: EngineUiState,
    val highlight: TutorialHighlight,
    val stepJustCompleted: Boolean = false
) {
    val isCompleted: Boolean get() = step == TutorialStep.COMPLETED
}

/**
 * Macchina a stati deterministica (pure Kotlin) per il tutorial interattivo.
 * Usa un TetrisEngine isolato (sandbox) così non interferisce mai con una partita reale in corso.
 */
class TutorialController(
    random: Random = Random(1989)
) {
    private val engine = TetrisEngine(random)
    private var softDropEngaged = false
    private var softDropStartRow = 0
    private var pendingAdvanceTimerMs = 0L
    private var nextPendingStep: TutorialStep? = null

    private val _events = MutableSharedFlow<EngineEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<EngineEvent> = _events.asSharedFlow()

    private val _uiState = MutableStateFlow(initStep(TutorialStep.OVERVIEW_HUD))
    val uiState: StateFlow<TutorialUiState> = _uiState.asStateFlow()

    fun restart() {
        pendingAdvanceTimerMs = 0L
        nextPendingStep = null
        softDropEngaged = false
        _uiState.value = initStep(TutorialStep.OVERVIEW_HUD)
    }

    fun skipToEnd() {
        pendingAdvanceTimerMs = 0L
        nextPendingStep = null
        softDropEngaged = false
        engine.setSoftDrop(false)
        _uiState.value = TutorialUiState(
            step = TutorialStep.COMPLETED,
            engineState = engine.currentUiState(),
            highlight = TutorialHighlight.NONE,
            stepJustCompleted = false
        )
    }

    fun onGridTap() {
        val current = _uiState.value
        if (current.isCompleted || nextPendingStep != null) return

        when (current.step) {
            TutorialStep.OVERVIEW_HUD -> {
                _events.tryEmit(EngineEvent.MOVED)
                _uiState.value = initStep(TutorialStep.TRY_MOVE)
            }
            TutorialStep.TRY_ROTATE -> {
                val ev = engine.rotateClockwise()
                if (ev != null) {
                    _events.tryEmit(ev)
                    scheduleAdvance(TutorialStep.TRY_SOFT_DROP)
                }
            }
            TutorialStep.TRY_MOVE,
            TutorialStep.TRY_SOFT_DROP,
            TutorialStep.TRY_HARD_DROP,
            TutorialStep.TRY_SCORING -> {
                // Consente comunque di ruotare se il giocatore tocca durante altri step
                val ev = engine.rotateClockwise()
                if (ev != null) {
                    _events.tryEmit(ev)
                    refreshState()
                }
            }
            TutorialStep.TRY_HOLD,
            TutorialStep.COMPLETED -> Unit
        }
    }

    fun onMoveHorizontal(deltaCol: Int) {
        val current = _uiState.value
        if (current.isCompleted || nextPendingStep != null) return
        if (current.step == TutorialStep.OVERVIEW_HUD || current.step == TutorialStep.TRY_HOLD) return

        val ev = engine.moveHorizontal(deltaCol)
        if (ev != null) {
            _events.tryEmit(ev)
            if (current.step == TutorialStep.TRY_MOVE) {
                scheduleAdvance(TutorialStep.TRY_ROTATE)
            } else {
                refreshState()
            }
        }
    }

    fun onSoftDropSpeed(intensity: Float) {
        val current = _uiState.value
        if (current.isCompleted || nextPendingStep != null) return
        if (current.step != TutorialStep.TRY_SOFT_DROP && current.step != TutorialStep.TRY_SCORING) return

        softDropEngaged = intensity > 0f
        engine.setSoftDropSpeed(intensity)
    }

    fun onSoftDropRelease() {
        softDropEngaged = false
        engine.setSoftDrop(false)
    }

    fun onHold() {
        val current = _uiState.value
        if (current.isCompleted || nextPendingStep != null) return
        if (current.step != TutorialStep.TRY_HOLD) return

        val ev = engine.holdPiece()
        if (ev != null) {
            _events.tryEmit(ev)
            scheduleAdvance(TutorialStep.TRY_HARD_DROP)
        }
    }

    fun onHardDrop() {
        val current = _uiState.value
        if (current.isCompleted || nextPendingStep != null) return
        if (current.step != TutorialStep.TRY_HARD_DROP && current.step != TutorialStep.TRY_SCORING) return

        val emitted = engine.hardDrop()
        emitted.forEach { _events.tryEmit(it) }
        softDropEngaged = false

        when (current.step) {
            TutorialStep.TRY_HARD_DROP -> {
                scheduleAdvance(TutorialStep.TRY_SCORING)
            }
            TutorialStep.TRY_SCORING -> {
                val st = engine.currentUiState()
                if (st.phase == GamePhase.LINE_CLEAR || st.linesCleared > 0) {
                    refreshState()
                } else {
                    // Se il giocatore ha spostato il pezzo fuori allineamento senza fare linea,
                    // ripristina subito il setup così può riprovare senza rimanere bloccato.
                    _uiState.value = initStep(TutorialStep.TRY_SCORING)
                }
            }
            else -> refreshState()
        }
    }

    fun onFrameTick(deltaMs: Long) {
        if (deltaMs <= 0L) return
        val current = _uiState.value
        if (current.isCompleted) return

        val pending = nextPendingStep
        if (pending != null) {
            pendingAdvanceTimerMs -= deltaMs
            if (pendingAdvanceTimerMs <= 0L) {
                nextPendingStep = null
                pendingAdvanceTimerMs = 0L
                _uiState.value = if (pending == TutorialStep.COMPLETED) {
                    TutorialUiState(
                        step = TutorialStep.COMPLETED,
                        engineState = engine.currentUiState(),
                        highlight = TutorialHighlight.NONE,
                        stepJustCompleted = false
                    )
                } else {
                    initStep(pending)
                }
            }
            return
        }

        val phase = engine.currentUiState().phase
        val shouldTickEngine = when {
            phase == GamePhase.LINE_CLEAR -> true
            current.step == TutorialStep.TRY_SOFT_DROP && softDropEngaged -> true
            current.step == TutorialStep.TRY_SCORING && (softDropEngaged || engine.currentUiState().isGrounded) -> true
            else -> false
        }
        if (!shouldTickEngine) return

        val emitted = engine.tick(deltaMs)
        emitted.forEach { _events.tryEmit(it) }
        val updated = engine.currentUiState()

        when (current.step) {
            TutorialStep.TRY_SOFT_DROP -> {
                val pieceRow = updated.activePiece?.row ?: softDropStartRow
                if (pieceRow >= softDropStartRow + 2) {
                    softDropEngaged = false
                    engine.setSoftDrop(false)
                    scheduleAdvance(TutorialStep.TRY_HOLD)
                } else {
                    refreshState()
                }
            }
            TutorialStep.TRY_SCORING -> {
                if (updated.linesCleared > 0 && updated.phase == GamePhase.RUNNING) {
                    softDropEngaged = false
                    engine.setSoftDrop(false)
                    scheduleAdvance(TutorialStep.COMPLETED, delayMs = 650L)
                } else if (emitted.contains(EngineEvent.LOCKED) && updated.phase != GamePhase.LINE_CLEAR && updated.linesCleared == 0) {
                    // Pezzo fissato senza completare una riga: ripristina lo step per riprovare
                    _uiState.value = initStep(TutorialStep.TRY_SCORING)
                } else {
                    refreshState()
                }
            }
            else -> refreshState()
        }
    }

    private fun scheduleAdvance(target: TutorialStep, delayMs: Long = STEP_FEEDBACK_DELAY_MS) {
        nextPendingStep = target
        pendingAdvanceTimerMs = delayMs
        _uiState.value = _uiState.value.copy(
            engineState = engine.currentUiState(),
            stepJustCompleted = true
        )
    }

    private fun refreshState() {
        _uiState.value = _uiState.value.copy(engineState = engine.currentUiState())
    }

    private fun initStep(step: TutorialStep): TutorialUiState {
        softDropEngaged = false
        val snapshot = when (step) {
            TutorialStep.OVERVIEW_HUD -> emptyBoardSnapshot(
                activeType = TetrominoType.T,
                col = 3,
                row = 6,
                rotation = 0,
                nextThree = listOf(TetrominoType.I, TetrominoType.L, TetrominoType.O)
            )
            TutorialStep.TRY_MOVE -> emptyBoardSnapshot(
                activeType = TetrominoType.T,
                col = 3,
                row = 6,
                rotation = 0,
                nextThree = listOf(TetrominoType.L, TetrominoType.I, TetrominoType.S)
            )
            TutorialStep.TRY_ROTATE -> emptyBoardSnapshot(
                activeType = TetrominoType.T,
                col = 3,
                row = 6,
                rotation = 0,
                nextThree = listOf(TetrominoType.J, TetrominoType.O, TetrominoType.Z)
            )
            TutorialStep.TRY_SOFT_DROP -> {
                softDropStartRow = 3
                emptyBoardSnapshot(
                    activeType = TetrominoType.L,
                    col = 3,
                    row = 3,
                    rotation = 0,
                    nextThree = listOf(TetrominoType.I, TetrominoType.T, TetrominoType.O)
                )
            }
            TutorialStep.TRY_HOLD -> emptyBoardSnapshot(
                activeType = TetrominoType.J,
                col = 3,
                row = 6,
                rotation = 0,
                nextThree = listOf(TetrominoType.I, TetrominoType.O, TetrominoType.T),
                heldPieceType = null,
                holdUsedThisTurn = false
            )
            TutorialStep.TRY_HARD_DROP -> emptyBoardSnapshot(
                activeType = TetrominoType.I,
                col = 3,
                row = 4,
                rotation = 0,
                nextThree = listOf(TetrominoType.O, TetrominoType.T, TetrominoType.S),
                heldPieceType = TetrominoType.J,
                holdUsedThisTurn = false
            )
            TutorialStep.TRY_SCORING -> {
                val board = Board()
                val colors = listOf(
                    TetrominoType.J.id,
                    TetrominoType.L.id,
                    TetrominoType.T.id,
                    TetrominoType.S.id
                )
                for (r in 18..21) {
                    val colorId = colors[r - 18]
                    for (c in 0..8) {
                        board.setCell(c, r, colorId)
                    }
                }
                EngineSnapshot(
                    startedAtEpochMs = 0L,
                    activeElapsedMs = 0L,
                    startLevel = 0,
                    currentLevel = 0,
                    score = 0,
                    linesCleared = 0,
                    tetrisCount = 0,
                    boardCells = board.toIntList(),
                    activePieceType = TetrominoType.I,
                    activeCol = 7, // rot 1 ha dx=2 -> colonna 9!
                    activeRow = 4,
                    activeRotation = 1,
                    nextThree = listOf(TetrominoType.O, TetrominoType.T, TetrominoType.Z),
                    heldPieceType = TetrominoType.J,
                    holdUsedThisTurn = false
                )
            }
            TutorialStep.COMPLETED -> emptyBoardSnapshot(
                activeType = TetrominoType.T,
                col = 3,
                row = 6,
                rotation = 0,
                nextThree = listOf(TetrominoType.I, TetrominoType.O, TetrominoType.L)
            )
        }

        engine.restoreFromSnapshot(snapshot)
        val highlight = when (step) {
            TutorialStep.OVERVIEW_HUD -> TutorialHighlight.HUD_OVERVIEW
            TutorialStep.TRY_HOLD -> TutorialHighlight.HOLD_BOX
            TutorialStep.TRY_SCORING -> TutorialHighlight.SCORE_BOX
            TutorialStep.COMPLETED -> TutorialHighlight.NONE
            else -> TutorialHighlight.GRID
        }
        return TutorialUiState(
            step = step,
            engineState = engine.currentUiState(),
            highlight = highlight,
            stepJustCompleted = false
        )
    }

    private fun emptyBoardSnapshot(
        activeType: TetrominoType,
        col: Int,
        row: Int,
        rotation: Int,
        nextThree: List<TetrominoType>,
        heldPieceType: TetrominoType? = null,
        holdUsedThisTurn: Boolean = false
    ): EngineSnapshot = EngineSnapshot(
        startedAtEpochMs = 0L,
        activeElapsedMs = 0L,
        startLevel = 0,
        currentLevel = 0,
        score = 0,
        linesCleared = 0,
        tetrisCount = 0,
        boardCells = Board().toIntList(),
        activePieceType = activeType,
        activeCol = col,
        activeRow = row,
        activeRotation = rotation,
        nextThree = nextThree,
        heldPieceType = heldPieceType,
        holdUsedThisTurn = holdUsedThisTurn
    )

    companion object {
        const val STEP_FEEDBACK_DELAY_MS = 420L
    }
}

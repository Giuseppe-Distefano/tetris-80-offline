package com.tetris80.offline

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.lifecycleScope
import com.tetris80.offline.data.backup.HistoryBackupManager
import com.tetris80.offline.data.db.TetrisDatabase
import com.tetris80.offline.data.save.SavedGameRepository
import com.tetris80.offline.data.settings.SettingsRepository
import com.tetris80.offline.data.settings.UserSettings
import com.tetris80.offline.ui.game.GameScreen
import com.tetris80.offline.ui.game.GameSessionController
import com.tetris80.offline.ui.history.HistoryScreen
import com.tetris80.offline.ui.home.HomeScreen
import com.tetris80.offline.ui.theme.TetrisTheme
import com.tetris80.offline.ui.util.HapticController
import kotlinx.coroutines.launch

private enum class AppDestination {
    HOME,
    GAME,
    HISTORY
}

class MainActivity : ComponentActivity() {

    private lateinit var gameController: GameSessionController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = TetrisDatabase.getInstance(applicationContext)
        val matchDao = db.matchDao()
        val savedGameRepository = SavedGameRepository(filesDir)
        val settingsRepository = SettingsRepository(applicationContext)
        val backupManager = HistoryBackupManager(matchDao)
        val hapticController = HapticController(applicationContext)

        gameController = GameSessionController(
            matchDao = matchDao,
            savedGameRepository = savedGameRepository,
            scope = lifecycleScope
        )

        // Auto-salvataggio di sicurezza quando l'app passa in background
        lifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_STOP) {
                    gameController.onAppBackgrounded()
                }
            }
        )

        setContent {
            TetrisTheme {
                var destination by remember { mutableStateOf(AppDestination.HOME) }
                val bestScoreNullable by matchDao.observeBestScore().collectAsState(initial = 0)
                val bestScore = bestScoreNullable ?: 0
                val savedSummary by savedGameRepository.savedSummary.collectAsState()
                val settings by settingsRepository.settingsFlow.collectAsState(initial = UserSettings())
                val uiScope = rememberCoroutineScope()

                when (destination) {
                    AppDestination.HOME -> {
                        HomeScreen(
                            bestScore = bestScore,
                            savedSummary = savedSummary,
                            settings = settings,
                            onStartLevelChange = { lvl ->
                                uiScope.launch { settingsRepository.setLastStartLevel(lvl) }
                            },
                            onStartNewGame = { lvl ->
                                gameController.startNewGame(lvl)
                                destination = AppDestination.GAME
                            },
                            onResumeSavedGame = {
                                if (gameController.resumeSavedGame()) {
                                    destination = AppDestination.GAME
                                } else {
                                    gameController.startNewGame(settings.lastStartLevel)
                                    destination = AppDestination.GAME
                                }
                            },
                            onOpenHistory = {
                                destination = AppDestination.HISTORY
                            },
                            onToggleHaptics = { enabled ->
                                uiScope.launch { settingsRepository.setHapticsEnabled(enabled) }
                            },
                            onToggleGhost = { enabled ->
                                uiScope.launch { settingsRepository.setGhostPieceEnabled(enabled) }
                            },
                            onToggleHardDrop = { enabled ->
                                uiScope.launch { settingsRepository.setHardDropEnabled(enabled) }
                            }
                        )
                    }

                    AppDestination.GAME -> {
                        GameScreen(
                            controller = gameController,
                            dbBestScore = bestScore,
                            settings = settings,
                            hapticController = hapticController,
                            onToggleHaptics = { enabled ->
                                uiScope.launch { settingsRepository.setHapticsEnabled(enabled) }
                            },
                            onToggleGhost = { enabled ->
                                uiScope.launch { settingsRepository.setGhostPieceEnabled(enabled) }
                            },
                            onToggleHardDrop = { enabled ->
                                uiScope.launch { settingsRepository.setHardDropEnabled(enabled) }
                            },
                            onExitToHome = {
                                savedGameRepository.refresh()
                                destination = AppDestination.HOME
                            },
                            onPlayAgain = { startLevel ->
                                gameController.startNewGame(startLevel)
                            }
                        )
                    }

                    AppDestination.HISTORY -> {
                        HistoryScreen(
                            matchDao = matchDao,
                            backupManager = backupManager,
                            onBack = { destination = AppDestination.HOME }
                        )
                    }
                }
            }
        }
    }
}

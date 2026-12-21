package com.tetris80.offline

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.lifecycleScope
import com.tetris80.offline.data.backup.HistoryBackupManager
import com.tetris80.offline.data.db.TetrisDatabase
import com.tetris80.offline.data.save.SavedGameRepository
import com.tetris80.offline.data.settings.SettingsRepository
import com.tetris80.offline.ui.game.GameScreen
import com.tetris80.offline.ui.game.GameSessionController
import com.tetris80.offline.ui.history.HistoryScreen
import com.tetris80.offline.ui.home.HomeScreen
import com.tetris80.offline.ui.i18n.LocalAppStrings
import com.tetris80.offline.ui.i18n.stringsFor
import com.tetris80.offline.ui.learning.LearningScreen
import com.tetris80.offline.ui.settings.SettingsScreen
import com.tetris80.offline.ui.theme.TetrisColors
import com.tetris80.offline.ui.theme.TetrisTheme
import com.tetris80.offline.ui.tutorial.TutorialScreen
import com.tetris80.offline.ui.util.HapticController
import kotlinx.coroutines.launch

private enum class AppDestination {
    HOME,
    GAME,
    HISTORY,
    SETTINGS,
    TUTORIAL,
    LEARNING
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
                var tutorialReturnDestination by remember { mutableStateOf(AppDestination.HOME) }
                var firstInstallCheckDone by remember { mutableStateOf(false) }
                val bestScoreNullable by matchDao.observeBestScore().collectAsState(initial = 0)
                val bestScore = bestScoreNullable ?: 0
                val savedSummary by savedGameRepository.savedSummary.collectAsState()
                val settingsNullable by settingsRepository.settingsFlow.collectAsState(initial = null)
                val uiScope = rememberCoroutineScope()

                val settings = settingsNullable
                if (settings == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(TetrisColors.Background)
                    )
                    return@TetrisTheme
                }

                // Mostra automaticamente il tutorial alla prima installazione
                LaunchedEffect(settings.tutorialCompleted) {
                    if (!firstInstallCheckDone) {
                        firstInstallCheckDone = true
                        if (!settings.tutorialCompleted) {
                            tutorialReturnDestination = AppDestination.HOME
                            destination = AppDestination.TUTORIAL
                        }
                    }
                }

                val appStrings = remember(settings.languageCode) {
                    stringsFor(settings.selectedLanguage)
                }

                CompositionLocalProvider(LocalAppStrings provides appStrings) {
                    when (destination) {
                        AppDestination.HOME -> {
                            HomeScreen(
                                bestScore = bestScore,
                                savedSummary = savedSummary,
                                settings = settings,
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
                                onOpenSettings = {
                                    destination = AppDestination.SETTINGS
                                },
                                onOpenTutorial = {
                                    tutorialReturnDestination = AppDestination.HOME
                                    destination = AppDestination.TUTORIAL
                                },
                                onOpenLearning = {
                                    destination = AppDestination.LEARNING
                                }
                            )
                        }

                        AppDestination.SETTINGS -> {
                            SettingsScreen(
                                settings = settings,
                                onLanguageChange = { lang ->
                                    uiScope.launch { settingsRepository.setLanguageCode(lang.code) }
                                },
                                onStartLevelChange = { lvl ->
                                    uiScope.launch { settingsRepository.setLastStartLevel(lvl) }
                                },
                                onToggleHaptics = { enabled ->
                                    uiScope.launch { settingsRepository.setHapticsEnabled(enabled) }
                                },
                                onToggleGhost = { enabled ->
                                    uiScope.launch { settingsRepository.setGhostPieceEnabled(enabled) }
                                },
                                onToggleHardDrop = { enabled ->
                                    uiScope.launch { settingsRepository.setHardDropEnabled(enabled) }
                                },
                                onBack = { destination = AppDestination.HOME }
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
                                onOpenTutorial = {
                                    tutorialReturnDestination = AppDestination.GAME
                                    destination = AppDestination.TUTORIAL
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

                        AppDestination.TUTORIAL -> {
                            TutorialScreen(
                                hapticsEnabled = settings.hapticsEnabled,
                                hapticController = hapticController,
                                onTutorialCompleted = {
                                    uiScope.launch { settingsRepository.setTutorialCompleted(true) }
                                },
                                onFinish = {
                                    uiScope.launch { settingsRepository.setTutorialCompleted(true) }
                                    destination = tutorialReturnDestination
                                }
                            )
                        }

                        AppDestination.LEARNING -> {
                            LearningScreen(
                                selectedLanguage = settings.selectedLanguage,
                                onBack = { destination = AppDestination.HOME }
                            )
                        }
                    }
                }
            }
        }
    }
}

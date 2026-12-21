package com.tetris80.offline.ui.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tetris80.offline.data.settings.UserSettings
import com.tetris80.offline.engine.Board
import com.tetris80.offline.engine.GamePhase
import com.tetris80.offline.ui.i18n.LocalAppStrings
import com.tetris80.offline.ui.theme.Formatters
import com.tetris80.offline.ui.theme.TetrisColors
import com.tetris80.offline.ui.util.HapticController
import kotlin.math.abs
import kotlin.math.hypot

@Composable
fun GameScreen(
    controller: GameSessionController,
    dbBestScore: Int,
    settings: UserSettings,
    hapticController: HapticController,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleGhost: (Boolean) -> Unit,
    onToggleHardDrop: (Boolean) -> Unit,
    onOpenTutorial: () -> Unit,
    onExitToHome: () -> Unit,
    onPlayAgain: (Int) -> Unit
) {
    val state by controller.uiState.collectAsState()
    val showPause by controller.showPauseMenu.collectAsState()
    val isNewRecord by controller.isNewRecord.collectAsState()
    val strings = LocalAppStrings.current

    val currentDbBest by rememberUpdatedState(dbBestScore)
    val currentSettings by rememberUpdatedState(settings)
    val displayedBest = maxOf(dbBestScore, state.score)

    // Tasto indietro fisico Android -> apre menu pausa
    BackHandler(enabled = state.phase != GamePhase.GAME_OVER) {
        if (showPause) {
            controller.resumeFromPause()
        } else {
            controller.openPauseMenu()
        }
    }

    // Collega gli eventi del motore al feedback aptico
    LaunchedEffect(controller) {
        controller.events.collect { event ->
            hapticController.onEvent(event, currentSettings.hapticsEnabled)
        }
    }

    // Game Loop a 60/120 Hz sincronizzato col VSync Android
    LaunchedEffect(state.phase) {
        if (state.phase == GamePhase.RUNNING || state.phase == GamePhase.LINE_CLEAR) {
            var lastNanos = withFrameNanos { it }
            while (true) {
                val nowNanos = withFrameNanos { it }
                val deltaMs = (nowNanos - lastNanos) / 1_000_000L
                lastNanos = nowNanos
                if (deltaMs > 0L) {
                    controller.onFrameTick(deltaMs, currentDbBest)
                }
            }
        }
    }

    var gridWidthPx by remember { mutableFloatStateOf(300f) }
    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TetrisColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ============================================================
            // COLONNA SINISTRA (~29%): HOLD + PROSSIMI 3 + STATO + PUNTEGGIO
            // ============================================================
            Column(
                modifier = Modifier
                    .weight(0.29f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Card Hold (toccabile per mettere in memoria / scambiare il blocco corrente)
                    val holdAvailable = state.phase == GamePhase.RUNNING && !state.holdUsedThisTurn
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(TetrisColors.Surface)
                            .border(
                                width = 1.dp,
                                color = if (holdAvailable) {
                                    TetrisColors.AccentCyan.copy(alpha = 0.55f)
                                } else {
                                    TetrisColors.Border
                                },
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable(enabled = holdAvailable) {
                                controller.holdPiece()
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = strings.hudHold,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (holdAvailable) TetrisColors.AccentCyan else TetrisColors.TextSecondary
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .alpha(if (state.holdUsedThisTurn) 0.45f else 1f),
                            contentAlignment = Alignment.Center
                        ) {
                            val held = state.heldPiece
                            if (held != null) {
                                MiniTetrominoPreview(
                                    type = held,
                                    boxSize = 34.dp
                                )
                            } else {
                                Text(
                                    text = "—",
                                    color = TetrisColors.TextSecondary.copy(alpha = 0.5f),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    // Card Prossimi 3 Blocchi
                    HudCard(title = strings.hudNext) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            state.nextThree.forEachIndexed { idx, pieceType ->
                                MiniTetrominoPreview(
                                    type = pieceType,
                                    boxSize = if (idx == 0) 34.dp else 28.dp
                                )
                                if (idx < state.nextThree.lastIndex) {
                                    HorizontalDivider(
                                        color = TetrisColors.Border.copy(alpha = 0.5f),
                                        thickness = 0.5.dp
                                    )
                                }
                            }
                        }
                    }

                    // Card Livello, Linee e Timer Effettivo
                    HudCard(title = strings.hudStatus) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            HudMiniStat(label = strings.hudLevelShort, value = state.currentLevel.toString())
                            HudMiniStat(label = strings.hudLinesShort, value = state.linesCleared.toString())
                            HudMiniStat(
                                label = strings.hudTimeShort,
                                value = Formatters.compactTimer(state.durationSeconds, strings.locale)
                            )
                        }
                    }
                }

                // In basso a sinistra: Punteggio Attuale e Miglior Risultato di sempre
                HudCard(title = strings.hudScore) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = Formatters.score(state.score, strings.locale),
                            color = TetrisColors.AccentCyan,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            maxLines = 1
                        )
                        HorizontalDivider(color = TetrisColors.Border, thickness = 1.dp)
                        Column {
                            Text(
                                text = strings.hudBest,
                                style = MaterialTheme.typography.labelSmall,
                                color = TetrisColors.AccentGold
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = Formatters.score(displayedBest, strings.locale),
                                color = TetrisColors.TextPrimary,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // ============================================================
            // AREA DESTRA (~69%): PAUSA IN ALTO A DESTRA + GRIGLIA 10x20
            // ============================================================
            Column(
                modifier = Modifier
                    .weight(0.71f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.End
            ) {
                // Pulsanti Tutorial (?) e Pausa in alto a destra
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            controller.openPauseMenu()
                            onOpenTutorial()
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(TetrisColors.SurfaceElevated)
                            .border(1.dp, TetrisColors.Border, RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = strings.tutorialIconDesc,
                            tint = TetrisColors.AccentCyan
                        )
                    }
                    IconButton(
                        onClick = { controller.openPauseMenu() },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(TetrisColors.SurfaceElevated)
                            .border(1.dp, TetrisColors.Border, RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pause,
                            contentDescription = strings.pauseContentDesc,
                            tint = TetrisColors.TextPrimary
                        )
                    }
                }

                // Griglia di gioco 10x20 sulla destra con gestione gesture touch completa
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .onSizeChanged { size ->
                            if (size.width > 0) gridWidthPx = size.width.toFloat()
                        }
                        .pointerInput(Unit) {
                            val densityScale = density.density.coerceAtLeast(1f)
                            val touchSlopPx = with(density) { 12.dp.toPx() }
                            val quickFlickVelocityPxPerSec =
                                TouchGestureClassifier.QUICK_FLICK_HORIZONTAL_DP * densityScale

                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val downTimeMs = down.uptimeMillis
                                val startPos = down.position
                                var lastPos = startPos
                                var residualDx = 0f
                                var axis = GestureAxis.UNDECIDED
                                var movedHorizontally = false
                                var softDropStarted = false
                                var hardDropFired = false

                                val stepPx = (gridWidthPx / Board.WIDTH).coerceAtLeast(
                                    with(density) { 22.dp.toPx() }
                                )

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                        ?: break

                                    val nowMs = change.uptimeMillis
                                    val delta = change.position - lastPos

                                    if (!change.pressed) {
                                        val elapsedMs = (nowMs - downTimeMs).coerceAtLeast(1L)
                                        val totalDx = change.position.x - startPos.x
                                        val totalDy = change.position.y - startPos.y
                                        val totalDist = hypot(totalDx, totalDy)

                                        if (softDropStarted) {
                                            controller.setSoftDrop(false)
                                        }

                                        val horizontalVelocity = (totalDx / elapsedMs) * 1000f

                                        when {
                                            // 1. Tap rapido sulla griglia -> Rotazione oraria
                                            axis == GestureAxis.UNDECIDED &&
                                                !movedHorizontally &&
                                                !softDropStarted &&
                                                !hardDropFired &&
                                                elapsedMs <= 240L &&
                                                totalDist < touchSlopPx -> {
                                                controller.rotateClockwise()
                                            }

                                            // 2. Micro-flick orizzontale rapido (< 1 cella ma deciso)
                                            axis == GestureAxis.UNDECIDED &&
                                                !movedHorizontally &&
                                                !softDropStarted &&
                                                !hardDropFired &&
                                                abs(totalDx) > touchSlopPx &&
                                                abs(totalDx) > abs(totalDy) * 1.2f &&
                                                abs(horizontalVelocity) >= quickFlickVelocityPxPerSec -> {
                                                controller.moveHorizontal(if (totalDx > 0f) 1 else -1)
                                            }
                                        }
                                        break
                                    }

                                    lastPos = change.position
                                    val totalDx = change.position.x - startPos.x
                                    val totalDy = change.position.y - startPos.y

                                    // Swipe verso l'alto -> Hard Drop immediato (se abilitato nelle impostazioni)
                                    if (axis == GestureAxis.UNDECIDED &&
                                        TouchGestureClassifier.isVerticalUpIntent(totalDx, totalDy, stepPx)
                                    ) {
                                        if (TouchGestureClassifier.shouldTriggerHardDropBySwipeUp(
                                                hardDropEnabled = currentSettings.hardDropEnabled,
                                                axis = axis,
                                                movedHorizontally = movedHorizontally,
                                                totalDx = totalDx,
                                                totalDy = totalDy,
                                                stepPx = stepPx
                                            )
                                        ) {
                                            hardDropFired = true
                                            controller.hardDrop(currentDbBest)
                                        }
                                        axis = GestureAxis.VERTICAL_UP
                                        change.consume()
                                        continue
                                    }

                                    if (axis == GestureAxis.VERTICAL_UP) {
                                        change.consume()
                                        continue
                                    }

                                    // Blocca l'asse in discesa verticale per il Soft Drop a velocità variabile
                                    if (axis == GestureAxis.UNDECIDED &&
                                        TouchGestureClassifier.isVerticalDownIntent(totalDx, totalDy, stepPx)
                                    ) {
                                        axis = GestureAxis.VERTICAL_DOWN
                                        residualDx = 0f
                                    }

                                    if (axis == GestureAxis.VERTICAL_DOWN) {
                                        // Swipe verso il basso -> Soft Drop progressivo (velocità proporzionale allo spostamento)
                                        val intensity = TouchGestureClassifier.computeSoftDropIntensity(totalDy, stepPx)
                                        if (intensity > 0f) {
                                            softDropStarted = true
                                            controller.setSoftDropSpeed(intensity)
                                        } else if (softDropStarted) {
                                            softDropStarted = false
                                            controller.setSoftDrop(false)
                                        }

                                        // Consente anche lo spostamento orizzontale senza staccare il dito
                                        // (es. per incastrare il blocco a fine corsa durante il lock delay)
                                        if (TouchGestureClassifier.shouldAccumulateHorizontalDuringSoftDrop(delta.x, delta.y)) {
                                            residualDx += delta.x
                                            while (residualDx >= stepPx) {
                                                residualDx -= stepPx
                                                movedHorizontally = true
                                                controller.moveHorizontal(1)
                                            }
                                            while (residualDx <= -stepPx) {
                                                residualDx += stepPx
                                                movedHorizontally = true
                                                controller.moveHorizontal(-1)
                                            }
                                        }
                                        change.consume()
                                        continue
                                    }

                                    // Trascinamento orizzontale continuo cella per cella
                                    if (abs(delta.x) > 0f) {
                                        residualDx += delta.x
                                        while (residualDx >= stepPx) {
                                            residualDx -= stepPx
                                            axis = GestureAxis.HORIZONTAL
                                            movedHorizontally = true
                                            controller.moveHorizontal(1)
                                        }
                                        while (residualDx <= -stepPx) {
                                            residualDx += stepPx
                                            axis = GestureAxis.HORIZONTAL
                                            movedHorizontally = true
                                            controller.moveHorizontal(-1)
                                        }
                                        change.consume()
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.CenterEnd
                ) {
                    BoardCanvas(
                        state = state,
                        ghostEnabled = settings.ghostPieceEnabled,
                        modifier = Modifier.onSizeChanged { size ->
                            if (size.width > 0) gridWidthPx = size.width.toFloat()
                        }
                    )
                }
            }
        }

        // ============================================================
        // OVERLAY MENU PAUSA (3 scelte richieste + toggle rapidi)
        // ============================================================
        if (showPause && state.phase != GamePhase.GAME_OVER) {
            PauseOverlay(
                settings = settings,
                onToggleHaptics = onToggleHaptics,
                onToggleGhost = onToggleGhost,
                onToggleHardDrop = onToggleHardDrop,
                onResume = { controller.resumeFromPause() },
                onAbandonAndSave = {
                    controller.abandonAndSave()
                    onExitToHome()
                },
                onAbandonWithoutSaving = {
                    controller.abandonWithoutSaving()
                    onExitToHome()
                }
            )
        }

        // ============================================================
        // OVERLAY GAME OVER (partita registrata nello storico)
        // ============================================================
        if (state.phase == GamePhase.GAME_OVER) {
            GameOverOverlay(
                score = state.score,
                bestScore = displayedBest,
                isNewRecord = isNewRecord,
                startLevel = state.startLevel,
                reachedLevel = state.currentLevel,
                linesCleared = state.linesCleared,
                tetrisCount = state.tetrisCount,
                durationSeconds = state.durationSeconds,
                onPlayAgain = { onPlayAgain(state.startLevel) },
                onExitToHome = onExitToHome
            )
        }
    }
}

@Composable
private fun HudCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(TetrisColors.Surface)
            .border(1.dp, TetrisColors.Border, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = TetrisColors.TextSecondary
        )
        Spacer(Modifier.height(6.dp))
        content()
    }
}

@Composable
private fun HudMiniStat(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TetrisColors.TextSecondary,
            fontSize = 10.sp
        )
        Text(
            text = value,
            color = TetrisColors.TextPrimary,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun PauseOverlay(
    settings: UserSettings,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleGhost: (Boolean) -> Unit,
    onToggleHardDrop: (Boolean) -> Unit,
    onResume: () -> Unit,
    onAbandonAndSave: () -> Unit,
    onAbandonWithoutSaving: () -> Unit
) {
    val strings = LocalAppStrings.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(20.dp))
                .background(TetrisColors.Surface)
                .border(1.dp, TetrisColors.Border, RoundedCornerShape(20.dp))
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = strings.pauseTitle,
                style = MaterialTheme.typography.headlineLarge,
                color = TetrisColors.TextPrimary,
                fontSize = 24.sp
            )

            Button(
                onClick = onResume,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.resumeGame, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onAbandonAndSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, tint = TetrisColors.AccentCyan)
                Spacer(Modifier.width(8.dp))
                Text(strings.abandonAndSave, color = TetrisColors.TextPrimary)
            }

            OutlinedButton(
                onClick = onAbandonWithoutSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TetrisColors.AccentDanger)
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.abandonWithoutSaving)
            }

            HorizontalDivider(color = TetrisColors.Border, modifier = Modifier.padding(vertical = 4.dp))

            CompactToggleRow(strings.pauseHapticsToggle, settings.hapticsEnabled, onToggleHaptics)
            CompactToggleRow(strings.pauseGhostToggle, settings.ghostPieceEnabled, onToggleGhost)
            CompactToggleRow(strings.pauseHardDropToggle, settings.hardDropEnabled, onToggleHardDrop)
        }
    }
}

@Composable
private fun CompactToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = TetrisColors.TextSecondary, fontSize = 13.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = TetrisColors.Background)
        )
    }
}

@Composable
private fun GameOverOverlay(
    score: Int,
    bestScore: Int,
    isNewRecord: Boolean,
    startLevel: Int,
    reachedLevel: Int,
    linesCleared: Int,
    tetrisCount: Int,
    durationSeconds: Int,
    onPlayAgain: () -> Unit,
    onExitToHome: () -> Unit
) {
    val strings = LocalAppStrings.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.82f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(20.dp))
                .background(TetrisColors.Surface)
                .border(
                    width = 1.5.dp,
                    color = if (isNewRecord) TetrisColors.AccentGold else TetrisColors.Border,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = strings.gameOverTitle,
                style = MaterialTheme.typography.headlineLarge,
                color = TetrisColors.AccentDanger,
                fontSize = 26.sp
            )

            if (isNewRecord) {
                Text(
                    text = strings.newPersonalRecord,
                    color = TetrisColors.AccentGold,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            Text(
                text = Formatters.score(score, strings.locale),
                color = TetrisColors.AccentCyan,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 36.sp,
                textAlign = TextAlign.Center
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(TetrisColors.SurfaceElevated)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HudMiniStat(strings.hudBest, Formatters.score(bestScore, strings.locale))
                HudMiniStat(strings.effectiveTimeLabel, Formatters.duration(durationSeconds, strings.locale))
                HudMiniStat(strings.levelLabel, "$startLevel → $reachedLevel")
                HudMiniStat(strings.linesLabel, linesCleared.toString())
                HudMiniStat(strings.tetrisLabel, tetrisCount.toString())
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = onPlayAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(strings.playAgain, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onExitToHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(strings.backToMenu, color = TetrisColors.TextPrimary)
            }
        }
    }
}

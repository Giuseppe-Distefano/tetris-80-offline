package com.tetris80.offline.ui.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
    onExitToHome: () -> Unit,
    onPlayAgain: (Int) -> Unit
) {
    val state by controller.uiState.collectAsState()
    val showPause by controller.showPauseMenu.collectAsState()
    val isNewRecord by controller.isNewRecord.collectAsState()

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
            // COLONNA SINISTRA (~30%): PROSSIMI 3 + LIVELLO/LINEE + SCORE/BEST
            // ============================================================
            Column(
                modifier = Modifier
                    .weight(0.29f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Card Prossimi 3 Blocchi
                    HudCard(title = "PROSSIMI") {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            state.nextThree.forEachIndexed { idx, pieceType ->
                                MiniTetrominoPreview(
                                    type = pieceType,
                                    boxSize = if (idx == 0) 42.dp else 34.dp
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
                    HudCard(title = "STATO") {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            HudMiniStat(label = "LIV", value = state.currentLevel.toString())
                            HudMiniStat(label = "LINEE", value = state.linesCleared.toString())
                            HudMiniStat(
                                label = "TEMPO",
                                value = Formatters.compactTimer(state.durationSeconds)
                            )
                        }
                    }
                }

                // In basso a sinistra: Punteggio Attuale e Miglior Risultato di sempre
                HudCard(title = "PUNTEGGIO") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = Formatters.score(state.score),
                            color = TetrisColors.AccentCyan,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            maxLines = 1
                        )
                        HorizontalDivider(color = TetrisColors.Border, thickness = 1.dp)
                        Column {
                            Text(
                                text = "RECORD",
                                style = MaterialTheme.typography.labelSmall,
                                color = TetrisColors.AccentGold
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = Formatters.score(displayedBest),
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
                // Pulsante Pausa in alto a destra
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
                            contentDescription = "Pausa",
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
                                var lastTimeMs = downTimeMs
                                var residualDx = 0f
                                var axis = GestureAxis.UNDECIDED
                                var movedHorizontally = false
                                var rotatedBySwipeUp = false
                                var softDropStarted = false
                                var hardDropFired = false
                                var peakDownVelocityPxPerSec = 0f

                                val stepPx = (gridWidthPx / Board.WIDTH).coerceAtLeast(
                                    with(density) { 22.dp.toPx() }
                                )

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                        ?: break

                                    val nowMs = change.uptimeMillis
                                    val frameDtMs = (nowMs - lastTimeMs).coerceAtLeast(1L)
                                    val delta = change.position - lastPos
                                    if (delta.y > 0f && frameDtMs >= 4L) {
                                        val sampleVel = (delta.y / frameDtMs) * 1000f
                                        if (sampleVel > peakDownVelocityPxPerSec) {
                                            peakDownVelocityPxPerSec = sampleVel
                                        }
                                    }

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
                                            // 1. Hard Drop opzionale su flick rapido verso il basso (se non già scattato)
                                            !hardDropFired && TouchGestureClassifier.shouldTriggerHardDropOnRelease(
                                                hardDropEnabled = currentSettings.hardDropEnabled,
                                                axis = axis,
                                                movedHorizontally = movedHorizontally,
                                                rotatedBySwipeUp = rotatedBySwipeUp,
                                                totalDx = totalDx,
                                                totalDy = totalDy,
                                                elapsedMs = elapsedMs,
                                                peakDownVelocityPxPerSec = peakDownVelocityPxPerSec,
                                                stepPx = stepPx,
                                                density = densityScale
                                            ) -> {
                                                controller.hardDrop(currentDbBest)
                                            }

                                            // 2. Tap rapido sulla griglia -> Rotazione oraria
                                            axis == GestureAxis.UNDECIDED &&
                                                !movedHorizontally &&
                                                !rotatedBySwipeUp &&
                                                !softDropStarted &&
                                                elapsedMs <= 240L &&
                                                totalDist < touchSlopPx -> {
                                                controller.rotateClockwise()
                                            }

                                            // 3. Micro-flick orizzontale rapido (< 1 cella ma deciso)
                                            axis != GestureAxis.VERTICAL_DOWN &&
                                                !movedHorizontally &&
                                                !rotatedBySwipeUp &&
                                                !softDropStarted &&
                                                abs(totalDx) > touchSlopPx &&
                                                abs(totalDx) > abs(totalDy) * 1.2f &&
                                                abs(horizontalVelocity) >= quickFlickVelocityPxPerSec -> {
                                                controller.moveHorizontal(if (totalDx > 0f) 1 else -1)
                                            }
                                        }
                                        break
                                    }

                                    lastPos = change.position
                                    lastTimeMs = nowMs
                                    val elapsedSoFarMs = nowMs - downTimeMs
                                    val totalDx = change.position.x - startPos.x
                                    val totalDy = change.position.y - startPos.y

                                    // Swipe verso l'alto -> Rotazione oraria immediata
                                    if (axis == GestureAxis.UNDECIDED &&
                                        TouchGestureClassifier.isVerticalUpIntent(totalDx, totalDy, stepPx)
                                    ) {
                                        axis = GestureAxis.VERTICAL_UP
                                        rotatedBySwipeUp = true
                                        controller.rotateClockwise()
                                        change.consume()
                                        continue
                                    }

                                    // Blocca l'asse in discesa verticale per impedire derive laterali durante lo swipe giù
                                    if (axis == GestureAxis.UNDECIDED &&
                                        TouchGestureClassifier.isVerticalDownIntent(totalDx, totalDy, stepPx)
                                    ) {
                                        axis = GestureAxis.VERTICAL_DOWN
                                    }

                                    if (axis == GestureAxis.VERTICAL_DOWN) {
                                        if (hardDropFired) {
                                            change.consume()
                                            continue
                                        }
                                        // Swipe deciso e ampio verso il basso -> piazza subito il blocco (Hard Drop)
                                        if (TouchGestureClassifier.shouldTriggerImmediateHardDrop(
                                                hardDropEnabled = currentSettings.hardDropEnabled,
                                                axis = axis,
                                                movedHorizontally = movedHorizontally,
                                                rotatedBySwipeUp = rotatedBySwipeUp,
                                                totalDx = totalDx,
                                                totalDy = totalDy,
                                                elapsedMs = elapsedSoFarMs,
                                                peakDownVelocityPxPerSec = peakDownVelocityPxPerSec,
                                                stepPx = stepPx,
                                                density = densityScale
                                            )
                                        ) {
                                            if (softDropStarted) {
                                                softDropStarted = false
                                                controller.setSoftDrop(false)
                                            }
                                            hardDropFired = true
                                            controller.hardDrop(currentDbBest)
                                            change.consume()
                                            continue
                                        }
                                        // Swipe leggero verso il basso -> accelera la caduta (Soft Drop) finché tieni il dito
                                        val canEngageSoftDrop = !currentSettings.hardDropEnabled ||
                                            elapsedSoFarMs >= TouchGestureClassifier.SOFT_DROP_HOLD_DELAY_MS
                                        if (!softDropStarted && canEngageSoftDrop) {
                                            softDropStarted = true
                                            controller.setSoftDrop(true)
                                        } else if (softDropStarted && delta.y < -stepPx * 0.45f) {
                                            softDropStarted = false
                                            controller.setSoftDrop(false)
                                        }
                                        change.consume()
                                        continue
                                    }

                                    // Trascinamento orizzontale continuo cella per cella
                                    if (axis != GestureAxis.VERTICAL_UP && abs(delta.x) > 0f) {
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
                text = "PAUSA",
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
                Text("Riprendi partita", fontWeight = FontWeight.Bold)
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
                Text("Abbandona e salva stato", color = TetrisColors.TextPrimary)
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
                Text("Abbandona senza salvare")
            }

            HorizontalDivider(color = TetrisColors.Border, modifier = Modifier.padding(vertical = 4.dp))

            CompactToggleRow("Vibrazione", settings.hapticsEnabled, onToggleHaptics)
            CompactToggleRow("Ghost Piece", settings.ghostPieceEnabled, onToggleGhost)
            CompactToggleRow("Hard Drop (flick giù)", settings.hardDropEnabled, onToggleHardDrop)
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
                text = "GAME OVER",
                style = MaterialTheme.typography.headlineLarge,
                color = TetrisColors.AccentDanger,
                fontSize = 26.sp
            )

            if (isNewRecord) {
                Text(
                    text = "NUOVO RECORD PERSONALE!",
                    color = TetrisColors.AccentGold,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            Text(
                text = Formatters.score(score),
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
                HudMiniStat("RECORD", Formatters.score(bestScore))
                HudMiniStat("TEMPO EFFETTIVO", Formatters.duration(durationSeconds))
                HudMiniStat("LIVELLO", "$startLevel → $reachedLevel")
                HudMiniStat("LINEE", linesCleared.toString())
                HudMiniStat("TETRIS (4 RIGHE)", tetrisCount.toString())
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = onPlayAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Gioca ancora", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onExitToHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Torna al menu", color = TetrisColors.TextPrimary)
            }
        }
    }
}

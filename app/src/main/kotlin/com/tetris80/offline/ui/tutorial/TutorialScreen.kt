package com.tetris80.offline.ui.tutorial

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.tetris80.offline.engine.Board
import com.tetris80.offline.ui.game.BoardCanvas
import com.tetris80.offline.ui.game.GestureAxis
import com.tetris80.offline.ui.game.MiniTetrominoPreview
import com.tetris80.offline.ui.game.TouchGestureClassifier
import com.tetris80.offline.ui.i18n.LocalAppStrings
import com.tetris80.offline.ui.theme.Formatters
import com.tetris80.offline.ui.theme.TetrisColors
import com.tetris80.offline.ui.util.HapticController
import kotlin.math.abs
import kotlin.math.hypot

@Composable
fun TutorialScreen(
    hapticsEnabled: Boolean,
    hapticController: HapticController,
    onTutorialCompleted: () -> Unit,
    onFinish: () -> Unit
) {
    val strings = LocalAppStrings.current
    val tutorialStrings = strings.tutorial
    val controller = remember { TutorialController() }
    val tutorialState by controller.uiState.collectAsState()
    val state = tutorialState.engineState
    val currentHaptics by rememberUpdatedState(hapticsEnabled)

    BackHandler {
        onTutorialCompleted()
        onFinish()
    }

    LaunchedEffect(tutorialState.isCompleted) {
        if (tutorialState.isCompleted) {
            onTutorialCompleted()
        }
    }

    LaunchedEffect(controller) {
        controller.events.collect { event ->
            hapticController.onEvent(event, currentHaptics)
        }
    }

    LaunchedEffect(controller) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            val nowNanos = withFrameNanos { it }
            val deltaMs = (nowNanos - lastNanos) / 1_000_000L
            lastNanos = nowNanos
            if (deltaMs > 0L) {
                controller.onFrameTick(deltaMs)
            }
        }
    }

    val stepText = when (tutorialState.step) {
        TutorialStep.OVERVIEW_HUD -> tutorialStrings.overviewHud
        TutorialStep.TRY_MOVE -> tutorialStrings.tryMove
        TutorialStep.TRY_ROTATE -> tutorialStrings.tryRotate
        TutorialStep.TRY_SOFT_DROP -> tutorialStrings.trySoftDrop
        TutorialStep.TRY_HOLD -> tutorialStrings.tryHold
        TutorialStep.TRY_HARD_DROP -> tutorialStrings.tryHardDrop
        TutorialStep.TRY_SCORING, TutorialStep.COMPLETED -> tutorialStrings.tryScoring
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
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // ============================================================
            // BANNER ISTRUZIONI PASSO CORRENTE + SALTA
            // ============================================================
            val accentColor = if (tutorialState.stepJustCompleted) {
                TetrisColors.AccentSuccess
            } else {
                TetrisColors.AccentCyan
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(TetrisColors.Surface)
                    .border(1.5.dp, accentColor.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${tutorialStrings.headerTitle} • ${
                                tutorialStrings.stepCounter(
                                    tutorialState.step.index,
                                    TutorialStep.TOTAL_PRACTICE_STEPS
                                )
                            }",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor
                        )
                    }
                    TextButton(
                        onClick = { controller.skipToEnd() }
                    ) {
                        Text(
                            text = tutorialStrings.skipAction,
                            color = TetrisColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = {
                        tutorialState.step.index.toFloat() / TutorialStep.TOTAL_PRACTICE_STEPS.toFloat()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = accentColor,
                    trackColor = TetrisColors.SurfaceElevated
                )

                Text(
                    text = stepText.title,
                    color = TetrisColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = stepText.body,
                    color = TetrisColors.TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (tutorialState.stepJustCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = TetrisColors.AccentSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = stepText.actionHint,
                        color = accentColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }

            // ============================================================
            // AREA DI GIOCO INTERATTIVA (IDENTICA ALLA SCHERMATA PARTITA)
            // ============================================================
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val hudOverviewHighlight = tutorialState.highlight == TutorialHighlight.HUD_OVERVIEW
                val holdHighlight = hudOverviewHighlight || tutorialState.highlight == TutorialHighlight.HOLD_BOX
                val scoreHighlight = hudOverviewHighlight || tutorialState.highlight == TutorialHighlight.SCORE_BOX

                // Colonna sinistra (~29%): HOLD + NEXT + STATUS + SCORE/BEST
                Column(
                    modifier = Modifier
                        .weight(0.29f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val holdClickable = tutorialState.step == TutorialStep.TRY_HOLD
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(TetrisColors.Surface)
                                .border(
                                    width = if (holdHighlight) 2.dp else 1.dp,
                                    color = if (holdHighlight) TetrisColors.AccentCyan else TetrisColors.Border,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable(enabled = holdClickable) {
                                    controller.onHold()
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = strings.hudHold,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (holdHighlight) TetrisColors.AccentCyan else TetrisColors.TextSecondary
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp)
                                    .alpha(if (state.holdUsedThisTurn) 0.45f else 1f),
                                contentAlignment = Alignment.Center
                            ) {
                                val held = state.heldPiece
                                if (held != null) {
                                    MiniTetrominoPreview(type = held, boxSize = 32.dp)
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

                        TutorialHudCard(
                            title = strings.hudNext,
                            highlighted = hudOverviewHighlight
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                state.nextThree.forEachIndexed { idx, pieceType ->
                                    MiniTetrominoPreview(
                                        type = pieceType,
                                        boxSize = if (idx == 0) 30.dp else 24.dp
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

                        TutorialHudCard(
                            title = strings.hudStatus,
                            highlighted = hudOverviewHighlight
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                TutorialMiniStat(strings.hudLevelShort, state.currentLevel.toString())
                                TutorialMiniStat(strings.hudLinesShort, state.linesCleared.toString())
                                TutorialMiniStat(
                                    strings.hudTimeShort,
                                    Formatters.compactTimer(state.durationSeconds, strings.locale)
                                )
                            }
                        }
                    }

                    TutorialHudCard(
                        title = strings.hudScore,
                        highlighted = scoreHighlight
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = Formatters.score(state.score, strings.locale),
                                color = TetrisColors.AccentCyan,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp,
                                maxLines = 1
                            )
                            HorizontalDivider(color = TetrisColors.Border, thickness = 1.dp)
                            Column {
                                Text(
                                    text = strings.hudBest,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TetrisColors.AccentGold
                                )
                                Text(
                                    text = Formatters.score(state.score, strings.locale),
                                    color = TetrisColors.TextPrimary,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Area destra (~71%): Griglia 10x20 con gesture touch reali
                Box(
                    modifier = Modifier
                        .weight(0.71f)
                        .fillMaxHeight()
                        .onSizeChanged { size ->
                            if (size.width > 0) gridWidthPx = size.width.toFloat()
                        }
                        .pointerInput(controller) {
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
                                            controller.onSoftDropRelease()
                                        }

                                        val horizontalVelocity = (totalDx / elapsedMs) * 1000f

                                        when {
                                            axis == GestureAxis.UNDECIDED &&
                                                !movedHorizontally &&
                                                !softDropStarted &&
                                                !hardDropFired &&
                                                elapsedMs <= 260L &&
                                                totalDist < touchSlopPx -> {
                                                controller.onGridTap()
                                            }

                                            axis == GestureAxis.UNDECIDED &&
                                                !movedHorizontally &&
                                                !softDropStarted &&
                                                !hardDropFired &&
                                                abs(totalDx) > touchSlopPx &&
                                                abs(totalDx) > abs(totalDy) * 1.2f &&
                                                abs(horizontalVelocity) >= quickFlickVelocityPxPerSec -> {
                                                controller.onMoveHorizontal(if (totalDx > 0f) 1 else -1)
                                            }
                                        }
                                        break
                                    }

                                    lastPos = change.position
                                    val totalDx = change.position.x - startPos.x
                                    val totalDy = change.position.y - startPos.y

                                    if (axis == GestureAxis.UNDECIDED &&
                                        TouchGestureClassifier.isVerticalUpIntent(totalDx, totalDy, stepPx)
                                    ) {
                                        if (TouchGestureClassifier.shouldTriggerHardDropBySwipeUp(
                                                hardDropEnabled = true,
                                                axis = axis,
                                                movedHorizontally = movedHorizontally,
                                                totalDx = totalDx,
                                                totalDy = totalDy,
                                                stepPx = stepPx
                                            )
                                        ) {
                                            hardDropFired = true
                                            controller.onHardDrop()
                                        }
                                        axis = GestureAxis.VERTICAL_UP
                                        change.consume()
                                        continue
                                    }

                                    if (axis == GestureAxis.VERTICAL_UP) {
                                        change.consume()
                                        continue
                                    }

                                    if (axis == GestureAxis.UNDECIDED &&
                                        TouchGestureClassifier.isVerticalDownIntent(totalDx, totalDy, stepPx)
                                    ) {
                                        axis = GestureAxis.VERTICAL_DOWN
                                        residualDx = 0f
                                    }

                                    if (axis == GestureAxis.VERTICAL_DOWN) {
                                        val intensity = TouchGestureClassifier.computeSoftDropIntensity(totalDy, stepPx)
                                        if (intensity > 0f) {
                                            softDropStarted = true
                                            controller.onSoftDropSpeed(intensity)
                                        } else if (softDropStarted) {
                                            softDropStarted = false
                                            controller.onSoftDropRelease()
                                        }

                                        if (TouchGestureClassifier.shouldAccumulateHorizontalDuringSoftDrop(delta.x, delta.y)) {
                                            residualDx += delta.x
                                            while (residualDx >= stepPx) {
                                                residualDx -= stepPx
                                                movedHorizontally = true
                                                controller.onMoveHorizontal(1)
                                            }
                                            while (residualDx <= -stepPx) {
                                                residualDx += stepPx
                                                movedHorizontally = true
                                                controller.onMoveHorizontal(-1)
                                            }
                                        }
                                        change.consume()
                                        continue
                                    }

                                    if (abs(delta.x) > 0f) {
                                        residualDx += delta.x
                                        while (residualDx >= stepPx) {
                                            residualDx -= stepPx
                                            axis = GestureAxis.HORIZONTAL
                                            movedHorizontally = true
                                            controller.onMoveHorizontal(1)
                                        }
                                        while (residualDx <= -stepPx) {
                                            residualDx += stepPx
                                            axis = GestureAxis.HORIZONTAL
                                            movedHorizontally = true
                                            controller.onMoveHorizontal(-1)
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
                        ghostEnabled = true,
                        modifier = Modifier.onSizeChanged { size ->
                            if (size.width > 0) gridWidthPx = size.width.toFloat()
                        }
                    )
                }
            }
        }

        // ============================================================
        // OVERLAY COMPLETAMENTO TUTORIAL
        // ============================================================
        if (tutorialState.isCompleted) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(TetrisColors.Surface)
                        .border(1.5.dp, TetrisColors.AccentCyan, RoundedCornerShape(20.dp))
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = TetrisColors.AccentSuccess,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = tutorialStrings.completedTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = TetrisColors.TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = tutorialStrings.completedBody,
                        color = TetrisColors.TextSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onFinish,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(tutorialStrings.finishAction, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { controller.restart() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = null,
                            tint = TetrisColors.TextPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(tutorialStrings.replayAction, color = TetrisColors.TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorialHudCard(
    title: String,
    highlighted: Boolean,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(TetrisColors.Surface)
            .border(
                width = if (highlighted) 2.dp else 1.dp,
                color = if (highlighted) TetrisColors.AccentCyan else TetrisColors.Border,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = if (highlighted) TetrisColors.AccentCyan else TetrisColors.TextSecondary
        )
        Spacer(Modifier.height(4.dp))
        content()
    }
}

@Composable
private fun TutorialMiniStat(label: String, value: String) {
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
            fontSize = 12.sp
        )
    }
}

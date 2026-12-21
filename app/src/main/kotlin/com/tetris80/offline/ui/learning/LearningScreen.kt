package com.tetris80.offline.ui.learning

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tetris80.offline.ui.game.MiniTetrominoPreview
import com.tetris80.offline.ui.i18n.AppLanguage
import com.tetris80.offline.ui.i18n.LocalAppStrings
import com.tetris80.offline.ui.theme.TetrisColors
import kotlinx.coroutines.delay

@Composable
fun LearningScreen(
    selectedLanguage: AppLanguage,
    onBack: () -> Unit
) {
    val appStrings = LocalAppStrings.current
    val learningStrings = remember(selectedLanguage) { learningStringsFor(selectedLanguage) }
    val demos = StrategyDemoCatalog.allDemos
    var selectedLessonIndex by remember { mutableStateOf<Int?>(null) }

    BackHandler {
        if (selectedLessonIndex != null) {
            selectedLessonIndex = null
        } else {
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TetrisColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (selectedLessonIndex != null) {
                        selectedLessonIndex = null
                    } else {
                        onBack()
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = appStrings.backContentDesc,
                    tint = TetrisColors.TextPrimary
                )
            }
            Column {
                Text(
                    text = learningStrings.screenTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = TetrisColors.TextPrimary
                )
                if (selectedLessonIndex == null) {
                    Text(
                        text = learningStrings.screenSubtitle,
                        color = TetrisColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        val activeIdx = selectedLessonIndex
        if (activeIdx == null) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(demos, key = { _, item -> item.id.name }) { idx, demo ->
                    val lesson = learningStrings.lessonFor(demo.id)
                    StrategyListCard(
                        number = idx + 1,
                        difficultyLabel = learningStrings.difficultyLabel(demo.difficulty),
                        difficulty = demo.difficulty,
                        title = lesson.title,
                        summary = lesson.summary,
                        onClick = { selectedLessonIndex = idx }
                    )
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        } else {
            val demo = demos[activeIdx]
            val lesson = learningStrings.lessonFor(demo.id)
            LessonDetailView(
                lessonNumber = activeIdx + 1,
                totalLessons = demos.size,
                demo = demo,
                lesson = lesson,
                learningStrings = learningStrings,
                hasPrev = activeIdx > 0,
                hasNext = activeIdx < demos.lastIndex,
                onPrev = { selectedLessonIndex = (activeIdx - 1).coerceAtLeast(0) },
                onNext = { selectedLessonIndex = (activeIdx + 1).coerceAtMost(demos.lastIndex) }
            )
        }
    }
}

@Composable
private fun StrategyListCard(
    number: Int,
    difficultyLabel: String,
    difficulty: StrategyDifficulty,
    title: String,
    summary: String,
    onClick: () -> Unit
) {
    val badgeColor = difficultyColor(difficulty)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(TetrisColors.Surface)
            .border(1.dp, TetrisColors.Border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(badgeColor.copy(alpha = 0.16f))
                .border(1.dp, badgeColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number.toString().padStart(2, '0'),
                color = badgeColor,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = difficultyLabel,
                color = badgeColor,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp
            )
            Text(
                text = title,
                color = TetrisColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(
                text = summary,
                color = TetrisColors.TextSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }

        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = TetrisColors.TextSecondary
        )
    }
}

@Composable
private fun LessonDetailView(
    lessonNumber: Int,
    totalLessons: Int,
    demo: StrategyDemo,
    lesson: StrategyLessonText,
    learningStrings: LearningStrings,
    hasPrev: Boolean,
    hasNext: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    val badgeColor = difficultyColor(demo.difficulty)
    val scrollState = rememberScrollState()

    LaunchedEffect(demo.id) {
        scrollState.scrollTo(0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header lezione
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = learningStrings.difficultyLabel(demo.difficulty),
                color = badgeColor,
                style = MaterialTheme.typography.labelSmall
            )
            Text(
                text = "$lessonNumber / $totalLessons",
                color = TetrisColors.TextSecondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp
            )
        }
        Text(
            text = lesson.title,
            color = TetrisColors.TextPrimary,
            fontWeight = FontWeight.Black,
            fontSize = 20.sp
        )

        // Player video/animazione interattivo
        StrategyDemoPlayer(
            demo = demo,
            learningStrings = learningStrings
        )

        // Schede descrittive
        LessonInfoCard(
            header = learningStrings.whyHeader,
            headerColor = TetrisColors.AccentCyan,
            body = lesson.whyItWorks
        )
        LessonInfoCard(
            header = learningStrings.howHeader,
            headerColor = TetrisColors.TextPrimary,
            body = lesson.howToExecute
        )
        LessonInfoCard(
            header = learningStrings.tipHeader,
            headerColor = TetrisColors.AccentGold,
            body = lesson.proTip
        )

        // Navigazione tra lezioni
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onPrev,
                enabled = hasPrev,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = null)
                Text(learningStrings.prevLesson)
            }
            OutlinedButton(
                onClick = onNext,
                enabled = hasNext,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(learningStrings.nextLesson)
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
            }
        }
    }
}

@Composable
private fun StrategyDemoPlayer(
    demo: StrategyDemo,
    learningStrings: LearningStrings
) {
    val appStrings = LocalAppStrings.current
    var frameIndex by remember(demo.id) { mutableIntStateOf(0) }
    var isPlaying by remember(demo.id) { mutableStateOf(true) }
    val safeIndex = frameIndex.coerceIn(0, demo.frames.lastIndex)
    val frame = demo.frames[safeIndex]

    LaunchedEffect(demo.id, isPlaying, safeIndex) {
        if (isPlaying && demo.frames.size > 1) {
            delay(frame.durationMs)
            frameIndex = (safeIndex + 1) % demo.frames.size
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(TetrisColors.Surface)
            .border(1.dp, TetrisColors.Border, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = learningStrings.demoLabel,
                style = MaterialTheme.typography.labelSmall,
                color = TetrisColors.AccentCyan
            )
            Text(
                text = "${safeIndex + 1} / ${demo.frames.size}",
                fontFamily = FontFamily.Monospace,
                color = TetrisColors.TextSecondary,
                fontSize = 11.sp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Eventuali mini-riquadri HOLD / NEXT a sinistra della griglia demo
            if (frame.heldPiece != null || frame.nextPiece != null) {
                Column(
                    modifier = Modifier
                        .width(64.dp)
                        .padding(end = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (frame.heldPiece != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(TetrisColors.SurfaceElevated)
                                .border(1.dp, TetrisColors.AccentCyan.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = appStrings.hudHold,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = TetrisColors.AccentCyan
                            )
                            Spacer(Modifier.height(3.dp))
                            MiniTetrominoPreview(type = frame.heldPiece, boxSize = 30.dp)
                        }
                    }
                    if (frame.nextPiece != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(TetrisColors.SurfaceElevated)
                                .border(1.dp, TetrisColors.Border, RoundedCornerShape(8.dp))
                                .padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = appStrings.hudNext,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = TetrisColors.TextSecondary
                            )
                            Spacer(Modifier.height(3.dp))
                            MiniTetrominoPreview(type = frame.nextPiece, boxSize = 30.dp)
                        }
                    }
                }
            }

            // Mini-griglia 10x10 vettoriale
            DemoBoardCanvas(
                frame = frame,
                modifier = Modifier
                    .width(210.dp)
                    .aspectRatio(1f)
            )
        }

        LinearProgressIndicator(
            progress = { (safeIndex + 1).toFloat() / demo.frames.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = TetrisColors.AccentCyan,
            trackColor = TetrisColors.SurfaceElevated
        )

        // Controlli player (Prev, Play/Pause, Next, Replay)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    isPlaying = false
                    frameIndex = if (safeIndex == 0) demo.frames.lastIndex else safeIndex - 1
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = learningStrings.prevFrameDesc,
                    tint = TetrisColors.TextPrimary
                )
            }
            IconButton(
                onClick = { isPlaying = !isPlaying },
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(TetrisColors.AccentCyan.copy(alpha = 0.16f))
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) learningStrings.pauseDesc else learningStrings.playDesc,
                    tint = TetrisColors.AccentCyan
                )
            }
            IconButton(
                onClick = {
                    isPlaying = false
                    frameIndex = (safeIndex + 1) % demo.frames.size
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = learningStrings.nextFrameDesc,
                    tint = TetrisColors.TextPrimary
                )
            }
            IconButton(
                onClick = {
                    frameIndex = 0
                    isPlaying = true
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.Replay,
                    contentDescription = learningStrings.replayDesc,
                    tint = TetrisColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun DemoBoardCanvas(
    frame: DemoFrame,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(TetrisColors.Background)
            .border(1.5.dp, TetrisColors.Border, RoundedCornerShape(10.dp))
    ) {
        val cols = StrategyDemoCatalog.DEMO_COLS
        val rows = StrategyDemoCatalog.DEMO_ROWS
        val cellW = size.width / cols
        val cellH = size.height / rows
        val pad = cellW * 0.08f
        val corner = CornerRadius(cellW * 0.16f, cellW * 0.16f)

        // Griglia di sfondo
        for (c in 1 until cols) {
            drawLine(
                color = TetrisColors.GridLine,
                start = Offset(c * cellW, 0f),
                end = Offset(c * cellW, size.height),
                strokeWidth = 1f
            )
        }
        for (r in 1 until rows) {
            drawLine(
                color = TetrisColors.GridLine,
                start = Offset(0f, r * cellH),
                end = Offset(size.width, r * cellH),
                strokeWidth = 1f
            )
        }

        // Celle fisse
        for (r in 0 until rows) {
            val isClearing = r in frame.clearingRows
            for (c in 0 until cols) {
                val id = frame.fixedCellId(c, r)
                if (id != 0) {
                    val baseColor = if (isClearing) TetrisColors.AccentGold else TetrisColors.tetrominoColor(id)
                    val topLeft = Offset(c * cellW + pad, r * cellH + pad)
                    val blockSize = Size(cellW - pad * 2f, cellH - pad * 2f)
                    drawRoundRect(color = baseColor, topLeft = topLeft, size = blockSize, cornerRadius = corner)
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.24f),
                        topLeft = topLeft,
                        size = Size(blockSize.width, blockSize.height * 0.28f),
                        cornerRadius = corner
                    )
                }
            }
        }

        // Blocco attivo
        if (frame.activeColorId != 0) {
            val activeColor = TetrisColors.tetrominoColor(frame.activeColorId)
            for ((c, r) in frame.activeCells) {
                if (c in 0 until cols && r in 0 until rows) {
                    val topLeft = Offset(c * cellW + pad, r * cellH + pad)
                    val blockSize = Size(cellW - pad * 2f, cellH - pad * 2f)
                    drawRoundRect(color = activeColor, topLeft = topLeft, size = blockSize, cornerRadius = corner)
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.35f),
                        topLeft = topLeft,
                        size = Size(blockSize.width, blockSize.height * 0.32f),
                        cornerRadius = corner
                    )
                }
            }
        }

        // Evidenziazioni didattiche (target, warning, goal)
        for (hl in frame.highlights) {
            if (hl.col in 0 until cols && hl.row in 0 until rows) {
                val hlColor = when (hl.style) {
                    CellHighlightStyle.TARGET_CYAN -> TetrisColors.AccentCyan
                    CellHighlightStyle.WARNING_RED -> TetrisColors.AccentDanger
                    CellHighlightStyle.GOAL_GOLD -> TetrisColors.AccentGold
                }
                val topLeft = Offset(hl.col * cellW + pad, hl.row * cellH + pad)
                val blockSize = Size(cellW - pad * 2f, cellH - pad * 2f)
                drawRoundRect(
                    color = hlColor.copy(alpha = 0.22f),
                    topLeft = topLeft,
                    size = blockSize,
                    cornerRadius = corner
                )
                drawRoundRect(
                    color = hlColor,
                    topLeft = topLeft,
                    size = blockSize,
                    cornerRadius = corner,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
    }
}

@Composable
private fun LessonInfoCard(
    header: String,
    headerColor: Color,
    body: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(TetrisColors.Surface)
            .border(1.dp, TetrisColors.Border, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = header,
            style = MaterialTheme.typography.labelSmall,
            color = headerColor
        )
        Text(
            text = body,
            color = TetrisColors.TextSecondary,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
    }
}

private fun difficultyColor(difficulty: StrategyDifficulty): Color = when (difficulty) {
    StrategyDifficulty.FUNDAMENTAL -> TetrisColors.AccentSuccess
    StrategyDifficulty.INTERMEDIATE -> TetrisColors.AccentCyan
    StrategyDifficulty.PRO -> TetrisColors.AccentGold
}

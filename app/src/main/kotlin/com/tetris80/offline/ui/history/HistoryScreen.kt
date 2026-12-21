package com.tetris80.offline.ui.history

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tetris80.offline.data.backup.HistoryBackupManager
import com.tetris80.offline.data.db.MatchDao
import com.tetris80.offline.data.db.MatchEntity
import com.tetris80.offline.ui.i18n.LocalAppStrings
import com.tetris80.offline.ui.theme.Formatters
import com.tetris80.offline.ui.theme.TetrisColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class HistorySort {
    RECENT,
    SCORE,
    DURATION
}

@Composable
fun HistoryScreen(
    matchDao: MatchDao,
    backupManager: HistoryBackupManager,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    BackHandler { onBack() }
    var sort by remember { mutableStateOf(HistorySort.RECENT) }
    val matchesFlow = remember(sort) {
        when (sort) {
            HistorySort.RECENT -> matchDao.observeAllByRecent()
            HistorySort.SCORE -> matchDao.observeAllByScore()
            HistorySort.DURATION -> matchDao.observeAllByDuration()
        }
    }
    val matches by matchesFlow.collectAsState(initial = emptyList())
    val bestScore = remember(matches) { matches.maxOfOrNull { it.score } ?: 0 }
    val totalSeconds = remember(matches) { matches.sumOf { it.durationSeconds } }
    val totalLines = remember(matches) { matches.sumOf { it.linesCleared } }
    val totalTetris = remember(matches) { matches.sumOf { it.tetrisCount } }
    val globalTetrisRate = remember(totalLines, totalTetris) {
        if (totalLines > 0) ((totalTetris * 400) / totalLines).coerceAtMost(100) else 0
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = runCatching {
                    val json = withContext(Dispatchers.IO) { backupManager.exportJson() }
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error(strings.exportOpenFileError)
                    }
                }
                snackbarHostState.showSnackbar(
                    if (result.isSuccess) strings.exportSuccess else strings.exportError(result.exceptionOrNull()?.message ?: "")
                )
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = runCatching {
                    val raw = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                            ?: error(strings.importReadFileError)
                    }
                    withContext(Dispatchers.IO) { backupManager.importJson(raw) }
                }
                snackbarHostState.showSnackbar(
                    result.fold(
                        onSuccess = { res ->
                            strings.importSuccess(res.importedCount, res.skippedDuplicates)
                        },
                        onFailure = { err ->
                            strings.importInvalidJson(err.message ?: "")
                        }
                    )
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TetrisColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar con Esporta / Importa JSON
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.backContentDesc,
                            tint = TetrisColors.TextPrimary
                        )
                    }
                    Text(
                        text = strings.historyTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = TetrisColors.TextPrimary
                    )
                }

                Row {
                    IconButton(
                        onClick = {
                            val dateStamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
                            exportLauncher.launch("tetris_history_$dateStamp.json")
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Upload,
                            contentDescription = strings.exportJsonDesc,
                            tint = TetrisColors.AccentCyan
                        )
                    }
                    IconButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = strings.importJsonDesc,
                            tint = TetrisColors.AccentGold
                        )
                    }
                }
            }

            // Statistiche Globali
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(TetrisColors.Surface)
                    .border(1.dp, TetrisColors.Border, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SummaryStat(
                        label = strings.statsBest,
                        value = Formatters.score(bestScore, strings.locale),
                        valueColor = TetrisColors.AccentGold,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStat(
                        label = strings.statsMatches,
                        value = matches.size.toString(),
                        valueColor = TetrisColors.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStat(
                        label = strings.statsTotalTime,
                        value = Formatters.duration(totalSeconds, strings.locale),
                        valueColor = TetrisColors.AccentCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
                HorizontalDivider(color = TetrisColors.Border.copy(alpha = 0.7f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SummaryStat(
                        label = strings.statsTotalLines,
                        value = Formatters.score(totalLines, strings.locale),
                        valueColor = TetrisColors.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStat(
                        label = strings.statsTetris,
                        value = totalTetris.toString(),
                        valueColor = TetrisColors.AccentSuccess,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStat(
                        label = strings.statsTetrisRate,
                        value = "$globalTetrisRate%",
                        valueColor = TetrisColors.AccentCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Chip ordinamento
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HistorySort.entries.forEach { option ->
                    val label = when (option) {
                        HistorySort.RECENT -> strings.sortRecent
                        HistorySort.SCORE -> strings.sortScore
                        HistorySort.DURATION -> strings.sortDuration
                    }
                    FilterChip(
                        selected = sort == option,
                        onClick = { sort = option },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TetrisColors.AccentCyan.copy(alpha = 0.2f),
                            selectedLabelColor = TetrisColors.AccentCyan
                        )
                    )
                }
            }

            if (matches.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.historyEmpty,
                        color = TetrisColors.TextSecondary,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(matches, key = { it.id }) { match ->
                        MatchHistoryCard(
                            match = match,
                            isRecord = bestScore > 0 && match.score == bestScore
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp)
        )
    }
}

@Composable
private fun SummaryStat(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TetrisColors.TextSecondary,
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = valueColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MatchHistoryCard(
    match: MatchEntity,
    isRecord: Boolean
) {
    val strings = LocalAppStrings.current
    val tetrisRate = if (match.linesCleared > 0) {
        ((match.tetrisCount * 400) / match.linesCleared).coerceAtMost(100)
    } else 0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(TetrisColors.Surface)
            .border(
                width = if (isRecord) 1.5.dp else 1.dp,
                color = if (isRecord) TetrisColors.AccentGold else TetrisColors.Border,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = Formatters.score(match.score, strings.locale),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    color = if (isRecord) TetrisColors.AccentGold else TetrisColors.AccentCyan
                )
                if (isRecord) {
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = strings.statsBest,
                        tint = TetrisColors.AccentGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = Formatters.duration(match.durationSeconds, strings.locale),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = TetrisColors.TextPrimary
            )
        }

        Text(
            text = strings.matchStartPrefix(Formatters.dateTime(match.startedAtEpochMs, strings.locale)),
            color = TetrisColors.TextSecondary,
            fontSize = 12.sp
        )

        Text(
            text = strings.matchDetails(
                match.startLevel,
                match.reachedLevel,
                match.linesCleared,
                match.tetrisCount,
                tetrisRate
            ),
            color = TetrisColors.TextSecondary,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp
        )
    }
}

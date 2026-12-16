package com.tetris80.offline.ui.history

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tetris80.offline.data.backup.HistoryBackupManager
import com.tetris80.offline.data.db.MatchDao
import com.tetris80.offline.data.db.MatchEntity
import com.tetris80.offline.ui.theme.Formatters
import com.tetris80.offline.ui.theme.TetrisColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class HistorySort(val label: String) {
    RECENT("Recenti"),
    SCORE("Punteggio"),
    DURATION("Durata")
}

@Composable
fun HistoryScreen(
    matchDao: MatchDao,
    backupManager: HistoryBackupManager,
    onBack: () -> Unit
) {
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
                        } ?: error("Impossibile aprire il file di destinazione")
                    }
                }
                snackbarHostState.showSnackbar(
                    if (result.isSuccess) "Storico esportato in JSON!" else "Errore esportazione: ${result.exceptionOrNull()?.message}"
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
                            ?: error("Impossibile leggere il file selezionato")
                    }
                    withContext(Dispatchers.IO) { backupManager.importJson(raw) }
                }
                snackbarHostState.showSnackbar(
                    result.fold(
                        onSuccess = { res ->
                            "Importate ${res.importedCount} nuove partite (${res.skippedDuplicates} già presenti)"
                        },
                        onFailure = { err ->
                            "File JSON non valido: ${err.message}"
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
                            contentDescription = "Indietro",
                            tint = TetrisColors.TextPrimary
                        )
                    }
                    Text(
                        text = "STORICO PARTITE",
                        style = MaterialTheme.typography.titleLarge,
                        color = TetrisColors.TextPrimary
                    )
                }

                Row {
                    IconButton(
                        onClick = {
                            val dateStamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
                            exportLauncher.launch("tetris_storico_$dateStamp.json")
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Upload,
                            contentDescription = "Esporta JSON",
                            tint = TetrisColors.AccentCyan
                        )
                    }
                    IconButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = "Importa JSON",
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
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SummaryStat("RECORD", Formatters.score(bestScore), TetrisColors.AccentGold)
                    SummaryStat("PARTITE", matches.size.toString(), TetrisColors.TextPrimary)
                    SummaryStat("TEMPO TOT.", Formatters.duration(totalSeconds), TetrisColors.AccentCyan)
                }
                HorizontalDivider(color = TetrisColors.Border.copy(alpha = 0.7f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SummaryStat("LINEE TOTALI", Formatters.score(totalLines), TetrisColors.TextPrimary)
                    SummaryStat("TETRIS (4 RIGHE)", totalTetris.toString(), TetrisColors.AccentSuccess)
                    SummaryStat("TETRIS RATE", "$globalTetrisRate%", TetrisColors.AccentCyan)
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
                    FilterChip(
                        selected = sort == option,
                        onClick = { sort = option },
                        label = { Text(option.label) },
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
                        text = "Nessuna partita conclusa ancora.\nCompleta una partita per registrare il punteggio!",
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
private fun SummaryStat(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TetrisColors.TextSecondary,
            fontSize = 10.sp
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = valueColor
        )
    }
}

@Composable
private fun MatchHistoryCard(
    match: MatchEntity,
    isRecord: Boolean
) {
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
                    text = Formatters.score(match.score),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    color = if (isRecord) TetrisColors.AccentGold else TetrisColors.AccentCyan
                )
                if (isRecord) {
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = "Record",
                        tint = TetrisColors.AccentGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = Formatters.duration(match.durationSeconds),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = TetrisColors.TextPrimary
            )
        }

        Text(
            text = "Inizio: ${Formatters.dateTime(match.startedAtEpochMs)}",
            color = TetrisColors.TextSecondary,
            fontSize = 12.sp
        )

        Text(
            text = "Liv. ${match.startLevel} → ${match.reachedLevel}  •  ${match.linesCleared} linee  •  ${match.tetrisCount} Tetris ($tetrisRate%)",
            color = TetrisColors.TextSecondary,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp
        )
    }
}

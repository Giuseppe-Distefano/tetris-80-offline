package com.tetris80.offline.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tetris80.offline.data.save.SavedGameSummary
import com.tetris80.offline.data.settings.UserSettings
import com.tetris80.offline.engine.ClassicRules
import com.tetris80.offline.ui.theme.Formatters
import com.tetris80.offline.ui.theme.TetrisColors
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    bestScore: Int,
    savedSummary: SavedGameSummary?,
    settings: UserSettings,
    onStartLevelChange: (Int) -> Unit,
    onStartNewGame: (Int) -> Unit,
    onResumeSavedGame: () -> Unit,
    onOpenHistory: () -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleGhost: (Boolean) -> Unit,
    onToggleHardDrop: (Boolean) -> Unit
) {
    var showResumeChoiceDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TetrisColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header Titolo + Accent Bar
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf(1, 2, 3, 4, 5, 6, 7).forEach { id ->
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(TetrisColors.tetrominoColor(id))
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "TETRIS '80",
                style = MaterialTheme.typography.headlineLarge,
                color = TetrisColors.TextPrimary
            )
            Text(
                text = "CLASSIC OFFLINE EDITION",
                style = MaterialTheme.typography.labelSmall,
                color = TetrisColors.TextSecondary
            )
        }

        // Badge Miglior Risultato di sempre
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(TetrisColors.Surface)
                .border(1.dp, TetrisColors.Border, RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = TetrisColors.AccentGold,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "MIGLIOR RISULTATO",
                    style = MaterialTheme.typography.labelSmall,
                    color = TetrisColors.TextSecondary
                )
            }
            Text(
                text = Formatters.score(bestScore),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 22.sp,
                color = TetrisColors.AccentGold
            )
        }

        // Card Selettore Livello di Partenza (0..19)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(TetrisColors.Surface)
                .border(1.dp, TetrisColors.Border, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LIVELLO DI PARTENZA",
                    style = MaterialTheme.typography.labelSmall,
                    color = TetrisColors.TextSecondary
                )
                Text(
                    text = "${Formatters.levelDescription(settings.lastStartLevel)} • ${
                        ClassicRules.gravityIntervalMs(settings.lastStartLevel)
                    } ms/riga",
                    style = MaterialTheme.typography.labelSmall,
                    color = TetrisColors.AccentCyan
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        if (settings.lastStartLevel > ClassicRules.MIN_START_LEVEL) {
                            onStartLevelChange(settings.lastStartLevel - 1)
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(TetrisColors.SurfaceElevated)
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Riduci livello")
                }

                Text(
                    text = settings.lastStartLevel.toString().padStart(2, '0'),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 34.sp,
                    color = TetrisColors.TextPrimary
                )

                IconButton(
                    onClick = {
                        if (settings.lastStartLevel < ClassicRules.MAX_START_LEVEL) {
                            onStartLevelChange(settings.lastStartLevel + 1)
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(TetrisColors.SurfaceElevated)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Aumenta livello")
                }
            }

            Slider(
                value = settings.lastStartLevel.toFloat(),
                onValueChange = { onStartLevelChange(it.roundToInt()) },
                valueRange = ClassicRules.MIN_START_LEVEL.toFloat()..ClassicRules.MAX_START_LEVEL.toFloat(),
                steps = ClassicRules.MAX_START_LEVEL - 1,
                colors = SliderDefaults.colors(
                    thumbColor = TetrisColors.AccentCyan,
                    activeTrackColor = TetrisColors.AccentCyan,
                    inactiveTrackColor = TetrisColors.SurfaceElevated
                )
            )
        }

        // Pulsanti Azione Principali
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    if (savedSummary != null) {
                        showResumeChoiceDialog = true
                    } else {
                        onStartNewGame(settings.lastStartLevel)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (savedSummary != null) "INIZIA / RIPRENDI PARTITA" else "INIZIA PARTITA",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    letterSpacing = 1.sp
                )
            }

            if (savedSummary != null) {
                Text(
                    text = "Partita salvata presente: Liv. ${savedSummary.currentLevel} • ${
                        Formatters.score(savedSummary.score)
                    } pt • ${Formatters.compactTimer(savedSummary.durationSeconds)}",
                    color = TetrisColors.AccentCyan.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            OutlinedButton(
                onClick = onOpenHistory,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.History, contentDescription = null, tint = TetrisColors.TextPrimary)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "STORICO PARTITE",
                    color = TetrisColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }
        }

        // Card Impostazioni Rapide
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(TetrisColors.Surface)
                .border(1.dp, TetrisColors.Border, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "OPZIONI DI GIOCO",
                style = MaterialTheme.typography.labelSmall,
                color = TetrisColors.TextSecondary
            )
            SettingSwitchItem(
                title = "Feedback aptico",
                subtitle = "Vibrazione calibrata su mosse, atterraggio e Tetris",
                checked = settings.hapticsEnabled,
                onCheckedChange = onToggleHaptics
            )
            HorizontalDivider(color = TetrisColors.Border.copy(alpha = 0.6f))
            SettingSwitchItem(
                title = "Ghost Piece",
                subtitle = "Mostra l'ombra di atterraggio del blocco",
                checked = settings.ghostPieceEnabled,
                onCheckedChange = onToggleGhost
            )
            HorizontalDivider(color = TetrisColors.Border.copy(alpha = 0.6f))
            SettingSwitchItem(
                title = "Hard Drop (opzionale)",
                subtitle = "Swipe deciso e ampio verso il basso per piazzare subito il blocco",
                checked = settings.hardDropEnabled,
                onCheckedChange = onToggleHardDrop
            )
        }
    }

    // Dialogo scelta Riprendi partita salvata vs Inizia nuova partita
    if (showResumeChoiceDialog && savedSummary != null) {
        AlertDialog(
            onDismissRequest = { showResumeChoiceDialog = false },
            containerColor = TetrisColors.Surface,
            title = {
                Text("Partita salvata trovata", color = TetrisColors.TextPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Vuoi riprendere la partita interrotta oppure iniziarne una nuova al livello ${settings.lastStartLevel}?",
                        color = TetrisColors.TextSecondary,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Salvata: ${Formatters.score(savedSummary.score)} pt • Liv. ${savedSummary.currentLevel} • ${
                            Formatters.duration(savedSummary.durationSeconds)
                        }",
                        color = TetrisColors.AccentCyan,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResumeChoiceDialog = false
                        onResumeSavedGame()
                    }
                ) {
                    Text("Riprendi salvata", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showResumeChoiceDialog = false
                        onStartNewGame(settings.lastStartLevel)
                    }
                ) {
                    Text("Nuova partita", color = TetrisColors.AccentGold)
                }
            }
        )
    }
}

@Composable
private fun SettingSwitchItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, color = TetrisColors.TextPrimary, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(text = subtitle, color = TetrisColors.TextSecondary, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = TetrisColors.Background)
        )
    }
}

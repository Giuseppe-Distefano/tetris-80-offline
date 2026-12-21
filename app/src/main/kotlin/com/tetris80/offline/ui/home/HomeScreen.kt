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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.tetris80.offline.ui.i18n.LocalAppStrings
import com.tetris80.offline.ui.learning.learningStringsFor
import com.tetris80.offline.ui.theme.Formatters
import com.tetris80.offline.ui.theme.TetrisColors

@Composable
fun HomeScreen(
    bestScore: Int,
    savedSummary: SavedGameSummary?,
    settings: UserSettings,
    onStartNewGame: (Int) -> Unit,
    onResumeSavedGame: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTutorial: () -> Unit,
    onOpenLearning: () -> Unit
) {
    val strings = LocalAppStrings.current
    val learningStrings = remember(settings.languageCode) {
        learningStringsFor(settings.selectedLanguage)
    }
    var showResumeChoiceDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TetrisColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header Titolo + Accent Bar
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 24.dp)
        ) {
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
            Spacer(Modifier.height(12.dp))
            Text(
                text = "TETRIS '80",
                style = MaterialTheme.typography.headlineLarge,
                color = TetrisColors.TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.appSubtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TetrisColors.TextSecondary
            )
        }

        // Badge Miglior Risultato + Riepilogo Livello
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(TetrisColors.Surface)
                    .border(1.dp, TetrisColors.Border, RoundedCornerShape(16.dp))
                    .padding(horizontal = 18.dp, vertical = 16.dp),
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
                        text = strings.bestScoreLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TetrisColors.TextSecondary
                    )
                }
                Text(
                    text = Formatters.score(bestScore, strings.locale),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                    color = TetrisColors.AccentGold
                )
            }

            Text(
                text = strings.currentStartLevelHint(
                    settings.lastStartLevel,
                    strings.levelDescription(settings.lastStartLevel)
                ),
                color = TetrisColors.TextSecondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp
            )
        }

        // Pulsanti Azione Principali (minimali e ordinati)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    .height(58.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (savedSummary != null) strings.startOrResumeGame else strings.startGame,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    letterSpacing = 1.sp
                )
            }

            if (savedSummary != null) {
                Text(
                    text = strings.savedGameHint(
                        savedSummary.currentLevel,
                        Formatters.score(savedSummary.score, strings.locale),
                        Formatters.compactTimer(savedSummary.durationSeconds, strings.locale)
                    ),
                    color = TetrisColors.AccentCyan.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenHistory,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        Icons.Rounded.History,
                        contentDescription = null,
                        tint = TetrisColors.TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.historyButton,
                        color = TetrisColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = TetrisColors.TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.settingsButton,
                        color = TetrisColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenTutorial,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = null,
                        tint = TetrisColors.AccentCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.tutorialButton,
                        color = TetrisColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onOpenLearning,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        Icons.Rounded.School,
                        contentDescription = null,
                        tint = TetrisColors.AccentGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = learningStrings.buttonLabel,
                        color = TetrisColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }

    // Dialogo scelta Riprendi partita salvata vs Inizia nuova partita
    if (showResumeChoiceDialog && savedSummary != null) {
        AlertDialog(
            onDismissRequest = { showResumeChoiceDialog = false },
            containerColor = TetrisColors.Surface,
            title = {
                Text(strings.resumeDialogTitle, color = TetrisColors.TextPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        strings.resumeDialogMessage(settings.lastStartLevel),
                        color = TetrisColors.TextSecondary,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        strings.resumeDialogSavedSummary(
                            Formatters.score(savedSummary.score, strings.locale),
                            savedSummary.currentLevel,
                            Formatters.duration(savedSummary.durationSeconds, strings.locale)
                        ),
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
                    Text(strings.resumeSavedAction, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showResumeChoiceDialog = false
                        onStartNewGame(settings.lastStartLevel)
                    }
                ) {
                    Text(strings.newGameAction, color = TetrisColors.AccentGold)
                }
            }
        )
    }
}

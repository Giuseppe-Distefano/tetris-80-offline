package com.tetris80.offline.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import com.tetris80.offline.data.settings.UserSettings
import com.tetris80.offline.engine.ClassicRules
import com.tetris80.offline.ui.i18n.AppLanguage
import com.tetris80.offline.ui.i18n.LocalAppStrings
import com.tetris80.offline.ui.theme.TetrisColors
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: UserSettings,
    onLanguageChange: (AppLanguage) -> Unit,
    onStartLevelChange: (Int) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleGhost: (Boolean) -> Unit,
    onToggleHardDrop: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    var showLanguageDialog by remember { mutableStateOf(false) }

    BackHandler { onBack() }

    val selectedLanguage = settings.selectedLanguage
    val effectiveLanguage = AppLanguage.resolveEffective(selectedLanguage)
    val currentLanguageDisplay = if (selectedLanguage == AppLanguage.SYSTEM) {
        strings.systemDefaultWithResolved(effectiveLanguage.nativeName)
    } else {
        selectedLanguage.nativeName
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
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.backContentDesc,
                    tint = TetrisColors.TextPrimary
                )
            }
            Text(
                text = strings.settingsTitle,
                style = MaterialTheme.typography.titleLarge,
                color = TetrisColors.TextPrimary
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Card Lingua
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(TetrisColors.Surface)
                    .border(1.dp, TetrisColors.Border, RoundedCornerShape(16.dp))
                    .clickable { showLanguageDialog = true }
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = strings.languageSectionTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TetrisColors.TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = TetrisColors.AccentCyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = strings.languageOptionTitle,
                                color = TetrisColors.TextPrimary,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                            Text(
                                text = currentLanguageDisplay,
                                color = TetrisColors.AccentCyan,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = TetrisColors.TextSecondary
                    )
                }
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
                        text = strings.startLevelSectionTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = TetrisColors.TextSecondary
                    )
                    Text(
                        text = "${strings.levelDescription(settings.lastStartLevel)} • ${
                            ClassicRules.gravityIntervalMs(settings.lastStartLevel)
                        } ${strings.msPerRowUnit}",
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
                        Icon(Icons.Rounded.Remove, contentDescription = strings.decreaseLevelDesc)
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
                        Icon(Icons.Rounded.Add, contentDescription = strings.increaseLevelDesc)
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

            // Card Opzioni di Gioco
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
                    text = strings.gameOptionsSectionTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TetrisColors.TextSecondary
                )
                SettingSwitchItem(
                    title = strings.hapticsTitle,
                    subtitle = strings.hapticsSubtitle,
                    checked = settings.hapticsEnabled,
                    onCheckedChange = onToggleHaptics
                )
                HorizontalDivider(color = TetrisColors.Border.copy(alpha = 0.6f))
                SettingSwitchItem(
                    title = strings.ghostPieceTitle,
                    subtitle = strings.ghostPieceSubtitle,
                    checked = settings.ghostPieceEnabled,
                    onCheckedChange = onToggleGhost
                )
                HorizontalDivider(color = TetrisColors.Border.copy(alpha = 0.6f))
                SettingSwitchItem(
                    title = strings.hardDropTitle,
                    subtitle = strings.hardDropSubtitle,
                    checked = settings.hardDropEnabled,
                    onCheckedChange = onToggleHardDrop
                )
            }

            Spacer(Modifier.height(12.dp))
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = TetrisColors.Surface,
            title = {
                Text(
                    text = strings.selectLanguageDialogTitle,
                    color = TetrisColors.TextPrimary
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    AppLanguage.selectableLanguages.forEach { lang ->
                        val isSelected = lang == selectedLanguage
                        val label = if (lang == AppLanguage.SYSTEM) {
                            val sysResolved = AppLanguage.resolveEffective(AppLanguage.SYSTEM)
                            strings.systemDefaultWithResolved(sysResolved.nativeName)
                        } else {
                            lang.nativeName
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onLanguageChange(lang)
                                    showLanguageDialog = false
                                }
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    onLanguageChange(lang)
                                    showLanguageDialog = false
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = TetrisColors.AccentCyan,
                                    unselectedColor = TetrisColors.TextSecondary
                                )
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = label,
                                color = if (isSelected) TetrisColors.AccentCyan else TetrisColors.TextPrimary,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(strings.closeAction, color = TetrisColors.AccentCyan)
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

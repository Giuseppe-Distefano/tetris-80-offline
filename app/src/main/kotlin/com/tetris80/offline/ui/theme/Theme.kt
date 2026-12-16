package com.tetris80.offline.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TetrisColors {
    val Background = Color(0xFF0B0E14)
    val Surface = Color(0xFF131822)
    val SurfaceElevated = Color(0xFF1B2230)
    val Border = Color(0xFF273144)
    val GridLine = Color(0xFF1B2332)
    val TextPrimary = Color(0xFFF2F5FA)
    val TextSecondary = Color(0xFF8B97AD)
    val AccentCyan = Color(0xFF00E5FF)
    val AccentGold = Color(0xFFFFD600)
    val AccentDanger = Color(0xFFFF5252)
    val AccentSuccess = Color(0xFF00E676)

    fun tetrominoColor(id: Int): Color = when (id) {
        1 -> Color(0xFF00E5FF) // I - Electric Cyan
        2 -> Color(0xFFFFD600) // O - Amber Gold
        3 -> Color(0xFFB388FF) // T - Neon Violet
        4 -> Color(0xFF00E676) // S - Emerald Green
        5 -> Color(0xFFFF5252) // Z - Coral Red
        6 -> Color(0xFF448AFF) // J - Cobalt Blue
        7 -> Color(0xFFFF9100) // L - Tangerine Orange
        else -> Color.Transparent
    }
}

private val DarkPalette = darkColorScheme(
    primary = TetrisColors.AccentCyan,
    onPrimary = Color(0xFF051319),
    secondary = TetrisColors.AccentGold,
    onSecondary = Color(0xFF1A1500),
    background = TetrisColors.Background,
    onBackground = TetrisColors.TextPrimary,
    surface = TetrisColors.Surface,
    onSurface = TetrisColors.TextPrimary,
    surfaceVariant = TetrisColors.SurfaceElevated,
    onSurfaceVariant = TetrisColors.TextSecondary,
    error = TetrisColors.AccentDanger,
    outline = TetrisColors.Border
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Black,
        fontSize = 30.sp,
        letterSpacing = 2.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        letterSpacing = 1.sp
    )
)

@Composable
fun TetrisTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkPalette,
        typography = AppTypography,
        content = content
    )
}

object Formatters {
    private val italianLocale = Locale.ITALY
    private val numberFormat = NumberFormat.getIntegerInstance(italianLocale)

    fun score(value: Int): String = synchronized(numberFormat) {
        numberFormat.format(value)
    }

    fun duration(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        return if (hours > 0) {
            String.format(italianLocale, "%dh %02dm %02ds", hours, minutes, seconds)
        } else {
            String.format(italianLocale, "%02dm %02ds", minutes, seconds)
        }
    }

    fun compactTimer(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val minutes = safe / 60
        val seconds = safe % 60
        return String.format(italianLocale, "%02d:%02d", minutes, seconds)
    }

    fun dateTime(epochMs: Long): String {
        val fmt = SimpleDateFormat("dd MMM yyyy • HH:mm", italianLocale)
        return fmt.format(Date(epochMs))
    }

    fun levelDescription(level: Int): String = when {
        level <= 2 -> "Calmo"
        level <= 5 -> "Moderato"
        level <= 8 -> "Sostenuto"
        level <= 12 -> "Veloce"
        level <= 15 -> "Esperto"
        else -> "Estremo"
    }
}

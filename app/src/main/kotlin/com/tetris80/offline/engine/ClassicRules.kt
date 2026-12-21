package com.tetris80.offline.engine

/**
 * Regole classiche Nintendo Tetris (anni '80): tabella gravità, punteggi linee,
 * soft drop, avanzamento livelli e parametri di lock delay.
 */
object ClassicRules {
    const val MIN_START_LEVEL = 0
    const val MAX_START_LEVEL = 19
    const val LINES_PER_LEVEL = 10

    const val LOCK_DELAY_MS = 500L
    const val MAX_LOCK_RESETS = 8
    const val LINE_CLEAR_ANIM_MS = 160L
    const val SOFT_DROP_MAX_INTERVAL_MS = 160L
    const val SOFT_DROP_MIN_INTERVAL_MS = 55L
    const val SOFT_DROP_INTERVAL_MS = 95L
    const val MAX_FRAME_DELTA_MS = 100L

    /**
     * Calcola l'intervallo di caduta del Soft Drop in base all'intensità dello swipe
     * verso il basso (0.0 = discesa lenta controllata ~160 ms/riga, 1.0 = discesa rapida ~55 ms/riga).
     */
    fun softDropIntervalMs(intensity: Float): Long {
        val clamped = intensity.coerceIn(0f, 1f)
        val span = (SOFT_DROP_MAX_INTERVAL_MS - SOFT_DROP_MIN_INTERVAL_MS).toFloat()
        return (SOFT_DROP_MAX_INTERVAL_MS - span * clamped).toLong()
            .coerceIn(SOFT_DROP_MIN_INTERVAL_MS, SOFT_DROP_MAX_INTERVAL_MS)
    }

    /**
     * Intervallo di caduta naturale in millisecondi per riga, derivato dalla
     * tabella originale NES 60.0988 Hz.
     */
    fun gravityIntervalMs(level: Int): Long = when {
        level <= 0 -> 800L
        level == 1 -> 717L
        level == 2 -> 633L
        level == 3 -> 550L
        level == 4 -> 467L
        level == 5 -> 383L
        level == 6 -> 300L
        level == 7 -> 217L
        level == 8 -> 133L
        level == 9 -> 100L
        level in 10..12 -> 83L
        level in 13..15 -> 67L
        level in 16..18 -> 50L
        level in 19..28 -> 33L
        else -> 17L
    }

    /**
     * Punteggio classico anni '80: Base * (livello + 1).
     */
    fun lineClearScore(linesCleared: Int, level: Int): Int {
        val base = when (linesCleared) {
            1 -> 40
            2 -> 100
            3 -> 300
            4 -> 1200
            else -> 0
        }
        return base * (level.coerceAtLeast(0) + 1)
    }

    fun computeLevel(startLevel: Int, totalLinesCleared: Int): Int {
        val clampedStart = startLevel.coerceIn(MIN_START_LEVEL, MAX_START_LEVEL)
        return clampedStart + (totalLinesCleared.coerceAtLeast(0) / LINES_PER_LEVEL)
    }
}

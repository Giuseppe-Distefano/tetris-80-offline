package com.tetris80.offline.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Record di una partita conclusa (Game Over).
 * Memorizza la data di inizio e i secondi effettivi di gioco attivo.
 */
@Entity(
    tableName = "matches",
    indices = [
        Index(value = ["score"]),
        Index(value = ["startedAtEpochMs"])
    ]
)
data class MatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAtEpochMs: Long,
    val durationSeconds: Int,
    val score: Int,
    val startLevel: Int,
    val reachedLevel: Int,
    val linesCleared: Int,
    val tetrisCount: Int
)

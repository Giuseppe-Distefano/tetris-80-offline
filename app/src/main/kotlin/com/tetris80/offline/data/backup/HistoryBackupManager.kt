package com.tetris80.offline.data.backup

import com.tetris80.offline.data.db.MatchDao
import com.tetris80.offline.data.db.MatchEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class HistoryBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val matches: List<MatchBackupItem>
)

@Serializable
data class MatchBackupItem(
    val startedAtEpochMs: Long,
    val durationSeconds: Int,
    val score: Int,
    val startLevel: Int,
    val reachedLevel: Int,
    val linesCleared: Int,
    val tetrisCount: Int
)

data class ImportResult(
    val importedCount: Int,
    val skippedDuplicates: Int
)

/**
 * Serializzazione e importazione deduplicata dello storico partite in formato JSON.
 */
object HistoryBackupCodec {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(matches: List<MatchEntity>, exportedAtEpochMs: Long = System.currentTimeMillis()): String {
        val payload = HistoryBackupPayload(
            schemaVersion = 1,
            exportedAtEpochMs = exportedAtEpochMs,
            matches = matches.map {
                MatchBackupItem(
                    startedAtEpochMs = it.startedAtEpochMs,
                    durationSeconds = it.durationSeconds,
                    score = it.score,
                    startLevel = it.startLevel,
                    reachedLevel = it.reachedLevel,
                    linesCleared = it.linesCleared,
                    tetrisCount = it.tetrisCount
                )
            }
        )
        return json.encodeToString(payload)
    }

    fun decode(rawJson: String): List<MatchEntity> {
        val payload = json.decodeFromString<HistoryBackupPayload>(rawJson)
        return payload.matches.map {
            MatchEntity(
                startedAtEpochMs = it.startedAtEpochMs,
                durationSeconds = it.durationSeconds.coerceAtLeast(0),
                score = it.score.coerceAtLeast(0),
                startLevel = it.startLevel.coerceAtLeast(0),
                reachedLevel = it.reachedLevel.coerceAtLeast(it.startLevel.coerceAtLeast(0)),
                linesCleared = it.linesCleared.coerceAtLeast(0),
                tetrisCount = it.tetrisCount.coerceAtLeast(0)
            )
        }
    }
}

class HistoryBackupManager(private val matchDao: MatchDao) {

    suspend fun exportJson(): String {
        val all = matchDao.getAllSnapshot()
        return HistoryBackupCodec.encode(all)
    }

    suspend fun importJson(rawJson: String): ImportResult {
        val decoded = HistoryBackupCodec.decode(rawJson)
        var imported = 0
        var skipped = 0
        for (match in decoded) {
            val existing = matchDao.countBySignature(
                startedAt = match.startedAtEpochMs,
                durationSeconds = match.durationSeconds,
                score = match.score
            )
            if (existing == 0) {
                matchDao.insert(match)
                imported++
            } else {
                skipped++
            }
        }
        return ImportResult(importedCount = imported, skippedDuplicates = skipped)
    }
}

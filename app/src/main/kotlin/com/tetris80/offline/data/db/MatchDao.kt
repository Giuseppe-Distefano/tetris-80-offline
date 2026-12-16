package com.tetris80.offline.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(match: MatchEntity): Long

    @Query("SELECT * FROM matches ORDER BY startedAtEpochMs DESC")
    fun observeAllByRecent(): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches ORDER BY score DESC, startedAtEpochMs DESC")
    fun observeAllByScore(): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches ORDER BY durationSeconds DESC, startedAtEpochMs DESC")
    fun observeAllByDuration(): Flow<List<MatchEntity>>

    @Query("SELECT MAX(score) FROM matches")
    fun observeBestScore(): Flow<Int?>

    @Query("SELECT * FROM matches ORDER BY startedAtEpochMs ASC")
    suspend fun getAllSnapshot(): List<MatchEntity>

    @Query(
        "SELECT COUNT(*) FROM matches WHERE startedAtEpochMs = :startedAt AND durationSeconds = :durationSeconds AND score = :score"
    )
    suspend fun countBySignature(startedAt: Long, durationSeconds: Int, score: Int): Int

    @Query("DELETE FROM matches WHERE id = :id")
    suspend fun deleteById(id: Long)
}

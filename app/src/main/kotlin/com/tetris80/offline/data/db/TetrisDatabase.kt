package com.tetris80.offline.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [MatchEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TetrisDatabase : RoomDatabase() {
    abstract fun matchDao(): MatchDao

    companion object {
        @Volatile
        private var INSTANCE: TetrisDatabase? = null

        fun getInstance(context: Context): TetrisDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TetrisDatabase::class.java,
                    "tetris_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

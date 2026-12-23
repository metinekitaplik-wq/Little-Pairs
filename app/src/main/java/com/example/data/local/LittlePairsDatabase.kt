package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [DeckEntity::class, CardEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LittlePairsDatabase : RoomDatabase() {
    abstract fun dao(): LittlePairsDao

    companion object {
        @Volatile
        private var INSTANCE: LittlePairsDatabase? = null

        fun getInstance(context: Context): LittlePairsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LittlePairsDatabase::class.java,
                    "little_pairs.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

package com.khaterak.app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.khaterak.app.data.local.entity.JournalEntryEntity

@Database(
    entities = [JournalEntryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class KhaterakDatabase : RoomDatabase() {
    abstract fun journalDao(): JournalDao
}

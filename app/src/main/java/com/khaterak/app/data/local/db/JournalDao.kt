package com.khaterak.app.data.local.db

import androidx.room.*
import com.khaterak.app.data.local.entity.JournalEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries ORDER BY timestamp DESC")
    fun getAllEntries(): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_entries ORDER BY timestamp DESC")
    suspend fun getAllEntriesSync(): List<JournalEntryEntity>

    @Query("SELECT * FROM journal_entries WHERE jalaliMonth = :month AND jalaliDay = :day AND jalaliYear < :currentYear")
    fun getOnThisDayEntries(month: Int, day: Int, currentYear: Int): Flow<List<JournalEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: JournalEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<JournalEntryEntity>)

    @Delete
    suspend fun deleteEntry(entry: JournalEntryEntity)
}

package com.khaterak.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val timestamp: Long,
    val jalaliYear: Int,
    val jalaliMonth: Int,
    val jalaliDay: Int,
    val mood: String,
    val tagsCsv: String,
    val photoUrisCsv: String,
    val voiceMemoPath: String? = null,
    val locationLabel: String? = null
) {
    fun getPhotoUriList(): List<String> =
        photoUrisCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }

    fun getTagList(): List<String> =
        tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

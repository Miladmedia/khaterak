package com.khaterak.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.khaterak.app.core.calendar.JalaliDateConverter
import com.khaterak.app.core.designsystem.KhaterakTheme
import com.khaterak.app.data.local.entity.JournalEntryEntity
import com.khaterak.app.data.summary.DailyNarrativeComposer
import com.khaterak.app.data.summary.DailySignalsBundle
import com.khaterak.app.ui.screens.editor.EditorScreen
import com.khaterak.app.ui.screens.home.HomeScreen
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val composer = DailyNarrativeComposer()
        val sampleDraft = composer.composeDraft(
            DailySignalsBundle(
                calendarEvents = listOf("جلسه با محمد"),
                eveningPlaceHint = "هیأت",
                capturedPhotoUris = listOf("content://media/external/images/media/1"),
                photoPeopleHint = "دخترت",
                drivingMinutes = 45,
                listenedArtist = "علیرضا قربانی"
            )
        )

        setContent {
            KhaterakTheme {
                var isEditing by remember { mutableStateOf(false) }
                var draftText by remember { mutableStateOf("") }
                var entries by remember { mutableStateOf(listOf<JournalEntryEntity>()) }

                if (isEditing) {
                    EditorScreen(
                        initialContent = draftText,
                        onSave = { title, content, mood, tags ->
                            val jDate = JalaliDateConverter.fromGregorian(LocalDate.now())
                            entries = listOf(
                                JournalEntryEntity(
                                    id = (entries.size + 1).toLong(),
                                    title = title,
                                    content = content,
                                    timestamp = System.currentTimeMillis(),
                                    jalaliYear = jDate.year,
                                    jalaliMonth = jDate.month,
                                    jalaliDay = jDate.day,
                                    mood = mood,
                                    tagsCsv = tags.joinToString(","),
                                    photoUrisCsv = ""
                                )
                            ) + entries
                            isEditing = false
                        },
                        onBack = { isEditing = false }
                    )
                } else {
                    HomeScreen(
                        suggestion = sampleDraft,
                        recentEntries = entries,
                        onAcceptDraft = { generated ->
                            draftText = generated
                            isEditing = true
                        },
                        onNewBlankEntry = {
                            draftText = ""
                            isEditing = true
                        },
                        onTemplateClick = { template ->
                            draftText = when (template) {
                                "سه نکته امروز" -> "۱. یک لحظه خوب امروز:\n\n۲. یک درس یا چالش کوچک:\n\n۳. چیزی که بابتش قدردانم:\n"
                                "حس و حال لحظه‌ای" -> "الان چه حسی دارم؟\n"
                                "داستان یک عکس" -> "پشت این قاب چه اتفاقی افتاد؟\n"
                                else -> ""
                            }
                            isEditing = true
                        }
                    )
                }
            }
        }
    }
}

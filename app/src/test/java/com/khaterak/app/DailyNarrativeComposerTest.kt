package com.khaterak.app

import com.khaterak.app.core.calendar.JalaliDateConverter
import com.khaterak.app.data.summary.DailyNarrativeComposer
import com.khaterak.app.data.summary.DailySignalsBundle
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailyNarrativeComposerTest {

    @Test
    fun composeDraft_includesAllSignalsInPersian() {
        val composer = DailyNarrativeComposer()
        val draft = composer.composeDraft(
            DailySignalsBundle(
                calendarEvents = listOf("جلسه با محمد"),
                eveningPlaceHint = "هیأت",
                capturedPhotoUris = listOf("uri1"),
                photoPeopleHint = "دخترت",
                drivingMinutes = 40,
                listenedArtist = "علیرضا قربانی"
            )
        )

        assertTrue(draft.generatedNarrative.contains("جلسه با محمد"))
        assertTrue(draft.generatedNarrative.contains("هیأت"))
        assertTrue(draft.generatedNarrative.contains("دخترت"))
        assertTrue(draft.generatedNarrative.contains("علیرضا قربانی"))
    }

    @Test
    fun jalaliConverter_convertsDateProperly() {
        val jalali = JalaliDateConverter.fromGregorian(LocalDate.of(2026, 3, 21))
        assertTrue(jalali.year == 1405)
        assertTrue(jalali.month == 1)
        assertTrue(jalali.day == 1)
    }
}

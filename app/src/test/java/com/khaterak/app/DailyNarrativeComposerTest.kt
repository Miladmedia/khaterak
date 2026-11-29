package com.khaterak.app

import com.khaterak.app.core.calendar.JalaliDateConverter
import com.khaterak.app.data.summary.DailyNarrativeComposer
import com.khaterak.app.data.summary.DailySignalsBundle
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailyNarrativeComposerTest {

    @Test
    fun composeDraft_usesRealCollectedSignals() {
        val composer = DailyNarrativeComposer()
        val draft = composer.composeDraft(
            DailySignalsBundle(
                calendarEvents = listOf("جلسه کاری"),
                capturedPhotoUris = listOf("content://media/1", "content://media/2"),
                locationPlaceName = "بهشهر",
                listenedTrackTitle = "سمفونی خرمشهر"
            )
        )

        assertTrue(draft.hasRealSignals)
        assertTrue(draft.generatedNarrative.contains("جلسه کاری"))
        assertTrue(draft.generatedNarrative.contains("بهشهر"))
        assertTrue(draft.generatedNarrative.contains("سمفونی خرمشهر"))
    }

    @Test
    fun jalaliConverter_convertsDateProperly() {
        val jalali = JalaliDateConverter.fromGregorian(LocalDate.of(2026, 3, 21))
        assertTrue(jalali.year == 1405)
        assertTrue(jalali.month == 1)
        assertTrue(jalali.day == 1)
    }
}

package com.khaterak.app.data.summary

import com.khaterak.app.core.calendar.JalaliDate

data class DailySignalsBundle(
    val calendarEvents: List<String> = emptyList(),
    val capturedPhotoUris: List<String> = emptyList(),
    val locationPlaceName: String? = null,
    val listenedTrackTitle: String? = null
)

data class DailyDraftSuggestion(
    val generatedNarrative: String,
    val attachedPhotos: List<String>,
    val detectedEventsCount: Int,
    val detectedLocation: String?,
    val hasRealSignals: Boolean
)

class DailyNarrativeComposer {

    fun composeDraft(signals: DailySignalsBundle): DailyDraftSuggestion {
        val sentences = mutableListOf<String>()

        if (signals.calendarEvents.isNotEmpty()) {
            val eventsText = if (signals.calendarEvents.size == 1) {
                "امروز برنامه «${signals.calendarEvents.first()}» رو در تقویمت داشتی."
            } else {
                "امروز برنامه‌هایی مثل «${signals.calendarEvents.take(2).joinToString("» و «")}» رو پشت سر گذاشتی."
            }
            sentences.add(eventsText)
        }

        if (!signals.locationPlaceName.isNullOrBlank()) {
            sentences.add("در محدوده «${signals.locationPlaceName}» حضور داشتی.")
        }

        if (signals.capturedPhotoUris.isNotEmpty()) {
            val countFa = JalaliDate.toPersianDigits(signals.capturedPhotoUris.size)
            val photoText = if (signals.capturedPhotoUris.size == 1) {
                "امروز یک عکس جدید هم در گالری ثبت کردی که می‌تونی به این خاطره ضمیمه کنی."
            } else {
                "امروز $countFa عکس به یادگار ثبت کردی؛ بهترین‌هاش رو برای موندگار شدن انتخاب کن."
            }
            sentences.add(photoText)
        }

        if (!signals.listenedTrackTitle.isNullOrBlank()) {
            sentences.add("قطعه «${signals.listenedTrackTitle}» هم همراه لحظه‌های امروزت بود.")
        }

        val hasSignals = sentences.isNotEmpty()
        val finalDraft = if (!hasSignals) {
            "امروز هنوز رویداد یا عکس جدیدی ثبت نشده یا مجوز دسترسی داده نشده؛ دوست داری کدوم لحظه امروز رو با قلم خودت بنویسی؟"
        } else {
            sentences.joinToString(" ")
        }

        return DailyDraftSuggestion(
            generatedNarrative = finalDraft,
            attachedPhotos = signals.capturedPhotoUris,
            detectedEventsCount = signals.calendarEvents.size,
            detectedLocation = signals.locationPlaceName,
            hasRealSignals = hasSignals
        )
    }
}

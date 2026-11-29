package com.khaterak.app.data.summary

data class DailySignalsBundle(
    val calendarEvents: List<String> = emptyList(),
    val capturedPhotoUris: List<String> = emptyList(),
    val photoPeopleHint: String? = null,
    val listenedTrackTitle: String? = null,
    val listenedArtist: String? = null,
    val albumArtUri: String? = null,
    val drivingMinutes: Int = 0,
    val eveningPlaceHint: String? = null
)

data class DailyDraftSuggestion(
    val generatedNarrative: String,
    val attachedPhotos: List<String>,
    val musicTitle: String?,
    val musicArtist: String?,
    val albumArtUri: String?
)

class DailyNarrativeComposer {

    fun composeDraft(signals: DailySignalsBundle): DailyDraftSuggestion {
        val sentences = mutableListOf<String>()

        val firstEvent = signals.calendarEvents.firstOrNull()
        if (firstEvent != null && signals.eveningPlaceHint != null) {
            sentences.add("امروز «$firstEvent» داشتی، شب هم که ${signals.eveningPlaceHint} بودی.")
        } else if (firstEvent != null) {
            sentences.add("امروز برنامه «$firstEvent» رو پشت سر گذاشتی.")
        } else if (signals.eveningPlaceHint != null) {
            sentences.add("امشب سری به ${signals.eveningPlaceHint} زدی.")
        }

        if (signals.capturedPhotoUris.isNotEmpty()) {
            val photoText = when {
                signals.photoPeopleHint != null -> "یه عکس خوب هم از ${signals.photoPeopleHint} گرفتی."
                signals.capturedPhotoUris.size == 1 -> "امروز یه لحظه قشنگ رو با دوربینت ثبت کردی."
                else -> "امروز ${signals.capturedPhotoUris.size} تا عکس به یادگار گرفتی."
            }
            sentences.add(photoText)
        }

        val drivingPart = if (signals.drivingMinutes >= 30) "کلی هم رانندگی کردی" else null
        val musicPart = if (signals.listenedArtist != null) {
            if (signals.listenedTrackTitle != null) {
                "به قطعه «${signals.listenedTrackTitle}» از ${signals.listenedArtist} گوش دادی"
            } else {
                "به ترانه‌های ${signals.listenedArtist} گوش دادی"
            }
        } else null

        when {
            drivingPart != null && musicPart != null -> sentences.add("$drivingPart و $musicPart.")
            drivingPart != null -> sentences.add("$drivingPart.")
            musicPart != null -> sentences.add("امروز $musicPart.")
        }

        val finalDraft = if (sentences.isEmpty()) {
            "امروز هم گذشت؛ دوست داری کدوم لحظه‌اش رو برای همیشه نگه داری؟"
        } else {
            sentences.joinToString(" ")
        }

        return DailyDraftSuggestion(
            generatedNarrative = finalDraft,
            attachedPhotos = signals.capturedPhotoUris,
            musicTitle = signals.listenedTrackTitle,
            musicArtist = signals.listenedArtist,
            albumArtUri = signals.albumArtUri
        )
    }
}

package com.khaterak.app.data.signals

import android.Manifest
import android.annotation.SuppressLint
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.LocationManager
import android.os.Build
import android.provider.CalendarContract
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import com.khaterak.app.data.summary.DailySignalsBundle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

class RealDeviceSignalsCollector(private val context: Context) {

    suspend fun collectTodaySignals(
        useCalendar: Boolean,
        useGallery: Boolean,
        useLocation: Boolean
    ): DailySignalsBundle = withContext(Dispatchers.IO) {
        val startOfDayMillis = LocalDate.now()
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val endOfDayMillis = startOfDayMillis + 86_400_000L

        val events = if (useCalendar && hasPermission(Manifest.permission.READ_CALENDAR)) {
            queryTodayCalendarEvents(startOfDayMillis, endOfDayMillis)
        } else emptyList()

        val photos = if (useGallery && hasGalleryPermission()) {
            queryTodayPhotos(startOfDayMillis)
        } else emptyList()

        val locationName = if (useLocation && hasLocationPermission()) {
            queryLastKnownPlaceName()
        } else null

        val recentAudio = if (useGallery && hasAudioPermission()) {
            queryRecentAudioTitle()
        } else null

        DailySignalsBundle(
            calendarEvents = events,
            capturedPhotoUris = photos,
            locationPlaceName = locationName,
            listenedTrackTitle = recentAudio
        )
    }

    private fun hasPermission(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    private fun hasGalleryPermission(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            hasPermission(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            hasPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

    private fun hasAudioPermission(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            hasPermission(Manifest.permission.READ_MEDIA_AUDIO)
        } else {
            hasPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

    private fun hasLocationPermission(): Boolean =
        hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ||
            hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)

    private fun queryTodayCalendarEvents(startMillis: Long, endMillis: Long): List<String> {
        val result = mutableListOf<String>()
        val projection = arrayOf(CalendarContract.Instances.TITLE)
        val uriBuilder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(uriBuilder, startMillis)
        ContentUris.appendId(uriBuilder, endMillis)

        runCatching {
            context.contentResolver.query(
                uriBuilder.build(),
                projection,
                null,
                null,
                "${CalendarContract.Instances.BEGIN} ASC"
            )?.use { cursor ->
                val titleIdx = cursor.getColumnIndex(CalendarContract.Instances.TITLE)
                while (cursor.moveToNext() && result.size < 4) {
                    val title = cursor.getString(titleIdx)?.trim()
                    if (!title.isNullOrEmpty() && !title.contains("تعطیل")) {
                        result.add(title)
                    }
                }
            }
        }
        return result
    }

    private fun queryTodayPhotos(startOfDayMillis: Long): List<String> {
        val uris = mutableListOf<String>()
        val startSeconds = startOfDayMillis / 1000L
        val projection = arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.DATE_ADDED)
        val selection = "${MediaStore.Images.Media.DATE_ADDED} >= ?"
        val selectionArgs = arrayOf(startSeconds.toString())

        runCatching {
            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                "${MediaStore.Images.Media.DATE_ADDED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                while (cursor.moveToNext() && uris.size < 6) {
                    val id = cursor.getLong(idCol)
                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        id
                    )
                    uris.add(contentUri.toString())
                }
            }
        }
        return uris
    }

    private fun queryRecentAudioTitle(): String? {
        val projection = arrayOf(MediaStore.Audio.Media.TITLE)
        runCatching {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                "${MediaStore.Audio.Media.IS_MUSIC} != 0",
                null,
                "${MediaStore.Audio.Media.DATE_ADDED} DESC"
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    return cursor.getString(0)?.takeIf { it.isNotBlank() }
                }
            }
        }
        return null
    }

    @SuppressLint("MissingPermission")
    private fun queryLastKnownPlaceName(): String? {
        return runCatching {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val providers = lm.getProviders(true)
            var bestLocation = providers.mapNotNull { lm.getLastKnownLocation(it) }
                .maxByOrNull { it.time }

            if (bestLocation != null) {
                val geocoder = Geocoder(context, Locale("fa", "IR"))
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(bestLocation.latitude, bestLocation.longitude, 1)
                val addr = addresses?.firstOrNull()
                addr?.subLocality ?: addr?.locality ?: addr?.adminArea
            } else null
        }.getOrNull()
    }
}

package com.khaterak.app.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.khaterak.app.core.designsystem.AppBackgroundStyle
import com.khaterak.app.core.designsystem.AppColorPalette
import com.khaterak.app.core.designsystem.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "khaterak_settings")

data class UserSettings(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val colorPalette: AppColorPalette = AppColorPalette.KRAFT_WARM,
    val backgroundStyle: AppBackgroundStyle = AppBackgroundStyle.AURORA_MIST,
    val fontScale: Float = 1.0f,
    val enableCalendarSignal: Boolean = true,
    val enableGallerySignal: Boolean = true,
    val enableLocationSignal: Boolean = true,
    val enableBiometricLock: Boolean = false
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COLOR_PALETTE = stringPreferencesKey("color_palette")
        val BACKGROUND_STYLE = stringPreferencesKey("background_style")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val ENABLE_CALENDAR = booleanPreferencesKey("enable_calendar")
        val ENABLE_GALLERY = booleanPreferencesKey("enable_gallery")
        val ENABLE_LOCATION = booleanPreferencesKey("enable_location")
        val ENABLE_BIOMETRIC = booleanPreferencesKey("enable_biometric")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() } ?: AppThemeMode.SYSTEM,
            colorPalette = prefs[Keys.COLOR_PALETTE]?.let { runCatching { AppColorPalette.valueOf(it) }.getOrNull() } ?: AppColorPalette.KRAFT_WARM,
            backgroundStyle = prefs[Keys.BACKGROUND_STYLE]?.let { runCatching { AppBackgroundStyle.valueOf(it) }.getOrNull() } ?: AppBackgroundStyle.AURORA_MIST,
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            enableCalendarSignal = prefs[Keys.ENABLE_CALENDAR] ?: true,
            enableGallerySignal = prefs[Keys.ENABLE_GALLERY] ?: true,
            enableLocationSignal = prefs[Keys.ENABLE_LOCATION] ?: true,
            enableBiometricLock = prefs[Keys.ENABLE_BIOMETRIC] ?: false
        )
    }

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateColorPalette(palette: AppColorPalette) {
        context.dataStore.edit { it[Keys.COLOR_PALETTE] = palette.name }
    }

    suspend fun updateBackgroundStyle(style: AppBackgroundStyle) {
        context.dataStore.edit { it[Keys.BACKGROUND_STYLE] = style.name }
    }

    suspend fun updateFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale }
    }

    suspend fun updateSignalToggle(calendar: Boolean? = null, gallery: Boolean? = null, location: Boolean? = null) {
        context.dataStore.edit { prefs ->
            calendar?.let { prefs[Keys.ENABLE_CALENDAR] = it }
            gallery?.let { prefs[Keys.ENABLE_GALLERY] = it }
            location?.let { prefs[Keys.ENABLE_LOCATION] = it }
        }
    }

    suspend fun updateBiometricLock(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ENABLE_BIOMETRIC] = enabled }
    }
}

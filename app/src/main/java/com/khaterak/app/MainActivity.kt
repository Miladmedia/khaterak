package com.khaterak.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.khaterak.app.core.calendar.JalaliDateConverter
import com.khaterak.app.core.designsystem.*
import com.khaterak.app.core.security.BiometricLockHelper
import com.khaterak.app.data.local.datastore.SettingsRepository
import com.khaterak.app.data.local.datastore.UserSettings
import com.khaterak.app.data.local.entity.JournalEntryEntity
import com.khaterak.app.data.signals.RealDeviceSignalsCollector
import com.khaterak.app.data.summary.DailyDraftSuggestion
import com.khaterak.app.data.summary.DailyNarrativeComposer
import com.khaterak.app.data.summary.DailySignalsBundle
import com.khaterak.app.ui.screens.editor.EditorScreen
import com.khaterak.app.ui.screens.home.HomeScreen
import com.khaterak.app.ui.screens.settings.SettingsScreen
import com.khaterak.app.ui.screens.timeline.BrowseMemoriesScreen
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class MainTab(val title: String) {
    HOME("خانه"),
    BROWSE("مرور خاطرات"),
    SETTINGS("تنظیمات")
}

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as KhaterakApplication
        val journalDao = app.database.journalDao()
        val settingsRepo = SettingsRepository(this)
        val signalsCollector = RealDeviceSignalsCollector(this)
        val narrativeComposer = DailyNarrativeComposer()

        setContent {
            val scope = rememberCoroutineScope()
            val settings by settingsRepo.settingsFlow.collectAsState(initial = UserSettings())
            val allEntries by journalDao.getAllEntries().collectAsState(initial = emptyList())

            var isUnlocked by remember { mutableStateOf(false) }
            var lockChecked by remember { mutableStateOf(false) }

            LaunchedEffect(settings.enableBiometricLock) {
                if (!lockChecked) {
                    lockChecked = true
                    if (settings.enableBiometricLock && BiometricLockHelper.canAuthenticate(this@MainActivity)) {
                        BiometricLockHelper.authenticate(
                            activity = this@MainActivity,
                            onSuccess = { isUnlocked = true },
                            onError = { isUnlocked = false }
                        )
                    } else {
                        isUnlocked = true
                    }
                }
            }

            val isDark = when (settings.themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }

            KhaterakTheme(
                themeMode = settings.themeMode,
                palette = settings.colorPalette,
                fontScale = settings.fontScale
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // پس‌زمینه مدرن مات و محو در کل برنامه
                    ModernBlurredWallpaper(
                        style = settings.backgroundStyle,
                        isDark = isDark
                    )

                    if (settings.enableBiometricLock && !isUnlocked) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            FloatingGlassCard(modifier = Modifier.padding(24.dp)) {
                                Icon(Icons.Rounded.Lock, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                                Spacer(Modifier.height(12.dp))
                                Text("دفترچه خاطرک قفل است", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = {
                                    BiometricLockHelper.authenticate(
                                        activity = this@MainActivity,
                                        onSuccess = { isUnlocked = true },
                                        onError = {}
                                    )
                                }) {
                                    Text("باز کردن با اثر انگشت / رمز")
                                }
                            }
                        }
                    } else {
                        var currentTab by remember { mutableStateOf(MainTab.HOME) }
                        var isEditing by remember { mutableStateOf(false) }
                        var draftText by remember { mutableStateOf("") }
                        var draftPhotos by remember { mutableStateOf<List<String>>(emptyList()) }
                        var suggestion by remember {
                            mutableStateOf(narrativeComposer.composeDraft(DailySignalsBundle()))
                        }

                        suspend fun refreshRealSignals() {
                            val bundle = signalsCollector.collectTodaySignals(
                                useCalendar = settings.enableCalendarSignal,
                                useGallery = settings.enableGallerySignal,
                                useLocation = settings.enableLocationSignal
                            )
                            suggestion = narrativeComposer.composeDraft(bundle)
                        }

                        LaunchedEffect(
                            settings.enableCalendarSignal,
                            settings.enableGallerySignal,
                            settings.enableLocationSignal
                        ) {
                            refreshRealSignals()
                        }

                        if (isEditing) {
                            EditorScreen(
                                initialContent = draftText,
                                initialPhotos = draftPhotos,
                                onSave = { title, content, mood, tags, photoUris, voicePath ->
                                    scope.launch {
                                        val jDate = JalaliDateConverter.fromGregorian(LocalDate.now())
                                        journalDao.insertEntry(
                                            JournalEntryEntity(
                                                title = title,
                                                content = content,
                                                timestamp = System.currentTimeMillis(),
                                                jalaliYear = jDate.year,
                                                jalaliMonth = jDate.month,
                                                jalaliDay = jDate.day,
                                                mood = mood,
                                                tagsCsv = tags.joinToString(","),
                                                photoUrisCsv = photoUris.joinToString("|"),
                                                voiceMemoPath = voicePath,
                                                locationLabel = suggestion.detectedLocation
                                            )
                                        )
                                        isEditing = false
                                    }
                                },
                                onBack = { isEditing = false }
                            )
                        } else {
                            Scaffold(
                                containerColor = Color.Transparent,
                                bottomBar = {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        tonalElevation = 8.dp
                                    ) {
                                        MainTab.entries.forEach { tab ->
                                            NavigationBarItem(
                                                selected = currentTab == tab,
                                                onClick = { currentTab = tab },
                                                icon = {
                                                    Icon(
                                                        imageVector = when (tab) {
                                                            MainTab.HOME -> Icons.Rounded.Home
                                                            MainTab.BROWSE -> Icons.Rounded.AutoStories
                                                            MainTab.SETTINGS -> Icons.Rounded.Settings
                                                        },
                                                        contentDescription = tab.title
                                                    )
                                                },
                                                label = { Text(tab.title) }
                                            )
                                        }
                                    }
                                }
                            ) { padding ->
                                Box(modifier = Modifier.padding(bottom = padding.calculateBottomPadding())) {
                                    when (currentTab) {
                                        MainTab.HOME -> HomeScreen(
                                            suggestion = suggestion,
                                            entries = allEntries,
                                            onRefreshSignals = { scope.launch { refreshRealSignals() } },
                                            onAcceptDraft = { text, photos ->
                                                draftText = text
                                                draftPhotos = photos
                                                isEditing = true
                                            },
                                            onNewBlankEntry = {
                                                draftText = ""
                                                draftPhotos = emptyList()
                                                isEditing = true
                                            },
                                            onTemplateClick = { template ->
                                                draftText = when (template) {
                                                    "سه نکته امروز" -> "۱. یک لحظه خوب امروز:\n\n۲. یک درس یا چالش کوچک:\n\n۳. چیزی که بابتش قدردانم:\n"
                                                    "حس و حال لحظه‌ای" -> "الان چه حسی دارم؟\n"
                                                    "داستان یک عکس" -> "پشت این قاب چه اتفاقی افتاد؟\n"
                                                    else -> ""
                                                }
                                                draftPhotos = emptyList()
                                                isEditing = true
                                            },
                                            onEntryClick = { currentTab = MainTab.BROWSE }
                                        )

                                        MainTab.BROWSE -> BrowseMemoriesScreen(
                                            entries = allEntries,
                                            onDeleteEntry = { entry ->
                                                scope.launch { journalDao.deleteEntry(entry) }
                                            }
                                        )

                                        MainTab.SETTINGS -> SettingsScreen(
                                            settings = settings,
                                            allEntries = allEntries,
                                            onThemeModeChange = { scope.launch { settingsRepo.updateThemeMode(it) } },
                                            onPaletteChange = { scope.launch { settingsRepo.updateColorPalette(it) } },
                                            onBackgroundChange = { scope.launch { settingsRepo.updateBackgroundStyle(it) } },
                                            onFontScaleChange = { scope.launch { settingsRepo.updateFontScale(it) } },
                                            onSignalToggle = { cal, gal, loc ->
                                                scope.launch { settingsRepo.updateSignalToggle(cal, gal, loc) }
                                            },
                                            onBiometricToggle = { enabled ->
                                                scope.launch {
                                                    settingsRepo.updateBiometricLock(enabled)
                                                    if (enabled) isUnlocked = true
                                                }
                                            },
                                            onRestoreBackupEntries = { restored ->
                                                scope.launch { journalDao.insertAll(restored) }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.khaterak.app.ui.screens.settings

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.khaterak.app.core.calendar.JalaliDate
import com.khaterak.app.core.designsystem.*
import com.khaterak.app.data.backup.BackupAndKeepsakeManager
import com.khaterak.app.data.local.datastore.UserSettings
import com.khaterak.app.data.local.entity.JournalEntryEntity
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    allEntries: List<JournalEntryEntity>,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onPaletteChange: (AppColorPalette) -> Unit,
    onBackgroundChange: (AppBackgroundStyle) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onSignalToggle: (calendar: Boolean?, gallery: Boolean?, location: Boolean?) -> Unit,
    onBiometricToggle: (Boolean) -> Unit,
    onRestoreBackupEntries: (List<JournalEntryEntity>) -> Unit
) {
    val context = LocalContext.current
    var backupMessage by remember { mutableStateOf<String?>(null) }

    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText()
                if (text != null) {
                    val parsed = BackupAndKeepsakeManager.parseBackupJson(text)
                    onRestoreBackupEntries(parsed)
                    backupMessage = "${JalaliDate.toPersianDigits(parsed.size)} خاطره با موفقیت بازیابی شد."
                }
            }.onFailure {
                backupMessage = "فایل پشتیبان معتبر نبود."
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text(
                text = "تنظیمات و شخصی‌سازی",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // ۱. حالت تم (روز / شب / سیستم)
        item {
            FloatingGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Brightness6, null, tint = MaterialTheme.colorScheme.primary)
                    Text("حالت نمایش", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(12.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    AppThemeMode.entries.forEachIndexed { idx, mode ->
                        SegmentedButton(
                            selected = settings.themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            shape = SegmentedButtonDefaults.itemShape(idx, AppThemeMode.entries.size),
                            label = { Text(mode.title, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
            }
        }

        // ۲. پالت رنگی و پس‌زمینه مات مدرن
        item {
            FloatingGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Palette, null, tint = MaterialTheme.colorScheme.primary)
                    Text("پالت رنگی و پس‌زمینه شیشه‌ای", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppColorPalette.entries) { palette ->
                        FilterChip(
                            selected = settings.colorPalette == palette,
                            onClick = { onPaletteChange(palette) },
                            label = { Text(palette.title) },
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("طرح پس‌زمینه محو:", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppBackgroundStyle.entries) { bg ->
                        FilterChip(
                            selected = settings.backgroundStyle == bg,
                            onClick = { onBackgroundChange(bg) },
                            label = { Text(bg.title) },
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }
            }
        }

        // ۳. اندازه فونت و پیش‌نمایش زنده
        item {
            FloatingGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.FormatSize, null, tint = MaterialTheme.colorScheme.primary)
                        Text("اندازه قلم نوشته‌ها", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "${JalaliDate.toPersianDigits((settings.fontScale * 100).roundToInt())}٪",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Slider(
                    value = settings.fontScale,
                    onValueChange = { onFontScaleChange(it) },
                    valueRange = 0.85f..1.35f,
                    steps = 4
                )

                Text(
                    text = "نمونه متن: امروز هوای دلپذیری بود و این لحظه در خاطرک ماندگار شد.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        // ۴. حریم خصوصی و دسترسی‌های پیشنهاد هوشمند
        item {
            FloatingGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Security, null, tint = MaterialTheme.colorScheme.primary)
                    Text("حریم خصوصی و سیگنال‌های هوشمند", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(10.dp))

                SettingSwitchRow(
                    title = "خواندن رویدادهای تقویم امروز",
                    checked = settings.enableCalendarSignal,
                    onCheckedChange = { onSignalToggle(it, null, null) }
                )
                SettingSwitchRow(
                    title = "پیشنهاد عکس‌های گرفته‌شده امروز",
                    checked = settings.enableGallerySignal,
                    onCheckedChange = { onSignalToggle(null, it, null) }
                )
                SettingSwitchRow(
                    title = "تشخیص نام مکان از GPS",
                    checked = settings.enableLocationSignal,
                    onCheckedChange = { onSignalToggle(null, null, it) }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                SettingSwitchRow(
                    title = "قفل ورود با اثر انگشت / رمز گوشی",
                    checked = settings.enableBiometricLock,
                    onCheckedChange = onBiometricToggle
                )
            }
        }

        // ۵. پشتیبان‌گیری و بازیابی آفلاین
        item {
            FloatingGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Backup, null, tint = MaterialTheme.colorScheme.primary)
                    Text("پشتیبان‌گیری آفلاین (JSON)", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            val file = BackupAndKeepsakeManager.exportBackupJson(context, allEntries)
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/json"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "ذخیره فایل پشتیبان خاطرک"))
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("خروجی بکاپ")
                    }

                    OutlinedButton(
                        onClick = { restoreLauncher.launch(arrayOf("application/json", "*/*")) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("بازیابی فایل")
                    }
                }

                if (backupMessage != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(backupMessage!!, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

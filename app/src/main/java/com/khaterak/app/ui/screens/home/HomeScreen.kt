package com.khaterak.app.ui.screens.home

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.khaterak.app.core.calendar.JalaliDate
import com.khaterak.app.core.calendar.JalaliDateConverter
import com.khaterak.app.core.designsystem.FloatingGlassCard
import com.khaterak.app.data.backup.BackupAndKeepsakeManager
import com.khaterak.app.data.local.entity.JournalEntryEntity
import com.khaterak.app.data.summary.DailyDraftSuggestion
import java.time.LocalDate

@Composable
fun HomeScreen(
    suggestion: DailyDraftSuggestion,
    entries: List<JournalEntryEntity>,
    onRefreshSignals: () -> Unit,
    onAcceptDraft: (String, List<String>) -> Unit,
    onNewBlankEntry: () -> Unit,
    onTemplateClick: (String) -> Unit,
    onEntryClick: (JournalEntryEntity) -> Unit
) {
    val context = LocalContext.current
    val todayJalali = remember { JalaliDateConverter.fromGregorian(LocalDate.now()) }
    val templates = listOf("سه نکته امروز", "حس و حال لحظه‌ای", "داستان یک عکس", "خاطره کوتاه")

    val permissionsToRequest = remember {
        buildList {
            add(Manifest.permission.READ_CALENDAR)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.READ_MEDIA_IMAGES)
                add(Manifest.permission.READ_MEDIA_AUDIO)
            } else {
                add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }.toTypedArray()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        onRefreshSignals()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // هدر بالایی
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "خاطرک",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = todayJalali.formatFull(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FilledTonalButton(
                    onClick = onNewBlankEntry,
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("برگ جدید")
                }
            }
        }

        // کارت شیشه‌ای پیشنهاد هوشمند مبتنی بر داده‌های واقعی
        item {
            FloatingGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "خلاصه هوشمند امروز",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(onClick = { permissionLauncher.launch(permissionsToRequest) }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "به‌روزرسانی داده‌های واقعی",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = suggestion.generatedNarrative,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // نمایش عکس‌های واقعی شناسایی‌شده امروز از گالری
                if (suggestion.attachedPhotos.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(suggestion.attachedPhotos) { uri ->
                            AsyncImage(
                                model = uri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!suggestion.hasRealSignals) {
                        OutlinedButton(
                            onClick = { permissionLauncher.launch(permissionsToRequest) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("اتصال تقویم و گالری")
                        }
                    }

                    Button(
                        onClick = { onAcceptDraft(suggestion.generatedNarrative, suggestion.attachedPhotos) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("ویرایش و ثبت")
                    }
                }
            }
        }

        // قالب‌های ضد صفحه سفید
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ایده‌های سریع نوشتن",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(templates) { template ->
                        SuggestionChip(
                            onClick = { onTemplateClick(template) },
                            label = { Text(template) },
                            shape = RoundedCornerShape(16.dp),
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                    }
                }
            }
        }

        // لیست خاطره‌های ثبت‌شده اخیر
        if (entries.isNotEmpty()) {
            item {
                Text(
                    text = "آخرین برگ‌های ثبت‌شده",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(entries.take(5), key = { it.id }) { entry ->
                FloatingGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEntryClick(entry) },
                    cornerRadius = 22.dp,
                    elevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${JalaliDate.toPersianDigits(entry.jalaliDay)} ${JalaliDate.getMonthName(entry.jalaliMonth)} ${JalaliDate.toPersianDigits(entry.jalaliYear)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(
                            onClick = { BackupAndKeepsakeManager.shareEntryAsKeepsakeImage(context, entry) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Share,
                                contentDescription = "کارت یادگاری",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (entry.title.isNotBlank()) {
                        Text(entry.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                    }

                    Text(
                        text = entry.content,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 4
                    )

                    val photos = entry.getPhotoUriList()
                    if (photos.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(photos) { uri ->
                                AsyncImage(
                                    model = uri,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.khaterak.app.ui.screens.timeline

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.khaterak.app.core.calendar.JalaliDate
import com.khaterak.app.core.calendar.JalaliDateConverter
import com.khaterak.app.core.designsystem.FloatingGlassCard
import com.khaterak.app.data.backup.BackupAndKeepsakeManager
import com.khaterak.app.data.local.entity.JournalEntryEntity
import com.khaterak.app.data.media.VoiceRecorderHelper
import java.time.LocalDate

enum class BrowseMode(val title: String) {
    BLOG("بلاگ"),
    BOOK_PAGE("صفحه‌ای"),
    CALENDAR("تقویمی")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseMemoriesScreen(
    entries: List<JournalEntryEntity>,
    onDeleteEntry: (JournalEntryEntity) -> Unit
) {
    var selectedMode by remember { mutableStateOf(BrowseMode.BLOG) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 16.dp)
    ) {
        // نوار انتخاب حالت مرور (بلاگ / صفحه‌ای / تقویمی)
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = "مرور خاطرات",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(12.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                BrowseMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = selectedMode == mode,
                        onClick = { selectedMode = mode },
                        shape = SegmentedButtonDefaults.itemShape(index, BrowseMode.entries.size),
                        icon = {
                            Icon(
                                imageVector = when (mode) {
                                    BrowseMode.BLOG -> Icons.Rounded.ViewAgenda
                                    BrowseMode.BOOK_PAGE -> Icons.AutoMirrored.Rounded.MenuBook
                                    BrowseMode.CALENDAR -> Icons.Rounded.CalendarMonth
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = { Text(mode.title) }
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (entries.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                FloatingGlassCard(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "هنوز خاطره‌ای ثبت نشده است. از تب خانه اولین برگ دفترچه‌ات را بنویس!",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            when (selectedMode) {
                BrowseMode.BLOG -> BlogFeedView(entries, onDeleteEntry)
                BrowseMode.BOOK_PAGE -> BookPagePagerView(entries)
                BrowseMode.CALENDAR -> JalaliCalendarBrowserView(entries)
            }
        }
    }
}

@Composable
private fun BlogFeedView(
    entries: List<JournalEntryEntity>,
    onDeleteEntry: (JournalEntryEntity) -> Unit
) {
    val context = LocalContext.current
    val voiceHelper = remember { VoiceRecorderHelper(context) }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        items(entries, key = { it.id }) { entry ->
            FloatingGlassCard(modifier = Modifier.fillMaxWidth()) {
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
                    Row {
                        IconButton(
                            onClick = { BackupAndKeepsakeManager.shareEntryAsKeepsakeImage(context, entry) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = "کارت یادگاری", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { onDeleteEntry(entry) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                val photos = entry.getPhotoUriList()
                if (photos.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    AsyncImage(
                        model = photos.first(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                    if (photos.size > 1) {
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(photos.drop(1)) { extraUri ->
                                AsyncImage(
                                    model = extraUri,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                        }
                    }
                }

                if (entry.title.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(entry.title, style = MaterialTheme.typography.titleMedium)
                }

                Spacer(Modifier.height(6.dp))
                Text(entry.content, style = MaterialTheme.typography.bodyLarge)

                if (!entry.voiceMemoPath.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    AssistChip(
                        onClick = { voiceHelper.playAudio(entry.voiceMemoPath) },
                        leadingIcon = { Icon(Icons.Rounded.PlayArrow, null) },
                        label = { Text("پخش صدای ضمیمه‌شده") }
                    )
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = "حس و حال: ${entry.mood}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BookPagePagerView(entries: List<JournalEntryEntity>) {
    val pagerState = rememberPagerState(pageCount = { entries.size })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 90.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "برگ ${JalaliDate.toPersianDigits(pagerState.currentPage + 1)} از ${JalaliDate.toPersianDigits(entries.size)} (ورق بزنید)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))

        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 24.dp),
            pageSpacing = 16.dp,
            modifier = Modifier.weight(1f)
        ) { page ->
            val entry = entries[page]
            FloatingGlassCard(
                modifier = Modifier.fillMaxSize(),
                cornerRadius = 30.dp,
                elevation = 16.dp
            ) {
                Text(
                    text = "${JalaliDate.toPersianDigits(entry.jalaliDay)} ${JalaliDate.getMonthName(entry.jalaliMonth)} ${JalaliDate.toPersianDigits(entry.jalaliYear)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                if (entry.title.isNotBlank()) {
                    Text(entry.title, style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(10.dp))
                }

                val photos = entry.getPhotoUriList()
                if (photos.isNotEmpty()) {
                    AsyncImage(
                        model = photos.first(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                    Spacer(Modifier.height(12.dp))
                }

                Text(
                    text = entry.content,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "حس لحظه: ${entry.mood}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun JalaliCalendarBrowserView(entries: List<JournalEntryEntity>) {
    val today = remember { JalaliDateConverter.fromGregorian(LocalDate.now()) }
    var selectedYear by remember { mutableIntStateOf(today.year) }
    var selectedMonth by remember { mutableIntStateOf(today.month) }
    var selectedDay by remember { mutableIntStateOf(today.day) }

    val daysInMonth = JalaliDate.getDaysInMonth(selectedYear, selectedMonth)
    val monthEntries = remember(entries, selectedYear, selectedMonth) {
        entries.filter { it.jalaliYear == selectedYear && it.jalaliMonth == selectedMonth }
    }
    val daysWithEntries = remember(monthEntries) { monthEntries.map { it.jalaliDay }.toSet() }
    val selectedDayEntries = remember(monthEntries, selectedDay) {
        monthEntries.filter { it.jalaliDay == selectedDay }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            FloatingGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        if (selectedMonth == 1) {
                            selectedMonth = 12
                            selectedYear -= 1
                        } else selectedMonth -= 1
                    }) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "ماه قبل")
                    }

                    Text(
                        text = "${JalaliDate.getMonthName(selectedMonth)} ${JalaliDate.toPersianDigits(selectedYear)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    IconButton(onClick = {
                        if (selectedMonth == 12) {
                            selectedMonth = 1
                            selectedYear += 1
                        } else selectedMonth += 1
                    }) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "ماه بعد")
                    }
                }

                Spacer(Modifier.height(8.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(daysInMonth) { idx ->
                        val dayNum = idx + 1
                        val hasNote = daysWithEntries.contains(dayNum)
                        val isSelected = selectedDay == dayNum

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        hasNote -> MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                    }
                                )
                                .clickable { selectedDay = dayNum }
                        ) {
                            Text(
                                text = JalaliDate.toPersianDigits(dayNum),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (hasNote || isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        if (selectedDayEntries.isEmpty()) {
            item {
                FloatingGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "در تاریخ ${JalaliDate.toPersianDigits(selectedDay)} ${JalaliDate.getMonthName(selectedMonth)} خاطره‌ای ثبت نشده است.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(selectedDayEntries) { entry ->
                FloatingGlassCard(modifier = Modifier.fillMaxWidth()) {
                    if (entry.title.isNotBlank()) {
                        Text(entry.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                    }
                    Text(entry.content, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

package com.khaterak.app.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.khaterak.app.core.calendar.JalaliDateConverter
import com.khaterak.app.data.local.entity.JournalEntryEntity
import com.khaterak.app.data.summary.DailyDraftSuggestion
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    suggestion: DailyDraftSuggestion,
    recentEntries: List<JournalEntryEntity> = emptyList(),
    onAcceptDraft: (String) -> Unit,
    onNewBlankEntry: () -> Unit,
    onTemplateClick: (String) -> Unit
) {
    val todayJalali = remember { JalaliDateConverter.fromGregorian(LocalDate.now()) }
    val templates = listOf(
        "سه نکته امروز",
        "حس و حال لحظه‌ای",
        "داستان یک عکس",
        "خاطره کوتاه"
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "خاطرک",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = todayJalali.formatFull(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewBlankEntry,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(20.dp),
                icon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                text = { Text("نوشتن خاطره") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                SmartDailySuggestionCard(
                    suggestion = suggestion,
                    onEditAndSave = { onAcceptDraft(suggestion.generatedNarrative) }
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "شروع سریع با الگوها",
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

            if (recentEntries.isNotEmpty()) {
                item {
                    Text(
                        text = "خاطره‌های اخیر",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(recentEntries) { entry ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (entry.title.isNotBlank()) {
                                Text(entry.title, style = MaterialTheme.typography.titleMedium)
                            }
                            Text(entry.content, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = "حس و حال: ${entry.mood}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SmartDailySuggestionCard(
    suggestion: DailyDraftSuggestion,
    onEditAndSave: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                    text = "پیشنهاد هوشمند خلاصه امروز",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = suggestion.generatedNarrative,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (suggestion.musicArtist != null || suggestion.attachedPhotos.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (suggestion.musicArtist != null) {
                        AssistChip(
                            onClick = {},
                            leadingIcon = { Icon(Icons.Rounded.MusicNote, null, modifier = Modifier.size(16.dp)) },
                            label = { Text(suggestion.musicArtist, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                    if (suggestion.attachedPhotos.isNotEmpty()) {
                        AssistChip(
                            onClick = {},
                            leadingIcon = { Icon(Icons.Rounded.PhotoLibrary, null, modifier = Modifier.size(16.dp)) },
                            label = { Text("${suggestion.attachedPhotos.size} عکس امروز", style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
            }

            Button(
                onClick = onEditAndSave,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("ویرایش و ثبت در دفترچه")
            }
        }
    }
}

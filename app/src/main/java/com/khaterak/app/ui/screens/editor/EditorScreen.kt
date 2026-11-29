package com.khaterak.app.ui.screens.editor

import android.Manifest
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.khaterak.app.core.designsystem.FloatingGlassCard
import com.khaterak.app.data.media.VoiceRecorderHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    initialContent: String,
    initialPhotos: List<String> = emptyList(),
    onSave: (title: String, content: String, mood: String, tags: List<String>, photoUris: List<String>, voicePath: String?) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf(initialContent) }
    var selectedMood by remember { mutableStateOf("آرام") }
    var selectedPhotos by remember { mutableStateOf(initialPhotos) }
    var voiceMemoPath by remember { mutableStateOf<String?>(null) }
    var isRecording by remember { mutableStateOf(false) }

    val voiceHelper = remember { VoiceRecorderHelper(context) }
    val moods = listOf("آرام", "خوشحال", "شکرگزار", "پرانرژی", "دلتنگ", "متفکر")

    DisposableEffect(Unit) {
        onDispose {
            voiceHelper.stopPlayback()
            if (isRecording) voiceHelper.stopRecording()
        }
    }

    // انتخابگر مدرن عکس از گالری
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris ->
        uris.forEach { uri ->
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }
        selectedPhotos = (selectedPhotos + uris.map { it.toString() }).distinct()
    }

    val audioPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceMemoPath = voiceHelper.startRecording()
            isRecording = true
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = { Text("نگارش خاطره", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            if (isRecording) {
                                voiceMemoPath = voiceHelper.stopRecording()
                                isRecording = false
                            }
                            onSave(title, content, selectedMood, listOf("روزانه"), selectedPhotos, voiceMemoPath)
                        },
                        enabled = content.isNotBlank() || selectedPhotos.isNotEmpty(),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("ثبت در دفترچه")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // انتخاب حس و حال
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(moods) { mood ->
                    FilterChip(
                        selected = selectedMood == mood,
                        onClick = { selectedMood = mood },
                        label = { Text(mood) },
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }

            // کارت شیشه‌ای نوشتن متن
            FloatingGlassCard(modifier = Modifier.fillMaxWidth()) {
                TextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("عنوان خاطره (اختیاری)...", style = MaterialTheme.typography.titleMedium) },
                    textStyle = MaterialTheme.typography.titleMedium,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                TextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = { Text("امروز چه گذشت؟ با قلمت بنویس...", style = MaterialTheme.typography.bodyLarge) },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 210.dp)
                )

                // دکمه‌های افزودن عکس و یادداشت صوتی
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("افزودن عکس")
                    }

                    FilledTonalButton(
                        onClick = {
                            if (isRecording) {
                                voiceMemoPath = voiceHelper.stopRecording()
                                isRecording = false
                            } else {
                                audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isRecording) "توقف ضبط" else "یادداشت صوتی")
                    }
                }

                // نمایش یادداشت صوتی ضبط‌شده
                if (voiceMemoPath != null && !isRecording) {
                    Spacer(Modifier.height(10.dp))
                    AssistChip(
                        onClick = { voiceHelper.playAudio(voiceMemoPath!!) },
                        leadingIcon = { Icon(Icons.Rounded.PlayArrow, null) },
                        label = { Text("پخش یادداشت صوتی ضمیمه‌شده") }
                    )
                }

                // پیش‌نمایش عکس‌های انتخاب‌شده با امکان حذف
                if (selectedPhotos.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(selectedPhotos) { uri ->
                            Box {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(92.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                                FilledIconButton(
                                    onClick = { selectedPhotos = selectedPhotos - uri },
                                    modifier = Modifier
                                        .size(24.dp)
                                        .align(Alignment.TopEnd)
                                        .padding(2.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "حذف عکس", modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

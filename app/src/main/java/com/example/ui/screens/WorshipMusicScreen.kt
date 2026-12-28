package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.WorshipAudioApi
import com.example.audio.WorshipPlayerState
import com.example.audio.WorshipTrackItem
import com.example.data.prefs.AppPreferences
import com.example.data.prefs.WorshipMusicMode
import com.example.data.prefs.WorshipVocalMode
import com.example.ui.components.SacredNeonCard
import com.example.ui.components.SacredPillBadge
import com.example.ui.components.WorshipHaloVisualizer
import com.example.ui.theme.LocalSacredNeon
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.StatusWarnAmber

@Composable
fun WorshipMusicScreen(
    preferences: AppPreferences,
    playerState: WorshipPlayerState,
    searchResults: List<WorshipTrackItem>,
    isSearching: Boolean,
    searchStatus: String?,
    localFolderTracks: List<WorshipTrackItem>,
    onSetMusicMode: (WorshipMusicMode) -> Unit,
    onLocalAudioPicked: (Uri, isFallback: Boolean) -> Unit,
    onLocalFolderPicked: (Uri) -> Unit,
    onSaveStream: (url: String, title: String) -> Unit,
    onSearchWorship: (keywords: String, language: String, style: String, vocalMode: WorshipVocalMode, autoPlay: Boolean) -> Unit,
    onPlayTrackItem: (WorshipTrackItem, List<WorshipTrackItem>, Int) -> Unit,
    onPlayConfigured: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onStop: () -> Unit,
    onPlayNext: () -> Unit,
    onPlayPrev: () -> Unit,
    onSetVolume: (Float) -> Unit,
    onSetFadeInSeconds: (Int) -> Unit,
    onSetSleepTimerMinutes: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSacredNeon.current
    val infinite = rememberInfiniteTransition(label = "worship_halo")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    val singleAudioLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onLocalAudioPicked(uri, false) }

    val fallbackAudioLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onLocalAudioPicked(uri, true) }

    val folderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri -> if (uri != null) onLocalFolderPicked(uri) }

    var streamUrlInput by remember(preferences.savedStreamUrl) { mutableStateOf(preferences.savedStreamUrl) }
    var streamTitleInput by remember(preferences.savedStreamTitle) { mutableStateOf(preferences.savedStreamTitle) }

    var keywordsInput by remember(preferences.searchKeywords) { mutableStateOf(preferences.searchKeywords) }
    var searchLang by remember(preferences.searchLanguage) { mutableStateOf(preferences.searchLanguage) }
    var searchStyle by remember(preferences.searchStyle) { mutableStateOf(preferences.searchStyle) }
    var vocalMode by remember(preferences.searchVocalMode) { mutableStateOf(preferences.searchVocalMode) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // === Hero Sanctuary Halo Player ===
        item {
            SacredNeonCard(goldAccentBorder = playerState.isPlaying) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(176.dp),
                    contentAlignment = Alignment.Center
                ) {
                    WorshipHaloVisualizer(
                        isPlaying = playerState.isPlaying,
                        pulsePhase = pulse,
                        modifier = Modifier.size(176.dp)
                    )
                    IconButton(
                        onClick = {
                            if (playerState.currentUri.isNotBlank()) onTogglePlayPause() else onPlayConfigured()
                        },
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .testTag("worship_main_play_button")
                    ) {
                        if (playerState.isBuffering) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(28.dp))
                        } else {
                            Icon(
                                imageVector = if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Воспроизвести или поставить на паузу",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }
                Text(
                    text = playerState.currentTitle,
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = LoraFontFamily),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = playerState.currentSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                if (playerState.fadeInActive) {
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        SacredPillBadge("Плавное нарастание...", tokens.sacredGold)
                    }
                }

                if (playerState.fallbackActivated || !playerState.errorMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(StatusWarnAmber.copy(alpha = 0.14f))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = playerState.errorMessage ?: "Активен резервный трек с устройства",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusWarnAmber
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPlayPrev, modifier = Modifier.testTag("worship_prev_button")) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "Предыдущий трек")
                    }
                    Spacer(Modifier.width(12.dp))
                    IconButton(onClick = onStop, modifier = Modifier.testTag("worship_stop_button")) {
                        Icon(Icons.Default.Stop, contentDescription = "Остановить")
                    }
                    Spacer(Modifier.width(12.dp))
                    IconButton(onClick = onPlayNext, modifier = Modifier.testTag("worship_next_button")) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Следующий трек")
                    }
                }

                // Independent volume control
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Slider(
                        value = preferences.worshipVolume,
                        onValueChange = onSetVolume,
                        modifier = Modifier.weight(1f).testTag("worship_volume_slider")
                    )
                    Text(
                        text = "${(preferences.worshipVolume * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.width(42.dp),
                        textAlign = TextAlign.End
                    )
                }

                // Fade-in & Sleep Timer
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Нарастание (fade-in)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${preferences.fadeInSeconds} сек", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = preferences.fadeInSeconds.toFloat(),
                    onValueChange = { onSetFadeInSeconds(it.toInt()) },
                    valueRange = 5f..180f
                )

                Text("Таймер затухания", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                val timers = listOf(0, 15, 30, 45, 60)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(timers) { _, m ->
                        FilterChip(
                            selected = preferences.sleepTimerMinutes == m,
                            onClick = { onSetSleepTimerMinutes(m) },
                            label = { Text(if (m == 0) "Выкл" else "$m мин") }
                        )
                    }
                }
                if (playerState.sleepTimerRemainingSec > 0) {
                    Spacer(Modifier.height(4.dp))
                    val min = playerState.sleepTimerRemainingSec / 60
                    val sec = playerState.sleepTimerRemainingSec % 60
                    Text(
                        text = "Остановится через %02d:%02d".format(min, sec),
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.sacredGold
                    )
                }
            }
        }

        // === Mode Selector (3 Modes per Spec Section 3) ===
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = preferences.musicMode == WorshipMusicMode.LOCAL_FILE,
                    onClick = { onSetMusicMode(WorshipMusicMode.LOCAL_FILE) },
                    shape = SegmentedButtonDefaults.itemShape(0, 3)
                ) { Text("Телефон", maxLines = 1) }
                SegmentedButton(
                    selected = preferences.musicMode == WorshipMusicMode.SAVED_URL,
                    onClick = { onSetMusicMode(WorshipMusicMode.SAVED_URL) },
                    shape = SegmentedButtonDefaults.itemShape(1, 3)
                ) { Text("Ссылка", maxLines = 1) }
                SegmentedButton(
                    selected = preferences.musicMode == WorshipMusicMode.AUTO_SEARCH,
                    onClick = { onSetMusicMode(WorshipMusicMode.AUTO_SEARCH) },
                    shape = SegmentedButtonDefaults.itemShape(2, 3)
                ) { Text("Автопоиск", maxLines = 1) }
            }
        }

        // === Mode 1: Local File or Folder (SAF) + Fallback ===
        if (preferences.musicMode == WorshipMusicMode.LOCAL_FILE) {
            item {
                SacredNeonCard {
                    Text("Локальные аудиофайлы (SAF)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Поддержка .mp3, .flac, .m4a, .ogg без широких разрешений к памяти.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { singleAudioLauncher.launch(arrayOf("audio/*")) },
                            modifier = Modifier.weight(1f).testTag("pick_local_audio_button")
                        ) {
                            Icon(Icons.Default.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Файл")
                        }
                        OutlinedButton(
                            onClick = { folderLauncher.launch(null) },
                            modifier = Modifier.weight(1f).testTag("pick_local_folder_button")
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Папка")
                        }
                    }
                    if (preferences.localAudioName.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text("Выбран файл: ${preferences.localAudioName}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    if (preferences.localFolderName.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Папка: ${preferences.localFolderName} (${localFolderTracks.size} треков)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }

            if (localFolderTracks.isNotEmpty()) {
                itemsIndexed(localFolderTracks, key = { _, it -> it.id }) { idx, track ->
                    TrackListRow(track = track, onClick = { onPlayTrackItem(track, localFolderTracks, idx) })
                }
            }
        }

        // === Mode 2: Saved Stream URL ===
        if (preferences.musicMode == WorshipMusicMode.SAVED_URL) {
            item {
                SacredNeonCard {
                    Text("Прямая ссылка на поток / радио", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = streamTitleInput,
                        onValueChange = { streamTitleInput = it },
                        label = { Text("Название источника") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = streamUrlInput,
                        onValueChange = { streamUrlInput = it },
                        label = { Text("URL потока (.mp3 / .m3u8 / radio)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("stream_url_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onSaveStream(streamUrlInput, streamTitleInput) },
                        modifier = Modifier.fillMaxWidth().testTag("save_stream_button")
                    ) {
                        Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Сохранить и выбрать")
                    }
                }
            }
            item {
                Text("Проверенные спокойные потоки", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            itemsIndexed(WorshipAudioApi.curatedPresets, key = { _, it -> it.id }) { idx, preset ->
                TrackListRow(
                    track = preset,
                    onClick = {
                        streamUrlInput = preset.url
                        streamTitleInput = preset.title
                        onSaveStream(preset.url, preset.title)
                        onPlayTrackItem(preset, WorshipAudioApi.curatedPresets, idx)
                    }
                )
            }
        }

        // === Mode 3: Automatic Open Worship Search ===
        if (preferences.musicMode == WorshipMusicMode.AUTO_SEARCH) {
            item {
                SacredNeonCard {
                    Text("Автоматический поиск прославления", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = keywordsInput,
                        onValueChange = { keywordsInput = it },
                        label = { Text("Ключевые слова") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("worship_search_keywords_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Язык", style = MaterialTheme.typography.labelSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { FilterChip(selected = searchLang == "ru", onClick = { searchLang = "ru" }, label = { Text("Русский") }) }
                        item { FilterChip(selected = searchLang == "en", onClick = { searchLang = "en" }, label = { Text("English") }) }
                    }
                    Text("Стиль", style = MaterialTheme.typography.labelSmall)
                    val styles = listOf("ambient" to "Эмбиент", "piano" to "Пиано", "worship" to "Прославление", "choir" to "Хор")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(styles) { _, (code, label) ->
                            FilterChip(selected = searchStyle == code, onClick = { searchStyle = code }, label = { Text(label) })
                        }
                    }
                    Text("Вокал", style = MaterialTheme.typography.labelSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = vocalMode == WorshipVocalMode.INSTRUMENTAL,
                                onClick = { vocalMode = WorshipVocalMode.INSTRUMENTAL },
                                label = { Text("Инструментал") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = vocalMode == WorshipVocalMode.VOCAL,
                                onClick = { vocalMode = WorshipVocalMode.VOCAL },
                                label = { Text("С вокалом") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = vocalMode == WorshipVocalMode.ANY,
                                onClick = { vocalMode = WorshipVocalMode.ANY },
                                label = { Text("Любой") }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onSearchWorship(keywordsInput, searchLang, searchStyle, vocalMode, false) },
                            modifier = Modifier.weight(1f).testTag("search_worship_button")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Найти")
                        }
                        OutlinedButton(
                            onClick = { onSearchWorship(keywordsInput, searchLang, searchStyle, vocalMode, true) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Найти и играть")
                        }
                    }
                    if (isSearching) {
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Поиск в открытом каталоге...", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else if (!searchStatus.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(searchStatus, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            itemsIndexed(searchResults, key = { _, it -> it.id }) { idx, track ->
                TrackListRow(track = track, onClick = { onPlayTrackItem(track, searchResults, idx) })
            }
        }

        // === Offline Fallback Track (Always Visible per Spec Section 3) ===
        item {
            SacredNeonCard(goldAccentBorder = true, ornateCorners = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = tokens.sacredGold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Офлайн-музыка и резерв", style = MaterialTheme.typography.titleMedium, color = tokens.sacredGold)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Приложение полностью работает без интернета: если свой файл не выбран или пропала сеть, автоматически включается встроенный рассветный аккорд.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = preferences.fallbackLocalName.ifBlank { "По умолчанию: встроенный фон" },
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { fallbackAudioLauncher.launch(arrayOf("audio/*")) },
                        modifier = Modifier.testTag("pick_fallback_audio_button")
                    ) {
                        Text("Свой файл")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        onPlayTrackItem(
                            WorshipTrackItem(
                                id = "builtin_dawn_pad",
                                title = "Рассветный аккорд (встроенный)",
                                subtitle = "100% офлайн-фон для молитвы",
                                url = "",
                                sourceType = "Офлайн"
                            ),
                            emptyList(),
                            0
                        )
                    },
                    modifier = Modifier.fillMaxWidth().testTag("play_builtin_offline_pad_button")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Включить встроенный офлайн-фон")
                }
            }
        }
    }
}

@Composable
private fun TrackListRow(track: WorshipTrackItem, onClick: () -> Unit) {
    SacredNeonCard(
        modifier = Modifier.clickable(onClick = onClick),
        cornerRadius = 14.dp,
        glowMultiplier = 0.65f
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(track.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(track.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            SacredPillBadge(track.sourceType, MaterialTheme.colorScheme.secondary)
        }
    }
}

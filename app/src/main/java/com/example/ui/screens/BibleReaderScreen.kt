package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.History
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.TtsUiState
import com.example.data.db.BibleBookEntity
import com.example.data.db.BibleTranslationEntity
import com.example.data.db.BibleVerseEntity
import com.example.data.db.BookmarkEntity
import com.example.data.db.ReadingHistoryEntity
import com.example.data.db.VerseSearchResult
import com.example.data.prefs.AppPreferences
import com.example.data.prefs.BibleFontStyle
import com.example.data.prefs.BibleReadingMode
import com.example.data.seed.EthiopianCanonCatalog
import com.example.ui.ReaderTarget
import com.example.ui.components.ChristianCrossDivider
import com.example.ui.components.SacredNeonCard
import com.example.ui.components.SacredPillBadge
import com.example.ui.theme.LocalSacredNeon
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.ManropeFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleReaderScreen(
    preferences: AppPreferences,
    readerTarget: ReaderTarget,
    books: List<BibleBookEntity>,
    verses: List<BibleVerseEntity>,
    availableChapters: List<Int>,
    translations: List<BibleTranslationEntity>,
    bookmarks: List<BookmarkEntity>,
    history: List<ReadingHistoryEntity>,
    searchResults: List<VerseSearchResult>,
    isSearching: Boolean,
    ttsState: TtsUiState,
    onReadChapterTts: (startFromVerse: Int) -> Unit,
    onStopTts: () -> Unit,
    onSkipTtsPrev: () -> Unit,
    onSkipTtsNext: () -> Unit,
    onSetTtsRate: (Float) -> Unit,
    onSetTtsDucking: (Boolean) -> Unit,
    onSelectScripture: (bookNumber: Int, chapter: Int, verse: Int) -> Unit,
    onLiveScrollChanged: (firstVisibleIndex: Int, visibleVerse: Int) -> Unit,
    onPersistClosedPosition: () -> Unit,
    onToggleBookmark: (BibleVerseEntity, String, Boolean) -> Unit,
    onRemoveBookmark: (Int) -> Unit,
    onClearHistory: () -> Unit,
    onSearch: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSaveVerseNote: (Int, Int, Int, String, String) -> Unit,
    onShareVerse: (String, String) -> Unit,
    onSwitchTranslation: (String) -> Unit,
    onSetReadingGlowDimmer: (Float) -> Unit,
    onSetFontStyle: (BibleFontStyle) -> Unit,
    onSetFontSize: (Float) -> Unit,
    onSetLineHeight: (Float) -> Unit,
    onSetHorizontalPadding: (Float) -> Unit,
    onSetReadingMode: (BibleReadingMode) -> Unit,
    onSetPassageRange: (Int, Int) -> Unit,
    onOpenImportSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSacredNeon.current
    val currentBook = remember(readerTarget.bookNumber, books) {
        books.firstOrNull { it.bookNumber == readerTarget.bookNumber }
    }
    val bookSpec = EthiopianCanonCatalog.bookByNumber(readerTarget.bookNumber)
    val bookTitle = currentBook?.nameRu ?: bookSpec.nameRu

    val displayedVerses = remember(verses, preferences.bibleReadingMode, preferences.passageStartVerse, preferences.passageEndVerse) {
        if (preferences.bibleReadingMode == BibleReadingMode.PASSAGE) {
            val filtered = verses.filter {
                it.verse in preferences.passageStartVerse..preferences.passageEndVerse
            }
            filtered.ifEmpty { verses }
        } else {
            verses
        }
    }

    val listState = rememberLazyListState()
    val firstVisibleIdx by remember { derivedStateOf { listState.firstVisibleItemIndex } }

    LaunchedEffect(readerTarget.bookNumber, readerTarget.chapter, readerTarget.initialScrollIndex, displayedVerses.size) {
        val targetIndex = displayedVerses.indexOfFirst { it.verse >= readerTarget.targetVerse }
        val scrollTo = when {
            readerTarget.initialScrollIndex > 0 && readerTarget.initialScrollIndex < displayedVerses.size ->
                readerTarget.initialScrollIndex
            targetIndex >= 0 -> targetIndex
            else -> 0
        }
        if (displayedVerses.isNotEmpty()) {
            listState.scrollToItem(scrollTo)
        }
    }

    LaunchedEffect(firstVisibleIdx, displayedVerses) {
        val v = displayedVerses.getOrNull(firstVisibleIdx)?.verse ?: 1
        onLiveScrollChanged(firstVisibleIdx, v)
    }

    // Smooth auto-scroll to active verse during TTS reading
    LaunchedEffect(ttsState.activeVerseNumber, displayedVerses) {
        val activeV = ttsState.activeVerseNumber ?: return@LaunchedEffect
        val idx = displayedVerses.indexOfFirst { it.verse == activeV }
        if (idx >= 0) {
            listState.animateScrollToItem(idx + 1) // +1 for chapter header item
        }
    }

    DisposableEffect(Unit) {
        onDispose { onPersistClosedPosition() }
    }

    var showBookSheet by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }
    var showSavedSheet by remember { mutableStateOf(false) }
    var showReaderSettingsSheet by remember { mutableStateOf(false) }
    var noteDialogVerse by remember { mutableStateOf<BibleVerseEntity?>(null) }
    var noteDraft by remember { mutableStateOf("") }

    val activeFontFamily = if (preferences.bibleFontStyle == BibleFontStyle.SERIF) {
        LoraFontFamily
    } else {
        ManropeFontFamily
    }
    // Lower neon intensity in reading mode according to user dimmer slider
    val readerGlowFactor = (1f - preferences.readingNeonDimmer * 0.85f).coerceIn(0.1f, 1f)

    Column(modifier = modifier.fillMaxSize()) {
        // === Compact Reading Top Bar ===
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bible_book_picker_button")
                            .clickable { showBookSheet = true },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(
                            alpha = 0.25f + 0.5f * readerGlowFactor
                        )
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = "$bookTitle ${readerTarget.chapter}",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Книга ${bookSpec.number}/81 • ${bookSpec.category}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            if (ttsState.isSpeaking) {
                                onStopTts()
                            } else {
                                val startV = displayedVerses.getOrNull(firstVisibleIdx)?.verse ?: 1
                                onReadChapterTts(startV)
                            }
                        },
                        modifier = Modifier.testTag("bible_tts_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (ttsState.isSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                            contentDescription = if (ttsState.isSpeaking) "Остановить озвучку" else "Озвучить главу поверх музыки",
                            tint = if (ttsState.isSpeaking) tokens.sacredGold else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = { showSearchSheet = true },
                        modifier = Modifier.testTag("bible_search_button")
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Поиск по Библии")
                    }
                    IconButton(
                        onClick = { showSavedSheet = true },
                        modifier = Modifier.testTag("bible_bookmarks_button")
                    ) {
                        Icon(Icons.Default.Bookmarks, contentDescription = "Закладки и история")
                    }
                    IconButton(
                        onClick = { showReaderSettingsSheet = true },
                        modifier = Modifier.testTag("bible_settings_button")
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = "Настройки чтения")
                    }
                }

                // Inline Neon Glow Dimmer quick strip (eye comfort for morning reading)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Brightness6,
                        contentDescription = null,
                        tint = tokens.sacredGold.copy(alpha = 0.65f + 0.35f * readerGlowFactor),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Приглушение неона",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = preferences.readingNeonDimmer,
                        onValueChange = onSetReadingGlowDimmer,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp).testTag("reading_neon_dimmer_slider")
                    )
                    Text(
                        text = "${(preferences.readingNeonDimmer * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                // Active TTS voice control strip (appears smoothly while reading aloud)
                AnimatedVisibility(visible = ttsState.isSpeaking) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.VolumeUp,
                                        contentDescription = null,
                                        tint = tokens.sacredGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = ttsState.activeLabel.ifBlank { "Озвучка..." },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = tokens.sacredGold
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = onSkipTtsPrev,
                                        modifier = Modifier.testTag("tts_prev_verse_button")
                                    ) {
                                        Icon(Icons.Default.SkipPrevious, contentDescription = "Предыдущий стих")
                                    }
                                    IconButton(
                                        onClick = onStopTts,
                                        modifier = Modifier.testTag("tts_stop_button")
                                    ) {
                                        Icon(Icons.Default.Stop, contentDescription = "Остановить озвучку", tint = tokens.sacredGold)
                                    }
                                    IconButton(
                                        onClick = onSkipTtsNext,
                                        modifier = Modifier.testTag("tts_next_verse_button")
                                    ) {
                                        Icon(Icons.Default.SkipNext, contentDescription = "Следующий стих")
                                    }
                                }
                            }
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(listOf(0.75f, 0.9f, 1.0f, 1.15f)) { rate ->
                                    val selected = kotlin.math.abs(ttsState.speechRate - rate) < 0.05f
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSetTtsRate(rate) },
                                        label = { Text("${rate}x") }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = ttsState.autoDuckWorship,
                                        onClick = { onSetTtsDucking(!ttsState.autoDuckWorship) },
                                        label = { Text(if (ttsState.autoDuckWorship) "Музыка тише" else "Без приглушения") }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // === Chapter Navigation Chips ===
        if (availableChapters.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(availableChapters) { ch ->
                    FilterChip(
                        selected = ch == readerTarget.chapter,
                        onClick = { onSelectScripture(readerTarget.bookNumber, ch, 1) },
                        label = { Text("Гл. $ch") }
                    )
                }
            }
        }

        // === Scripture Text Body ===
        if (displayedVerses.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                SacredNeonCard(glowMultiplier = readerGlowFactor) {
                    Text(
                        text = "$bookTitle • Глава ${readerTarget.chapter}",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Эта глава пока не загружена в базовый стартовый пакет. Вы можете выбрать любую из предзагруженных глав (например, Псалтирь, Иоанна, Римлянам, Филиппийцам, 1 Еноха, Юбилеи, 1 Мекабиан) или импортировать полный файл эфиопской Библии (81 книга) в формате JSON / USFM / SQLite без пересборки приложения.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onOpenImportSettings) {
                            Text("Импортировать файл")
                        }
                        OutlinedButton(onClick = { onSelectScripture(23, 23, 1) }) {
                            Text("К Псалму 23")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = preferences.bibleHorizontalPaddingDp.dp,
                    end = preferences.bibleHorizontalPaddingDp.dp,
                    top = 12.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (bookSpec.isExtendedCanon) {
                            SacredPillBadge(
                                text = "Расширенный эфиопский канон",
                                accentColor = tokens.sacredGold
                            )
                            Spacer(Modifier.height(6.dp))
                        }
                        Text(
                            text = bookTitle,
                            style = MaterialTheme.typography.displaySmall.copy(fontFamily = activeFontFamily),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (preferences.bibleReadingMode == BibleReadingMode.PASSAGE) {
                                "Глава ${readerTarget.chapter} • Отрывок ст. ${preferences.passageStartVerse}–${preferences.passageEndVerse}"
                            } else {
                                "Глава ${readerTarget.chapter}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        ChristianCrossDivider()
                    }
                }

                items(displayedVerses, key = { it.id }) { verse ->
                    val isBookmarked = remember(bookmarks, verse) {
                        bookmarks.any {
                            it.translationId == verse.translationId &&
                                it.bookNumber == verse.bookNumber &&
                                it.chapter == verse.chapter &&
                                it.verse == verse.verse
                        }
                    }
                    val isHighlighted = verse.verse == readerTarget.targetVerse && readerTarget.targetVerse > 1
                    val isTtsActive = ttsState.isSpeaking && ttsState.activeVerseNumber == verse.verse

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                when {
                                    isTtsActive -> tokens.sacredGold.copy(alpha = 0.20f)
                                    isHighlighted -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f + 0.35f * readerGlowFactor)
                                    else -> MaterialTheme.colorScheme.background
                                }
                            )
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f + 0.45f * readerGlowFactor),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (preferences.bibleFontSizeSp * 0.72f).sp
                                    )
                                ) {
                                    append("${verse.verse}  ")
                                }
                                append(verse.text)
                            },
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = activeFontFamily,
                                fontSize = preferences.bibleFontSizeSp.sp,
                                lineHeight = (preferences.bibleFontSizeSp * preferences.bibleLineHeightMultiplier).sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(
                                onClick = {
                                    if (isTtsActive) onStopTts() else onReadChapterTts(verse.verse)
                                }
                            ) {
                                Icon(
                                    imageVector = if (isTtsActive) Icons.Default.Stop else Icons.Default.VolumeUp,
                                    contentDescription = if (isTtsActive) "Остановить чтение" else "Читать вслух с этого стиха",
                                    tint = if (isTtsActive) tokens.sacredGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { onToggleBookmark(verse, bookTitle, isBookmarked) }
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = "Закладка",
                                    tint = if (isBookmarked) tokens.sacredGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    noteDraft = ""
                                    noteDialogVerse = verse
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EditNote,
                                    contentDescription = "Личная заметка",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    onShareVerse("$bookTitle ${verse.chapter}:${verse.verse}", "«${verse.text}»")
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Поделиться стихом",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom chapter switcher
                item {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val idx = availableChapters.indexOf(readerTarget.chapter)
                        OutlinedButton(
                            onClick = {
                                if (idx > 0) onSelectScripture(readerTarget.bookNumber, availableChapters[idx - 1], 1)
                            },
                            enabled = idx > 0
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Пред. глава")
                        }
                        OutlinedButton(
                            onClick = {
                                if (idx in 0 until availableChapters.lastIndex) {
                                    onSelectScripture(readerTarget.bookNumber, availableChapters[idx + 1], 1)
                                }
                            },
                            enabled = idx in 0 until availableChapters.lastIndex
                        ) {
                            Text("След. глава")
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }

    // === 81-Book Ethiopian Canon Picker Sheet ===
    if (showBookSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBookSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            var filter by remember { mutableStateOf("ALL") }
            val filteredBooks = remember(books, filter) {
                when (filter) {
                    "OLD" -> books.filter { it.testament == "OLD" }
                    "NEW" -> books.filter { it.testament == "NEW" }
                    "EXT" -> books.filter { it.isExtendedCanon }
                    else -> books
                }
            }
            Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.82f).padding(horizontal = 16.dp)) {
                Text("Эфиопский канон (81 книга)", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(selected = filter == "ALL", onClick = { filter = "ALL" }, label = { Text("Все (81)") }) }
                    item { FilterChip(selected = filter == "OLD", onClick = { filter = "OLD" }, label = { Text("Ветхий (46)") }) }
                    item { FilterChip(selected = filter == "NEW", onClick = { filter = "NEW" }, label = { Text("Новый (35)") }) }
                    item { FilterChip(selected = filter == "EXT", onClick = { filter = "EXT" }, label = { Text("Расширенный") }) }
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(filteredBooks, key = { it.bookNumber }) { book ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    val defaultCh = if (book.bookNumber == 23) 23 else 1
                                    onSelectScripture(book.bookNumber, defaultCh, 1)
                                    showBookSheet = false
                                }
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "%02d".format(book.bookNumber),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.width(32.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(book.nameRu, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${book.nameEn} • ${book.category} • ${book.chapterCount} гл.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (book.isExtendedCanon) {
                                SacredPillBadge("Эфиоп.", tokens.sacredGold)
                            }
                        }
                    }
                }
            }
        }
    }

    // === Full-Text Search Sheet (FTS4) ===
    if (showSearchSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showSearchSheet = false
                onClearSearch()
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            var query by remember { mutableStateOf("") }
            Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.8f).padding(horizontal = 16.dp)) {
                Text("Поиск по офлайн-Библии (FTS)", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        onSearch(it)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("bible_fts_search_input"),
                    placeholder = { Text("Например: свет, Пастырь, утро, Енох...") },
                    singleLine = true,
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = ""; onClearSearch() }) {
                                Icon(Icons.Default.Close, contentDescription = "Очистить")
                            }
                        }
                    }
                )
                Spacer(Modifier.height(12.dp))
                if (isSearching) {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                        items(searchResults, key = { it.id }) { res ->
                            SacredNeonCard(
                                modifier = Modifier.clickable {
                                    onSelectScripture(res.bookNumber, res.chapter, res.verse)
                                    showSearchSheet = false
                                    onClearSearch()
                                },
                                cornerRadius = 14.dp
                            ) {
                                Text(
                                    text = "${res.bookNameRu} ${res.chapter}:${res.verse}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(res.text, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }

    // === Bookmarks & Reading History Sheet ===
    if (showSavedSheet) {
        ModalBottomSheet(onDismissRequest = { showSavedSheet = false }) {
            var tab by remember { mutableStateOf(0) }
            Column(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.75f).padding(horizontal = 16.dp)) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = tab == 0,
                        onClick = { tab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text("Закладки (${bookmarks.size})") }
                    SegmentedButton(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text("История (${history.size})") }
                }
                Spacer(Modifier.height(12.dp))
                if (tab == 0) {
                    if (bookmarks.isEmpty()) {
                        Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("Закладок пока нет. Коснитесь иконки закладки у любого стиха.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                            items(bookmarks, key = { it.id }) { bm ->
                                SacredNeonCard(
                                    modifier = Modifier.clickable {
                                        onSelectScripture(bm.bookNumber, bm.chapter, bm.verse)
                                        showSavedSheet = false
                                    },
                                    cornerRadius = 14.dp
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text("${bm.bookName} ${bm.chapter}:${bm.verse}", style = MaterialTheme.typography.titleMedium, color = tokens.sacredGold)
                                            Text(bm.excerpt, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        }
                                        IconButton(onClick = { onRemoveBookmark(bm.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Удалить закладку")
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        if (history.isNotEmpty()) {
                            TextButton(onClick = onClearHistory) { Text("Очистить историю") }
                        }
                    }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                        items(history, key = { it.id }) { h ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onSelectScripture(h.bookNumber, h.chapter, h.verse)
                                        showSavedSheet = false
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(10.dp))
                                Text("${h.bookName} ${h.chapter}:${h.verse}", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    // === Reading Typography, Mode & Translation Sheet ===
    if (showReaderSettingsSheet) {
        ModalBottomSheet(onDismissRequest = { showReaderSettingsSheet = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Настройки чтения", style = MaterialTheme.typography.headlineSmall)

                Text("Перевод", style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(translations, key = { it.id }) { tr ->
                        FilterChip(
                            selected = tr.id == preferences.activeTranslationId,
                            onClick = { onSwitchTranslation(tr.id) },
                            label = { Text("${tr.shortCode} (${tr.verseCount} ст.)") }
                        )
                    }
                }

                Text("Режим отображения", style = MaterialTheme.typography.titleSmall)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = preferences.bibleReadingMode == BibleReadingMode.CHAPTER,
                        onClick = { onSetReadingMode(BibleReadingMode.CHAPTER) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text("Целая глава") }
                    SegmentedButton(
                        selected = preferences.bibleReadingMode == BibleReadingMode.PASSAGE,
                        onClick = { onSetReadingMode(BibleReadingMode.PASSAGE) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text("Отрывок") }
                }

                if (preferences.bibleReadingMode == BibleReadingMode.PASSAGE) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onSetPassageRange((preferences.passageStartVerse - 1).coerceAtLeast(1), preferences.passageEndVerse) }) {
                            Text("Начало: ${preferences.passageStartVerse}")
                        }
                        OutlinedButton(onClick = { onSetPassageRange(preferences.passageStartVerse, preferences.passageEndVerse + 2) }) {
                            Text("Конец: ${preferences.passageEndVerse}")
                        }
                    }
                }

                Text("Шрифт", style = MaterialTheme.typography.titleSmall)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = preferences.bibleFontStyle == BibleFontStyle.SERIF,
                        onClick = { onSetFontStyle(BibleFontStyle.SERIF) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text("Lora (книжный)") }
                    SegmentedButton(
                        selected = preferences.bibleFontStyle == BibleFontStyle.SANS,
                        onClick = { onSetFontStyle(BibleFontStyle.SANS) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text("Manrope") }
                }

                SliderSettingRow("Размер текста", "${preferences.bibleFontSizeSp.toInt()} sp", preferences.bibleFontSizeSp, 14f..30f, onSetFontSize)
                SliderSettingRow("Межстрочный интервал", "%.1fx".format(preferences.bibleLineHeightMultiplier), preferences.bibleLineHeightMultiplier, 1.25f..2.2f, onSetLineHeight)
                SliderSettingRow("Поля экрана", "${preferences.bibleHorizontalPaddingDp.toInt()} dp", preferences.bibleHorizontalPaddingDp, 10f..34f, onSetHorizontalPadding)
                HorizontalDivider()
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    noteDialogVerse?.let { v ->
        AlertDialog(
            onDismissRequest = { noteDialogVerse = null },
            title = { Text("Заметка к $bookTitle ${v.chapter}:${v.verse}") },
            text = {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    modifier = Modifier.fillMaxWidth().height(130.dp),
                    placeholder = { Text("Ваше размышление...") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSaveVerseNote(v.bookNumber, v.chapter, v.verse, bookTitle, noteDraft)
                    noteDialogVerse = null
                }) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { noteDialogVerse = null }) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun SliderSettingRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

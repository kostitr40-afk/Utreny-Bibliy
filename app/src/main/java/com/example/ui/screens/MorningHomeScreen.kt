package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.alarm.AlarmScheduler
import com.example.audio.TtsUiState
import com.example.audio.WorshipPlayerState
import com.example.data.calendar.ChristianFeastInfo
import com.example.data.calendar.DayStreakCell
import com.example.data.db.AlarmScheduleEntity
import com.example.data.db.DailyPromiseEntity
import com.example.data.db.GoldenVerseEntity
import com.example.data.db.PersonalNoteEntity
import com.example.data.prefs.AppPreferences
import com.example.data.prefs.MorningBlockType
import com.example.data.db.ReadingPlanProgressEntity
import com.example.ui.components.ChristianCrossDivider
import com.example.ui.components.ChristianDawnCrossArt
import com.example.ui.components.MorningStreakCalendarCard
import com.example.ui.components.ReadingPlanCard
import com.example.ui.components.SacredNeonCard
import com.example.ui.components.SacredPillBadge
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalSacredNeon
import com.example.ui.theme.LoraFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MorningHomeScreen(
    dayOfYear: Int,
    preferences: AppPreferences,
    playerState: WorshipPlayerState,
    ttsState: TtsUiState,
    todayFeast: ChristianFeastInfo,
    currentStreak: Int,
    bestStreak: Int,
    last7Days: List<DayStreakCell>,
    completedDateKeys: Set<String>,
    isTodayCompleted: Boolean,
    planProgressList: List<ReadingPlanProgressEntity>,
    activeBibleLanguage: String,
    onActivateReadingPlan: (String) -> Unit,
    onTogglePlanDayComplete: (planId: String, dayNumber: Int, totalDays: Int) -> Unit,
    dailyPromise: DailyPromiseEntity?,
    goldenVerse: GoldenVerseEntity?,
    promiseNote: PersonalNoteEntity?,
    goldenNote: PersonalNoteEntity?,
    alarms: List<AlarmScheduleEntity>,
    onToggleTodayComplete: () -> Unit,
    onSpeakText: (text: String, label: String) -> Unit,
    onStopTts: () -> Unit,
    onResumeLastClosed: () -> Unit,
    onOpenPrevious: () -> Unit,
    onOpenPassage: (Int, Int, Int) -> Unit,
    onSavePromiseNote: (String) -> Unit,
    onSaveGoldenNote: (String) -> Unit,
    onSavePrayerText: (String) -> Unit,
    onShare: (String, String) -> Unit,
    onPlayPauseWorship: () -> Unit,
    onStartWorship: () -> Unit,
    onPlayOfflinePad: () -> Unit,
    onPlayQuickRadio: () -> Unit,
    onOpenMusicTab: () -> Unit,
    onOpenAlarmTab: () -> Unit,
    onTestMorningWakeup: () -> Unit,
    onRequestExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSacredNeon.current
    val s = LocalAppStrings.current
    val nextAlarm = remember(alarms) { alarms.firstOrNull { it.enabled } }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }
    val dateString = remember(s.langCode, nowMillis / 60_000L) {
        SimpleDateFormat("EEEE, d MMMM", Locale.forLanguageTag(s.langCode)).format(Date(nowMillis))
            .replaceFirstChar { it.uppercaseChar() }
    }
    val clockString = remember(nowMillis / 60_000L) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
    }

    var editingTarget by remember { mutableStateOf<String?>(null) } // "PROMISE", "GOLDEN", "PRAYER"
    var draftText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // === Radiant Christian Hero Header with Live Clock & Exit ===
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                shadowElevation = if (tokens.isDark) 4.dp else 7.dp,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (tokens.isDark) tokens.sacredGold.copy(alpha = 0.28f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                ),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = if (tokens.isDark) {
                                    listOf(Color(0xFF210E42), Color(0xFF0E0720), Color(0xFF2E0B58))
                                } else {
                                    listOf(Color(0xFFF3EAFF), Color(0xFFFFFFFF), Color(0xFFE7D3FF))
                                }
                            )
                        )
                        .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 14.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Top bar: Day badge + Live clock + Exit button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SacredPillBadge(
                                text = "${s.heroDayPrefix} $dayOfYear / 366",
                                accentColor = tokens.sacredGold
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = clockString,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(Modifier.weight(1f))
                            IconButton(
                                onClick = onRequestExit,
                                modifier = Modifier.testTag("home_exit_app_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = s.exitApp,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.heroGreeting,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = LoraFontFamily,
                                        fontSize = 24.sp,
                                        lineHeight = 29.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = dateString,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(10.dp))
                                SurfaceBadgeButton(
                                    icon = Icons.Default.Alarm,
                                    text = if (nextAlarm != null) {
                                        "%02d:%02d • %s".format(
                                            nextAlarm.hour,
                                            nextAlarm.minute,
                                            AlarmScheduler.formatDaysMask(nextAlarm.daysMask)
                                        )
                                    } else {
                                        s.setupAlarm
                                    },
                                    onClick = onOpenAlarmTab
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            ChristianDawnCrossArt(size = 84.dp, animate = true)
                        }
                    }
                }
            }
        }

        // === Liturgical Calendar & Morning Prayer Streak Tracker ===
        item(key = "streak_calendar_card") {
            MorningStreakCalendarCard(
                todayFeast = todayFeast,
                currentStreak = currentStreak,
                bestStreak = bestStreak,
                last7Days = last7Days,
                completedDateKeys = completedDateKeys,
                isTodayCompleted = isTodayCompleted,
                onToggleTodayComplete = onToggleTodayComplete
            )
        }

        // === Daily Bible Reading Plan (100% Free & Offline) ===
        item(key = "reading_plan_card") {
            ChristianCrossDivider(label = s.planSection, animated = true)
            Spacer(Modifier.height(10.dp))
            ReadingPlanCard(
                allProgress = planProgressList,
                bibleLanguage = activeBibleLanguage,
                onActivatePlan = onActivateReadingPlan,
                onToggleDayComplete = onTogglePlanDayComplete,
                onOpenPassage = { b, c -> onOpenPassage(b, c, 1) }
            )
        }

        // === Two Quick Resume Buttons (Spec Section 5) ===
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SacredNeonCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("resume_last_closed_button")
                        .clickable { onResumeLastClosed() },
                    cornerRadius = 18.dp,
                    goldAccentBorder = false
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = s.resumeLastClosed,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = preferences.lastClosedPosition.bookName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${s.chapterWord} ${preferences.lastClosedPosition.chapter}, ${s.verseWord} ${preferences.lastClosedPosition.verse}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                SacredNeonCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_previous_position_button")
                        .clickable { onOpenPrevious() },
                    cornerRadius = 18.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = s.previousPlace,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = preferences.previousOpenedPosition.bookName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${s.chapterWord} ${preferences.previousOpenedPosition.chapter}, ${s.verseWord} ${preferences.previousOpenedPosition.verse}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // === One-Tap Worship Mini-Player Strip ===
        item {
            SacredNeonCard(
                cornerRadius = 18.dp,
                glowMultiplier = 0.9f,
                goldAccentBorder = playerState.isPlaying
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenMusicTab() }
                    ) {
                        Text(
                            text = if (playerState.currentUri.isNotBlank()) playerState.currentTitle else s.musicDefaultTitle,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                playerState.isDucked && playerState.isPlaying -> "${s.worshipDuckedStatus} • ${(playerState.volume * 100).toInt()}%"
                                playerState.fallbackActivated -> s.worshipFallbackStatus
                                playerState.isBuffering -> s.radioConnecting
                                playerState.isPlaying -> "${s.worshipPlayingStatus} • ${(playerState.volume * 100).toInt()}%"
                                else -> s.musicDefaultHint
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    if (playerState.isPlaying) {
                        IconButton(
                            onClick = onPlayPauseWorship,
                            modifier = Modifier.testTag("home_worship_play_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Pause,
                                contentDescription = s.musicDefaultTitle,
                                tint = tokens.sacredGold,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                if (playerState.currentUri.isNotBlank()) onPlayPauseWorship() else onStartWorship()
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("home_worship_play_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(s.worshipTurnOn, maxLines = 1)
                        }
                    }
                }
                if (!playerState.isPlaying) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onPlayOfflinePad,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f).testTag("home_quick_offline_pad_button")
                        ) {
                            Text(s.worshipOfflinePadShort, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onPlayQuickRadio,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f).testTag("home_quick_radio_button")
                        ) {
                            Text(s.worshipRadioShort, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // === Customizable Morning Blocks (in User's Configured Order) ===
        val enabledBlocks = preferences.morningBlocks.filter { it.enabled }
        enabledBlocks.forEach { blockConfig ->
            when (blockConfig.type) {
                MorningBlockType.PRAYER_INTRO -> {
                    item(key = "block_prayer") {
                        ChristianCrossDivider(label = s.prayerSection, animated = true)
                        Spacer(Modifier.height(10.dp))
                        SacredNeonCard(goldAccentBorder = true, ornateCorners = true) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = s.prayerTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = tokens.sacredGold
                                )
                                Row {
                                    val isPrayerSpeaking = ttsState.isSpeaking && ttsState.activeLabel == "Молитва"
                                    IconButton(
                                        onClick = {
                                            if (isPrayerSpeaking) onStopTts()
                                            else onSpeakText(preferences.morningPrayerText, "Молитва")
                                        },
                                        modifier = Modifier.testTag("speak_prayer_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isPrayerSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                                            contentDescription = if (isPrayerSpeaking) "Остановить озвучку" else "Озвучить молитву",
                                            tint = tokens.sacredGold
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            draftText = preferences.morningPrayerText
                                            editingTarget = "PRAYER"
                                        },
                                        modifier = Modifier.testTag("edit_prayer_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.EditNote,
                                            contentDescription = "Изменить текст молитвы",
                                            tint = tokens.sacredGold
                                        )
                                    }
                                }
                            }
                            Text(
                                text = preferences.morningPrayerText,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = LoraFontFamily,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 17.sp,
                                    lineHeight = 25.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                MorningBlockType.DAILY_PROMISE -> {
                    item(key = "block_promise") {
                        ChristianCrossDivider(label = s.promiseSection, animated = true)
                        Spacer(Modifier.height(10.dp))
                        val isSpeakingPromise = ttsState.isSpeaking && ttsState.activeLabel == "Обетование дня"
                        DevotionalVerseCard(
                            title = "№$dayOfYear",
                            badgeColor = MaterialTheme.colorScheme.primary,
                            icon = Icons.Default.AutoAwesome,
                            reference = dailyPromise?.referenceRu ?: "Загрузка...",
                            verseText = dailyPromise?.textRu ?: "",
                            subText = dailyPromise?.reflectionRu.orEmpty(),
                            noteText = promiseNote?.noteText.orEmpty(),
                            isSpeaking = isSpeakingPromise,
                            testTagPrefix = "promise",
                            onSpeak = {
                                if (isSpeakingPromise) {
                                    onStopTts()
                                } else {
                                    dailyPromise?.let {
                                        onSpeakText("${it.textRu}. ${it.reflectionRu}", "Обетование дня")
                                    }
                                }
                            },
                            onOpenInBible = {
                                dailyPromise?.let { onOpenPassage(it.bookNumber, it.chapter, it.verse) }
                            },
                            onEditNote = {
                                draftText = promiseNote?.noteText.orEmpty()
                                editingTarget = "PROMISE"
                            },
                            onShare = {
                                dailyPromise?.let {
                                    onShare(
                                        "Обетование дня (${it.referenceRu})",
                                        "«${it.textRu}»\n\n${it.reflectionRu}"
                                    )
                                }
                            }
                        )
                    }
                }

                MorningBlockType.GOLDEN_VERSE -> {
                    item(key = "block_golden") {
                        ChristianCrossDivider(label = s.goldenSection, animated = true)
                        Spacer(Modifier.height(10.dp))
                        val isSpeakingGolden = ttsState.isSpeaking && ttsState.activeLabel == "Золотой стих"
                        DevotionalVerseCard(
                            title = "${s.heroDayPrefix} $dayOfYear",
                            badgeColor = tokens.sacredGold,
                            icon = Icons.Default.Star,
                            reference = goldenVerse?.referenceRu ?: "Загрузка...",
                            verseText = goldenVerse?.textRu ?: "",
                            subText = goldenVerse?.themeRu.orEmpty(),
                            noteText = goldenNote?.noteText.orEmpty(),
                            isSpeaking = isSpeakingGolden,
                            testTagPrefix = "golden",
                            onSpeak = {
                                if (isSpeakingGolden) {
                                    onStopTts()
                                } else {
                                    goldenVerse?.let {
                                        onSpeakText(it.textRu, "Золотой стих")
                                    }
                                }
                            },
                            onOpenInBible = {
                                goldenVerse?.let { onOpenPassage(it.bookNumber, it.chapter, it.verse) }
                            },
                            onEditNote = {
                                draftText = goldenNote?.noteText.orEmpty()
                                editingTarget = "GOLDEN"
                            },
                            onShare = {
                                goldenVerse?.let {
                                    onShare(
                                        "Золотой стих дня (${it.referenceRu})",
                                        "«${it.textRu}»\n\n${it.themeRu}"
                                    )
                                }
                            }
                        )
                    }
                }

                MorningBlockType.SCRIPTURE_READING -> {
                    item(key = "block_scripture_cta") {
                        SacredNeonCard(cornerRadius = 18.dp, glowMultiplier = 0.8f) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = s.bibleCardTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = s.bibleCardSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                TextButton(
                                    onClick = onTestMorningWakeup,
                                    modifier = Modifier.testTag("test_morning_launch_button")
                                ) {
                                    Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(s.testMorning, maxLines = 1, softWrap = false)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = onResumeLastClosed,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("home_open_bible_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(s.openBible, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }

    // Inline Note / Prayer Editor Dialog
    editingTarget?.let { target ->
        val title = when (target) {
            "PROMISE" -> s.promiseNoteTitle
            "GOLDEN" -> s.goldenNoteTitle
            else -> s.prayerNoteTitle
        }
        AlertDialog(
            onDismissRequest = { editingTarget = null },
            title = { Text(title) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        modifier = Modifier.fillMaxWidth().height(150.dp),
                        placeholder = { Text(s.notePlaceholder) }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    when (target) {
                        "PROMISE" -> onSavePromiseNote(draftText)
                        "GOLDEN" -> onSaveGoldenNote(draftText)
                        "PRAYER" -> onSavePrayerText(draftText)
                    }
                    editingTarget = null
                }) {
                    Text(s.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTarget = null }) {
                    Text(s.cancel)
                }
            }
        )
    }
}

@Composable
private fun DevotionalVerseCard(
    title: String,
    badgeColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    reference: String,
    verseText: String,
    subText: String,
    noteText: String,
    isSpeaking: Boolean,
    testTagPrefix: String,
    onSpeak: () -> Unit,
    onOpenInBible: () -> Unit,
    onEditNote: () -> Unit,
    onShare: () -> Unit
) {
    SacredNeonCard(
        goldAccentBorder = badgeColor == LocalSacredNeon.current.sacredGold,
        ornateCorners = true
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = badgeColor, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = badgeColor,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.weight(1f))
            SacredPillBadge(text = reference, accentColor = badgeColor)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "«$verseText»",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = LoraFontFamily,
                fontSize = 19.sp,
                lineHeight = 27.sp
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        if (subText.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = subText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        AnimatedVisibility(visible = noteText.isNotBlank()) {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(10.dp)
            ) {
                Text(
                    text = "${LocalAppStrings.current.noteLabel}: $noteText",
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalButton(
                onClick = onOpenInBible,
                modifier = Modifier.testTag("${testTagPrefix}_open_bible_btn"),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = badgeColor.copy(alpha = 0.18f),
                    contentColor = badgeColor
                )
            ) {
                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(LocalAppStrings.current.openInBible)
            }
            Row {
                IconButton(
                    onClick = onSpeak,
                    modifier = Modifier.testTag("${testTagPrefix}_speak_btn")
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                        contentDescription = if (isSpeaking) "Остановить озвучку" else "Озвучить поверх музыки",
                        tint = if (isSpeaking) badgeColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onEditNote,
                    modifier = Modifier.testTag("${testTagPrefix}_note_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.EditNote,
                        contentDescription = "Личная заметка",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.testTag("${testTagPrefix}_share_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Поделиться",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SurfaceBadgeButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

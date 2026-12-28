package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.db.BibleTranslationEntity
import com.example.data.prefs.AppPreferences
import com.example.data.prefs.BibleFontStyle
import com.example.data.prefs.BibleReadingMode
import com.example.data.prefs.MorningBlockConfig
import com.example.data.prefs.ThemeMode
import com.example.ui.components.ChristianCrossDivider
import com.example.ui.components.SacredNeonCard
import com.example.ui.components.SacredPillBadge
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalSacredNeon

@Composable
fun SettingsScreen(
    preferences: AppPreferences,
    translations: List<BibleTranslationEntity>,
    onSetUiLanguage: (String, Boolean) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetNeonIntensity: (Float) -> Unit,
    onSetReadingNeonDimmer: (Float) -> Unit,
    onSetBibleFontStyle: (BibleFontStyle) -> Unit,
    onSetBibleFontSize: (Float) -> Unit,
    onSetBibleReadingMode: (BibleReadingMode) -> Unit,
    onActivateTranslation: (String) -> Unit,
    onDeleteTranslation: (String) -> Unit,
    onImportBibleUri: (Uri) -> Unit,
    onUpdateMorningBlocks: (List<MorningBlockConfig>) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSacredNeon.current
    val s = LocalAppStrings.current
    var showImportGuide by remember { mutableStateOf(false) }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportBibleUri(uri) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(s.settingsTitle, style = MaterialTheme.typography.displaySmall)
            Text(
                s.settingsSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // === App Menu Language (RU / UK) ===
        item {
            SacredNeonCard(goldAccentBorder = true) {
                Text(s.appLanguageTitle, style = MaterialTheme.typography.titleMedium, color = tokens.sacredGold)
                Spacer(Modifier.height(4.dp))
                Text(
                    s.appLanguageSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = preferences.uiLanguage == "ru",
                        onClick = { onSetUiLanguage("ru", true) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        modifier = Modifier.testTag("ui_lang_ru_button")
                    ) { Text("Русский", maxLines = 1) }
                    SegmentedButton(
                        selected = preferences.uiLanguage == "uk",
                        onClick = { onSetUiLanguage("uk", true) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        modifier = Modifier.testTag("ui_lang_uk_button")
                    ) { Text("Українська", maxLines = 1) }
                }
            }
        }

        // === Theme & Neon Glow Intensity ===
        item {
            ChristianCrossDivider(label = s.appearanceSection)
            Spacer(Modifier.height(8.dp))
            SacredNeonCard {
                Text(s.themeTitle, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = preferences.themeMode == ThemeMode.SYSTEM,
                        onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
                        shape = SegmentedButtonDefaults.itemShape(0, 3)
                    ) { Text(s.themeSystem, maxLines = 1) }
                    SegmentedButton(
                        selected = preferences.themeMode == ThemeMode.DARK,
                        onClick = { onSetThemeMode(ThemeMode.DARK) },
                        shape = SegmentedButtonDefaults.itemShape(1, 3)
                    ) { Text(s.themeDark, maxLines = 1) }
                    SegmentedButton(
                        selected = preferences.themeMode == ThemeMode.LIGHT,
                        onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                        shape = SegmentedButtonDefaults.itemShape(2, 3)
                    ) { Text(s.themeLight, maxLines = 1) }
                }

                Spacer(Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(s.neonIntensity, style = MaterialTheme.typography.bodyMedium)
                    Text("${(preferences.neonIntensity * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = preferences.neonIntensity,
                    onValueChange = onSetNeonIntensity,
                    modifier = Modifier.testTag("global_neon_slider")
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(s.readingDimmer, style = MaterialTheme.typography.bodyMedium)
                    Text("${(preferences.readingNeonDimmer * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = tokens.sacredGold)
                }
                Slider(
                    value = preferences.readingNeonDimmer,
                    onValueChange = onSetReadingNeonDimmer,
                    modifier = Modifier.testTag("settings_reading_dimmer_slider")
                )
            }
        }

        // === Home Screen Widget Tip ===
        item {
            SacredNeonCard {
                Text(s.widgetTipTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
                Text(
                    s.widgetTipBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // === Offline Bible Translations & Import ===
        item {
            ChristianCrossDivider(label = s.offlineBibleSection)
            Spacer(Modifier.height(8.dp))
            SacredNeonCard(goldAccentBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.bundledTranslationsTitle, style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = { showImportGuide = true }) {
                        Icon(Icons.Default.HelpOutline, contentDescription = "Инструкция по импорту")
                    }
                }
                Spacer(Modifier.height(6.dp))
                translations.forEach { tr ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tr.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${tr.shortCode} • ${tr.sourceFormat} • ${tr.bookCount} книг • ${tr.verseCount} ст.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (tr.id == preferences.activeTranslationId) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Активный", tint = tokens.statusReady, modifier = Modifier.size(22.dp))
                        } else {
                            TextButton(onClick = { onActivateTranslation(tr.id) }) { Text("Выбрать") }
                        }
                        if (tr.sourceFormat != "BUILT-IN") {
                            IconButton(onClick = { onDeleteTranslation(tr.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Удалить перевод")
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { importLauncher.launch(arrayOf("*/*")) },
                        modifier = Modifier.weight(1f).testTag("import_bible_file_button")
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Импорт файла")
                    }
                    OutlinedButton(onClick = { showImportGuide = true }) {
                        Text("Форматы")
                    }
                }
            }
        }

        // === Bible Reading Defaults ===
        item {
            SacredNeonCard {
                Text("Параметры текста Писания", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = preferences.bibleFontStyle == BibleFontStyle.SERIF,
                        onClick = { onSetBibleFontStyle(BibleFontStyle.SERIF) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text("Lora (книжный)") }
                    SegmentedButton(
                        selected = preferences.bibleFontStyle == BibleFontStyle.SANS,
                        onClick = { onSetBibleFontStyle(BibleFontStyle.SANS) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text("Manrope") }
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Размер шрифта", style = MaterialTheme.typography.bodyMedium)
                    Text("${preferences.bibleFontSizeSp.toInt()} sp", style = MaterialTheme.typography.labelMedium)
                }
                Slider(value = preferences.bibleFontSizeSp, onValueChange = onSetBibleFontSize, valueRange = 14f..30f)
                Spacer(Modifier.height(6.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = preferences.bibleReadingMode == BibleReadingMode.CHAPTER,
                        onClick = { onSetBibleReadingMode(BibleReadingMode.CHAPTER) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text("Целая глава") }
                    SegmentedButton(
                        selected = preferences.bibleReadingMode == BibleReadingMode.PASSAGE,
                        onClick = { onSetBibleReadingMode(BibleReadingMode.PASSAGE) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text("Отрывок") }
                }
            }
        }

        // === Reorderable Morning Blocks ===
        item {
            ChristianCrossDivider(label = s.morningBlocksSection)
            Spacer(Modifier.height(8.dp))
            SacredNeonCard {
                Text(s.morningBlocksOrder, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                preferences.morningBlocks.forEachIndexed { idx, block ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(block.type.titleRu, style = MaterialTheme.typography.titleSmall)
                            Text(block.type.subtitleRu, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(
                            onClick = {
                                if (idx > 0) {
                                    val mutable = preferences.morningBlocks.toMutableList()
                                    val tmp = mutable[idx - 1]
                                    mutable[idx - 1] = mutable[idx]
                                    mutable[idx] = tmp
                                    onUpdateMorningBlocks(mutable)
                                }
                            },
                            enabled = idx > 0
                        ) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = "Переместить выше")
                        }
                        IconButton(
                            onClick = {
                                if (idx < preferences.morningBlocks.lastIndex) {
                                    val mutable = preferences.morningBlocks.toMutableList()
                                    val tmp = mutable[idx + 1]
                                    mutable[idx + 1] = mutable[idx]
                                    mutable[idx] = tmp
                                    onUpdateMorningBlocks(mutable)
                                }
                            },
                            enabled = idx < preferences.morningBlocks.lastIndex
                        ) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = "Переместить ниже")
                        }
                        Switch(
                            checked = block.enabled,
                            onCheckedChange = { checked ->
                                val mutable = preferences.morningBlocks.toMutableList()
                                mutable[idx] = block.copy(enabled = checked)
                                onUpdateMorningBlocks(mutable)
                            }
                        )
                    }
                    if (idx < preferences.morningBlocks.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (s.langCode == "uk") {
                    "Біблія вранці • версія ${com.example.BuildConfig.VERSION_NAME} (${com.example.BuildConfig.VERSION_CODE}) • безкоштовно і офлайн"
                } else {
                    "Библия утром • версия ${com.example.BuildConfig.VERSION_NAME} (${com.example.BuildConfig.VERSION_CODE}) • бесплатно и офлайн"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
            )
        }
    }

    if (showImportGuide) {
        AlertDialog(
            onDismissRequest = { showImportGuide = false },
            title = { Text("Подключение эфиопской Библии") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Поддерживаются 3 формата импорта без пересборки APK:", style = MaterialTheme.typography.titleSmall)
                    SacredPillBadge("1. JSON")
                    Text(
                        "{\n  \"name\": \"Эфиопская Библия 81\",\n  \"language\": \"ru\",\n  \"shortCode\": \"ETH81\",\n  \"verses\": [\n    {\"bookNumber\": 16, \"chapter\": 1, \"verse\": 1, \"text\": \"...\"}\n  ]\n}",
                        style = MaterialTheme.typography.labelSmall
                    )
                    SacredPillBadge("2. USFM (.usfm / .sfm)")
                    Text("Теги \\id ENO, \\c 1, \\v 1 Текст стиха... Коды эфиопских книг: ENO (16), JUB (15), 1MQ (44), 2MQ (45), 3MQ (46).", style = MaterialTheme.typography.bodyMedium)
                    SacredPillBadge("3. SQLite (.db / .sqlite)")
                    Text("Таблица verses / bible с колонками: bookNumber (или book, 1..81), chapter, verse, text.", style = MaterialTheme.typography.bodyMedium)
                    Text("Полная таблица нумерации 81 книги также сохранена в корне проекта: ETHIOPIAN_BIBLE_IMPORT.md.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                Button(onClick = { showImportGuide = false }) { Text("Понятно") }
            }
        )
    }
}

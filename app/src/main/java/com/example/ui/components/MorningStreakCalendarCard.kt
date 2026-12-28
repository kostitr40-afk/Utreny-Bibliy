package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.calendar.ChristianCalendarHelper
import com.example.data.calendar.ChristianFeastInfo
import com.example.data.calendar.DayStreakCell
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalSacredNeon
import com.example.ui.theme.LoraFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun MorningStreakCalendarCard(
    todayFeast: ChristianFeastInfo,
    currentStreak: Int,
    bestStreak: Int,
    last7Days: List<DayStreakCell>,
    completedDateKeys: Set<String>,
    isTodayCompleted: Boolean,
    onToggleTodayComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSacredNeon.current
    var showCalendarDialog by remember { mutableStateOf(false) }

    val buttonContainer by animateColorAsState(
        targetValue = if (isTodayCompleted) {
            tokens.sacredGold.copy(alpha = 0.22f)
        } else {
            MaterialTheme.colorScheme.primary
        },
        label = "checkin_bg"
    )
    val buttonContent by animateColorAsState(
        targetValue = if (isTodayCompleted) {
            tokens.sacredGold
        } else {
            MaterialTheme.colorScheme.onPrimary
        },
        label = "checkin_fg"
    )
    val badgeScale by animateFloatAsState(
        targetValue = if (isTodayCompleted) 1.03f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "checkin_scale"
    )

    SacredNeonCard(
        modifier = modifier,
        goldAccentBorder = todayFeast.isMajorFeast || isTodayCompleted,
        ornateCorners = true
    ) {
        // Feast Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            (if (todayFeast.isMajorFeast) tokens.sacredGold else MaterialTheme.colorScheme.primary)
                                .copy(alpha = 0.16f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    SmallCrossGlyph(
                        color = if (todayFeast.isMajorFeast) tokens.sacredGold else MaterialTheme.colorScheme.primary,
                        size = 15.dp
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = todayFeast.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = LoraFontFamily),
                        color = if (todayFeast.isMajorFeast) tokens.sacredGold else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = todayFeast.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = { showCalendarDialog = true },
                modifier = Modifier.testTag("open_christian_calendar_button")
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = "Открыть христианский календарь",
                    tint = tokens.sacredGold
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Streak counters row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StreakStatChip(
                icon = Icons.Default.LocalFireDepartment,
                label = "Серия",
                value = "$currentStreak дн.",
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            StreakStatChip(
                icon = Icons.Default.WorkspacePremium,
                label = "Рекорд",
                value = "$bestStreak дн.",
                accent = tokens.sacredGold,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(12.dp))

        // 7-day interactive completion strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            last7Days.forEach { day ->
                val dotBg = when {
                    day.isCompleted -> tokens.sacredGold
                    day.isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                }
                val dotBorder = when {
                    day.isToday -> MaterialTheme.colorScheme.primary
                    day.feast?.isMajorFeast == true -> tokens.sacredGold.copy(alpha = 0.65f)
                    else -> Color.Transparent
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showCalendarDialog = true }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = day.dayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (day.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(dotBg)
                            .border(
                                width = if (dotBorder != Color.Transparent) 1.5.dp else 0.dp,
                                color = dotBorder,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (day.isCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Утро завершено",
                                tint = Color(0xFF1A1025),
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = day.dayOfMonth.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(
                                if (day.feast != null) tokens.sacredGold.copy(alpha = 0.9f) else Color.Transparent
                            )
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Action row: Amen check-in + Calendar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onToggleTodayComplete,
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonContainer,
                    contentColor = buttonContent
                ),
                border = if (isTodayCompleted) BorderStroke(1.dp, tokens.sacredGold.copy(alpha = 0.6f)) else null,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .scale(badgeScale)
                    .testTag("morning_checkin_toggle_button")
            ) {
                if (isTodayCompleted) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Аминь • утро завершено", maxLines = 1, overflow = TextOverflow.Ellipsis)
                } else {
                    SmallCrossGlyph(color = buttonContent, size = 13.dp)
                    Spacer(Modifier.width(6.dp))
                    Text("Аминь — утро завершено", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            OutlinedButton(
                onClick = { showCalendarDialog = true },
                modifier = Modifier.height(48.dp).testTag("calendar_dialog_button")
            ) {
                Text("Календарь")
            }
        }
    }

    if (showCalendarDialog) {
        ChristianCalendarMonthDialog(
            completedDateKeys = completedDateKeys,
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            onDismiss = { showCalendarDialog = false }
        )
    }
}

@Composable
private fun StreakStatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = accent
                )
            }
        }
    }
}

@Composable
private fun ChristianCalendarMonthDialog(
    completedDateKeys: Set<String>,
    currentStreak: Int,
    bestStreak: Int,
    onDismiss: () -> Unit
) {
    val tokens = LocalSacredNeon.current
    val initialCal = remember { Calendar.getInstance() }
    var displayedYear by remember { mutableIntStateOf(initialCal.get(Calendar.YEAR)) }
    var displayedMonth by remember { mutableIntStateOf(initialCal.get(Calendar.MONTH)) }
    var selectedCell by remember { mutableStateOf<DayStreakCell?>(null) }

    val monthTitle = remember(displayedYear, displayedMonth) {
        val c = Calendar.getInstance().apply { set(displayedYear, displayedMonth, 1) }
        SimpleDateFormat("LLLL yyyy", Locale.forLanguageTag("ru")).format(c.time)
            .replaceFirstChar { it.uppercaseChar() }
    }
    val cells = remember(displayedYear, displayedMonth, completedDateKeys) {
        ChristianCalendarHelper.buildMonthCells(displayedYear, displayedMonth, completedDateKeys)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = {
                    if (displayedMonth == 0) {
                        displayedMonth = 11
                        displayedYear--
                    } else {
                        displayedMonth--
                    }
                    selectedCell = null
                }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Предыдущий месяц")
                }
                Text(
                    text = monthTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = LoraFontFamily),
                    textAlign = TextAlign.Center
                )
                IconButton(onClick = {
                    if (displayedMonth == 11) {
                        displayedMonth = 0
                        displayedYear++
                    } else {
                        displayedMonth++
                    }
                    selectedCell = null
                }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Следующий месяц")
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Серия: $currentStreak дн. • Рекорд: $bestStreak дн. • Всего: ${completedDateKeys.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                // Weekday labels (Mon-Sun)
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс").forEach { d ->
                        Text(
                            text = d,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                // Month grid
                val rows = cells.chunked(7)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    rows.forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (i in 0 until 7) {
                                val cell = week.getOrNull(i)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (cell != null) {
                                        val isSelected = selectedCell?.dateKey == cell.dateKey
                                        val bg = when {
                                            cell.isCompleted -> tokens.sacredGold.copy(alpha = 0.85f)
                                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                                            else -> Color.Transparent
                                        }
                                        val borderColor = when {
                                            cell.isToday -> MaterialTheme.colorScheme.primary
                                            isSelected -> tokens.sacredGold
                                            else -> Color.Transparent
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(1f)
                                                .clip(CircleShape)
                                                .background(bg)
                                                .border(
                                                    width = if (borderColor != Color.Transparent) 1.5.dp else 0.dp,
                                                    color = borderColor,
                                                    shape = CircleShape
                                                )
                                                .clickable { selectedCell = cell },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = cell.dayOfMonth.toString(),
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontWeight = if (cell.isToday || cell.isCompleted) FontWeight.Bold else FontWeight.Normal
                                                    ),
                                                    color = when {
                                                        cell.isCompleted -> Color(0xFF1A1025)
                                                        cell.feast?.isMajorFeast == true -> tokens.sacredGold
                                                        else -> MaterialTheme.colorScheme.onSurface
                                                    }
                                                )
                                                if (cell.feast != null) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (cell.isCompleted) Color(0xFF1A1025) else tokens.sacredGold
                                                            )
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

                // Selected day details
                selectedCell?.let { cell ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = ChristianCalendarHelper.formatRussianDate(cell.dateKey) +
                                    if (cell.isCompleted) " • Утро завершено" else "",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (cell.isCompleted) tokens.sacredGold else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = cell.feast?.let { "${it.title}: ${it.subtitle}" }
                                    ?: "Обычный день утренней молитвы и чтения Писания",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(tokens.sacredGold))
                        Spacer(Modifier.width(4.dp))
                        Text("Праздник / серия", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).clip(CircleShape).border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape))
                        Spacer(Modifier.width(4.dp))
                        Text("Сегодня", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть")
            }
        }
    )
}

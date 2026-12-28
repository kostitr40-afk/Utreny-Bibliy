package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.alarm.AlarmScheduler
import com.example.alarm.OxygenOsHelper
import com.example.data.db.AlarmScheduleEntity
import com.example.ui.components.ChristianCrossDivider
import com.example.ui.components.SacredNeonCard
import com.example.ui.components.SacredPillBadge
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalSacredNeon
import com.example.ui.theme.StatusWarnAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmScheduleScreen(
    alarms: List<AlarmScheduleEntity>,
    onSaveAlarm: (AlarmScheduleEntity) -> Unit,
    onToggleAlarm: (AlarmScheduleEntity, Boolean) -> Unit,
    onDeleteAlarm: (AlarmScheduleEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tokens = LocalSacredNeon.current
    val s = LocalAppStrings.current
    var readiness by remember { mutableStateOf(OxygenOsHelper.checkReadiness(context)) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                readiness = OxygenOsHelper.checkReadiness(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        readiness = OxygenOsHelper.checkReadiness(context)
    }

    var editingAlarm by remember { mutableStateOf<AlarmScheduleEntity?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingAlarm = AlarmScheduleEntity(
                        label = "Утренняя молитва",
                        hour = 6,
                        minute = 30,
                        daysMask = 0b0111111,
                        enabled = true,
                        fadeInSeconds = 45,
                        autoOpenBible = true,
                        autoStartMusic = true
                    )
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_alarm_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Добавить расписание")
            }
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(s.alarmTitle, style = MaterialTheme.typography.displaySmall)
                Text(
                    s.alarmSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (alarms.isEmpty()) {
                item {
                    SacredNeonCard {
                        Box(Modifier.fillMaxWidth().padding(18.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Alarm, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                                Spacer(Modifier.height(8.dp))
                                Text(s.alarmEmpty)
                            }
                        }
                    }
                }
            } else {
                items(alarms, key = { it.id }) { alarm ->
                    SacredNeonCard(
                        modifier = Modifier.clickable { editingAlarm = alarm },
                        glowMultiplier = if (alarm.enabled) 1f else 0.35f,
                        goldAccentBorder = alarm.enabled
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "%02d:%02d".format(alarm.hour, alarm.minute),
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 36.sp
                                    ),
                                    color = if (alarm.enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(alarm.label, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = AlarmScheduler.formatDaysMask(alarm.daysMask),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Switch(
                                    checked = alarm.enabled,
                                    onCheckedChange = { onToggleAlarm(alarm, it) },
                                    modifier = Modifier.testTag("alarm_toggle_${alarm.id}")
                                )
                                IconButton(
                                    onClick = { onDeleteAlarm(alarm) },
                                    modifier = Modifier.testTag("delete_alarm_${alarm.id}")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить расписание")
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SacredPillBadge("Fade-in ${alarm.fadeInSeconds}с", MaterialTheme.colorScheme.secondary)
                            if (alarm.autoOpenBible) {
                                SacredPillBadge("Авто-Библия", tokens.sacredGold)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                ChristianCrossDivider(label = s.alarmReliabilityHeader)
                Spacer(Modifier.height(8.dp))
                SacredNeonCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = tokens.sacredGold, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Надёжный запуск утром", style = MaterialTheme.typography.titleMedium, color = tokens.sacredGold)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (readiness.isOnePlusOrOxygenOs) {
                            "Обнаружено устройство OnePlus/OxygenOS. Отключите оптимизацию батареи и разрешите автозапуск, чтобы утренний будильник срабатывал вовремя."
                        } else {
                            "Для стабильного срабатывания утром проверьте системные разрешения ниже (особенно на OxygenOS / OnePlus 9)."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    ReadinessRow(
                        label = "Точные будильники (Exact Alarm)",
                        ok = readiness.exactAlarmAllowed,
                        onFix = { OxygenOsHelper.openExactAlarmSettings(context) }
                    )
                    ReadinessRow(
                        label = "Показ поверх блокировки (Full-Screen)",
                        ok = readiness.fullScreenAllowed,
                        onFix = { OxygenOsHelper.openFullScreenIntentSettings(context) }
                    )
                    ReadinessRow(
                        label = "Уведомления",
                        ok = readiness.notificationsEnabled,
                        onFix = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                OxygenOsHelper.openAppDetails(context)
                            }
                        }
                    )
                    ReadinessRow(
                        label = "Без оптимизации батареи OxygenOS",
                        ok = readiness.batteryUnrestricted,
                        onFix = { OxygenOsHelper.openBatteryOptimizationSettings(context) }
                    )
                }
            }
        }
    }

    editingAlarm?.let { initial ->
        AlarmEditDialog(
            initial = initial,
            onDismiss = { editingAlarm = null },
            onConfirm = { updated ->
                onSaveAlarm(updated)
                editingAlarm = null
            }
        )
    }
}

@Composable
private fun ReadinessRow(label: String, ok: Boolean, onFix: () -> Unit) {
    val tokens = LocalSacredNeon.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (ok) Icons.Default.CheckCircle else Icons.Default.BatteryAlert,
            contentDescription = null,
            tint = if (ok) tokens.statusReady else StatusWarnAmber,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        if (!ok) {
            TextButton(onClick = onFix) { Text("Настроить") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlarmEditDialog(
    initial: AlarmScheduleEntity,
    onDismiss: () -> Unit,
    onConfirm: (AlarmScheduleEntity) -> Unit
) {
    val timeState = rememberTimePickerState(
        initialHour = initial.hour,
        initialMinute = initial.minute,
        is24Hour = true
    )
    var label by remember { mutableStateOf(initial.label) }
    var daysMask by remember { mutableIntStateOf(initial.daysMask) }
    var fadeIn by remember { mutableIntStateOf(initial.fadeInSeconds) }
    var autoBible by remember { mutableStateOf(initial.autoOpenBible) }
    var autoMusic by remember { mutableStateOf(initial.autoStartMusic) }
    val dayNames = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id == 0) "Новое расписание" else "Изменить расписание") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(state = timeState)
                }
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Название") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    dayNames.forEachIndexed { idx, name ->
                        val selected = (daysMask and (1 shl idx)) != 0
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                .clickable {
                                    daysMask = daysMask xor (1 shl idx)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Нарастание музыки", style = MaterialTheme.typography.bodyMedium)
                    Text("$fadeIn сек", style = MaterialTheme.typography.labelMedium)
                }
                Slider(
                    value = fadeIn.toFloat(),
                    onValueChange = { fadeIn = it.toInt() },
                    valueRange = 5f..180f
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = autoBible, onCheckedChange = { autoBible = it })
                    Text("Автоматически открывать Библию", style = MaterialTheme.typography.bodyMedium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = autoMusic, onCheckedChange = { autoMusic = it })
                    Text("Запускать музыку прославления", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        initial.copy(
                            label = label.ifBlank { "Утренняя молитва" },
                            hour = timeState.hour,
                            minute = timeState.minute,
                            daysMask = if (daysMask == 0) 0b1111111 else daysMask,
                            fadeInSeconds = fadeIn,
                            autoOpenBible = autoBible,
                            autoStartMusic = autoMusic
                        )
                    )
                },
                modifier = Modifier.testTag("save_alarm_confirm_button")
            ) { Text("Сохранить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

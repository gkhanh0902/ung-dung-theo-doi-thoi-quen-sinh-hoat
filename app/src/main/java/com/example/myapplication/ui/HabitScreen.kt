package com.example.myapplication.ui

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.Frequency
import com.example.myapplication.data.Habit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitScreen(vm: HabitViewModel) {
    val items by vm.habits.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Habit?>(null) }
    var checkingIn by remember { mutableStateOf<Habit?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Thói quen của tôi") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = null; showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Thêm thói quen")
            }
        }
    ) { padding ->
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Chưa có thói quen nào.\nNhấn + để đặt mục tiêu đầu tiên!")
            }
        } else {
            LazyColumn(
                Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { it.habit.id }) { ui ->
                    HabitCard(
                        ui,
                        onCheckIn = { checkingIn = ui.habit },
                        onEdit = { editing = ui.habit; showDialog = true },
                        onDelete = { vm.delete(ui.habit) }
                    )
                }
            }
        }
    }

    if (showDialog) {
        HabitDialog(
            habit = editing,
            onDismiss = { showDialog = false },
            onSave = { name, freq, target, rh, rm, icon, color ->
                vm.save(editing, name, freq, target, rh, rm, icon, color); showDialog = false
            }
        )
    }

    checkingIn?.let { habit ->
        CheckInDialog(
            habitName = habit.name,
            onDismiss = { checkingIn = null },
            onConfirm = { mood, note -> vm.checkIn(habit, note, mood); checkingIn = null }
        )
    }
}

@Composable
private fun HabitCard(ui: HabitUi, onCheckIn: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    val h = ui.habit
    val accent = habitColor(h.colorHex)
    Card(Modifier.fillMaxWidth().clickable(onClick = onEdit)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(accent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(h.icon, style = MaterialTheme.typography.titleLarge)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(h.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${h.frequency.label} • mục tiêu ${h.targetCount} lần",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (h.reminderHour != null) {
                        Text(
                            "⏰ Nhắc lúc ${"%02d".format(h.reminderHour)}:${"%02d".format(h.reminderMinute ?: 0)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Xóa") }
                FilledIconButton(
                    onClick = onCheckIn,
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = accent)
                ) {
                    Icon(Icons.Default.Check, "Check-in")
                }
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { ui.progress },
                modifier = Modifier.fillMaxWidth(),
                color = accent
            )
            Text(
                if (ui.completed) "🎉 Hoàn thành mục tiêu ${h.frequency.unit}!"
                else "${ui.done}/${h.targetCount} lần ${h.frequency.unit}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CheckInDialog(
    habitName: String,
    onDismiss: () -> Unit,
    onConfirm: (mood: Int?, note: String?) -> Unit
) {
    var mood by remember { mutableStateOf<Int?>(null) }
    var note by remember { mutableStateOf("") }
    val moods = listOf(1 to "😞", 2 to "😕", 3 to "😐", 4 to "🙂", 5 to "😄")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Check-in: $habitName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Cảm nhận của bạn (không bắt buộc)", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    moods.forEach { (value, emoji) ->
                        val selected = mood == value
                        FilterChip(
                            selected = selected,
                            onClick = { mood = if (selected) null else value },
                            label = { Text(emoji, style = MaterialTheme.typography.titleMedium) }
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Ghi chú (không bắt buộc)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    minLines = 2,
                    maxLines = 4
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(mood, note.trim().ifBlank { null }) }) {
                Text("Check-in")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HabitDialog(
    habit: Habit?,
    onDismiss: () -> Unit,
    onSave: (String, Frequency, Int, Int?, Int?, String, String) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(habit?.name ?: "") }
    var freq by remember { mutableStateOf(habit?.frequency ?: Frequency.DAILY) }
    var target by remember { mutableIntStateOf(habit?.targetCount ?: 1) }
    var reminderEnabled by remember { mutableStateOf(habit?.reminderHour != null) }
    var reminderHour by remember { mutableIntStateOf(habit?.reminderHour ?: 8) }
    var reminderMinute by remember { mutableIntStateOf(habit?.reminderMinute ?: 0) }
    var icon by remember { mutableStateOf(habit?.icon ?: HabitPresets.defaultIcon) }
    var colorHex by remember { mutableStateOf(habit?.colorHex ?: HabitPresets.defaultColor) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (habit == null) "Đặt mục tiêu mới" else "Sửa mục tiêu") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tên thói quen (vd: Uống nước)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    singleLine = true
                )
                Text("Chu kỳ", style = MaterialTheme.typography.labelLarge)
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Frequency.entries.forEach {
                        FilterChip(
                            selected = freq == it,
                            onClick = { freq = it },
                            label = { Text(it.label, maxLines = 1) }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Số lần mỗi chu kỳ:", Modifier.weight(1f))
                    IconButton(onClick = { if (target > 1) target-- }) {
                        Text("−", style = MaterialTheme.typography.titleLarge)
                    }
                    Text("$target", style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = { if (target < 99) target++ }) { Icon(Icons.Default.Add, "Tăng") }
                }

                Divider()

                Text("Biểu tượng", style = MaterialTheme.typography.labelLarge)
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HabitPresets.icons.forEach { emoji ->
                        val selected = icon == emoji
                        Box(
                            Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { icon = emoji },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(emoji, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }

                Text("Màu sắc", style = MaterialTheme.typography.labelLarge)
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HabitPresets.colors.forEach { (hex, _) ->
                        val selected = colorHex == hex
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(habitColor(hex))
                                .border(
                                    width = if (selected) 3.dp else 0.dp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    shape = CircleShape
                                )
                                .clickable { colorHex = hex }
                        )
                    }
                }

                Divider()

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Nhắc nhở hàng ngày", Modifier.weight(1f))
                    Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                }
                if (reminderEnabled) {
                    OutlinedButton(onClick = {
                        TimePickerDialog(
                            context,
                            { _, h, m -> reminderHour = h; reminderMinute = m },
                            reminderHour, reminderMinute, true
                        ).show()
                    }) {
                        Text("Giờ nhắc: ${"%02d".format(reminderHour)}:${"%02d".format(reminderMinute)}")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    onSave(
                        name.trim(), freq, target,
                        if (reminderEnabled) reminderHour else null,
                        if (reminderEnabled) reminderMinute else null,
                        icon, colorHex
                    )
                }
            ) { Text("Lưu") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } }
    )
}
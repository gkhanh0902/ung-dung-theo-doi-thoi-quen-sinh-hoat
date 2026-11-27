package com.example.myapplication.ui

import android.app.TimePickerDialog
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.Frequency
import com.example.myapplication.data.Habit
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitScreen(vm: HabitViewModel) {
    val items by vm.habits.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Habit?>(null) }
    var checkingIn by remember { mutableStateOf<Habit?>(null) }
    var deleting by remember { mutableStateOf<Habit?>(null) }

    val todayText = remember {
        val formatter = DateTimeFormatter.ofPattern("EEEE, dd/MM", Locale("vi", "VN"))
        LocalDate.now().format(formatter).replaceFirstChar { it.uppercase() }
    }

    AppGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    title = {
                        Column {
                            Text("Thói quen của tôi", fontWeight = FontWeight.Bold)
                            Text(
                                todayText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { editing = null; showDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Thêm thói quen", fontWeight = FontWeight.SemiBold) }
                )
            }
        ) { padding ->
            if (items.isEmpty()) {
                EmptyState(Modifier.fillMaxSize().padding(padding))
            } else {
                LazyColumn(
                    Modifier.padding(padding),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        OverviewCard(done = items.count { it.completed }, total = items.size)
                    }
                    items(items, key = { it.habit.id }) { ui ->
                        HabitCard(
                            ui,
                            onCheckIn = { checkingIn = ui.habit },
                            onEdit = { editing = ui.habit; showDialog = true },
                            onDelete = { deleting = ui.habit }
                        )
                    }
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

    deleting?.let { habit ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            shape = RoundedCornerShape(24.dp),
            title = { Text("Xóa thói quen?") },
            text = { Text("“${habit.name}” và toàn bộ lịch sử check-in sẽ bị xóa.") },
            confirmButton = {
                TextButton(onClick = { vm.delete(habit); deleting = null }) {
                    Text("Xóa", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Hủy") } }
        )
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 3.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🌱", fontSize = 64.sp)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Chưa có thói quen nào",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Bắt đầu bằng một thói quen nhỏ ngay hôm nay",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun OverviewCard(done: Int, total: Int) {
    val fraction = if (total == 0) 0f else done.toFloat() / total
    val animated by animateFloatAsState(fraction, label = "overview")
    val primary = MaterialTheme.colorScheme.primary

    val greeting = remember {
        when (LocalTime.now().hour) {
            in 5..11 -> "Chào buổi sáng ☀️"
            in 12..17 -> "Chào buổi chiều 🌤️"
            else -> "Chào buổi tối 🌙"
        }
    }
    val subtitle = when {
        total == 0 -> "Hãy tạo thói quen đầu tiên nhé"
        done == total -> "Tuyệt vời! Bạn đã hoàn thành tất cả 🎉"
        else -> "Đã hoàn thành $done/$total mục tiêu hôm nay"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(primary, primary.copy(alpha = 0.78f))
                    )
                )
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        greeting,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                Spacer(Modifier.width(16.dp))
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { animated },
                        modifier = Modifier.size(64.dp),
                        strokeWidth = 7.dp,
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )
                    Text(
                        "${(fraction * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitCard(ui: HabitUi, onCheckIn: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    val h = ui.habit
    val accent = habitColor(h.colorHex)
    val progress by animateFloatAsState(ui.progress, label = "progress")
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.85f else 1f, label = "scale")
    val shape = RoundedCornerShape(22.dp)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onEdit),
        shape = shape,
        color = Color.White,
        shadowElevation = 3.dp,
        border = BorderStroke(
            width = if (ui.completed) 1.5.dp else 1.dp,
            color = accent.copy(alpha = if (ui.completed) 0.55f else 0.22f)
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(h.icon, fontSize = 25.sp)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        h.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1A1C1E)
                    )
                    Text(
                        "${h.frequency.label} • mục tiêu ${h.targetCount} lần",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (h.reminderHour != null) {
                        Text(
                            "⏰ ${"%02d".format(h.reminderHour)}:${"%02d".format(h.reminderMinute ?: 0)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Xóa",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
                FilledIconButton(
                    onClick = onCheckIn,
                    modifier = Modifier.size(46.dp).scale(scale),
                    interactionSource = interaction,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (ui.completed) accent.copy(alpha = 0.18f) else accent,
                        contentColor = if (ui.completed) accent else Color.White
                    )
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Check-in")
                }
            }
            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = accent,
                trackColor = accent.copy(alpha = 0.15f)
            )
            Spacer(Modifier.height(8.dp))
            if (ui.completed) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accent.copy(alpha = 0.14f)
                ) {
                    Text(
                        "🎉 Hoàn thành mục tiêu ${h.frequency.unit}!",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
            } else {
                Text(
                    "${ui.done}/${h.targetCount} lần ${h.frequency.unit}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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
        shape = RoundedCornerShape(24.dp),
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
        shape = RoundedCornerShape(24.dp),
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
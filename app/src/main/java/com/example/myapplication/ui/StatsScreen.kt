package com.example.myapplication.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.DayOfWeek
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(vm: HabitViewModel) {
    val stats by vm.statsList.collectAsState()

    AppGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    title = { Text("Thống kê", fontWeight = FontWeight.Bold) }
                )
            }
        ) { padding ->
            if (stats.isEmpty()) {
                Column(
                    Modifier.fillMaxSize().padding(padding).padding(32.dp),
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
                            Text("📊", fontSize = 64.sp)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "Chưa có dữ liệu thống kê",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Thêm thói quen và check-in để xem tiến trình của bạn",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    Modifier.padding(padding),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item { SummaryCard(stats) }
                    items(stats, key = { it.habit.id }) { s -> StatsCard(s) }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(stats: List<HabitStatsUi>) {
    val totalCheckIns = stats.sumOf { it.last14Days.sum() }
    val best = stats.maxByOrNull { it.streak }
    val bestText = if (best == null || best.streak == 0) "0" else "${best.streak} ${best.habit.frequency.noun}"
    val primary = MaterialTheme.colorScheme.primary

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(primary, primary.copy(alpha = 0.78f))
                    )
                )
                .padding(20.dp)
        ) {
            Text(
                "Tổng quan 14 ngày qua",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile("${stats.size}", "Thói quen", Color.White, Modifier.weight(1f), onDark = true)
                StatTile("$totalCheckIns", "Lượt check-in", Color.White, Modifier.weight(1f), onDark = true)
                StatTile("🔥 $bestText", "Chuỗi tốt nhất", Color.White, Modifier.weight(1f), onDark = true)
            }
        }
    }
}

@Composable
private fun StatsCard(s: HabitStatsUi) {
    val h = s.habit
    val accent = habitColor(h.colorHex)
    val shape = RoundedCornerShape(22.dp)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = Color.White,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(h.icon, fontSize = 22.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column {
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
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile("🔥 ${s.streak} ${h.frequency.noun}", "Chuỗi liên tiếp", accent, Modifier.weight(1f))
                StatTile("${s.completionRatePercent}%", "Hoàn thành", accent, Modifier.weight(1f))
                StatTile("${s.last14Days.sum()}", "Check-in 14 ngày", accent, Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            DayBarChart(s.last14Days, accent)
            Spacer(Modifier.height(6.dp))
            Text(
                "14 ngày gần nhất, hôm nay ở ngoài cùng bên phải",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatTile(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onDark: Boolean = false
) {
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (onDark) Color.White.copy(alpha = 0.16f) else accent.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 10.dp)
    ) {
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (onDark) Color.White else Color(0xFF1A1C1E),
            maxLines = 1
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (onDark) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

/** Biểu đồ cột: mỗi cột là một ngày, cột hôm nay (ngoài cùng bên phải) đậm nhất, có nhãn T2..CN. */
@Composable
private fun DayBarChart(values: List<Int>, color: Color) {
    val maxVal = (values.maxOrNull() ?: 0).coerceAtLeast(1)
    val grow = remember { Animatable(0f) }
    LaunchedEffect(Unit) { grow.animateTo(1f, tween(700)) }
    val today = LocalDate.now()
    val maxBar = 68.dp

    Row(
        Modifier.fillMaxWidth().height(maxBar + 38.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        values.forEachIndexed { i, v ->
            val isToday = i == values.size - 1
            val day = today.minusDays((values.size - 1 - i).toLong())
            val barHeight = if (v == 0) 4.dp else maxOf(10.dp, maxBar * (v.toFloat() / maxVal))
            val alpha = when {
                v == 0 -> 0.18f
                isToday -> 1f
                else -> 0.65f
            }

            Column(
                Modifier.weight(1f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                if (v > 0) {
                    Text(
                        "$v",
                        fontSize = 9.sp,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                        color = if (isToday) color else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(2.dp))
                }
                Box(
                    Modifier
                        .padding(horizontal = 2.5.dp)
                        .fillMaxWidth()
                        .height(barHeight * grow.value)
                        .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                        .background(color.copy(alpha = alpha))
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    dayLabel(day.dayOfWeek),
                    fontSize = 9.sp,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    softWrap = false,
                    color = if (isToday) color else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun dayLabel(d: DayOfWeek): String = when (d) {
    DayOfWeek.MONDAY -> "T2"
    DayOfWeek.TUESDAY -> "T3"
    DayOfWeek.WEDNESDAY -> "T4"
    DayOfWeek.THURSDAY -> "T5"
    DayOfWeek.FRIDAY -> "T6"
    DayOfWeek.SATURDAY -> "T7"
    DayOfWeek.SUNDAY -> "CN"
}
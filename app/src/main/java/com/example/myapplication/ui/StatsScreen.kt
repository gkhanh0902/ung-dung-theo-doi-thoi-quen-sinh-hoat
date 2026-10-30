package com.example.myapplication.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(vm: HabitViewModel) {
    val stats by vm.statsList.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Thống kê") }) }) { padding ->
        if (stats.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(
                    "Chưa có dữ liệu.\nHãy thêm thói quen và check-in để xem tiến trình.",
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(stats, key = { it.habit.id }) { s -> StatsCard(s) }
            }
        }
    }
}

@Composable
private fun StatsCard(s: HabitStatsUi) {
    val accent = habitColor(s.habit.colorHex)
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(36.dp).clip(CircleShape).background(accent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(s.habit.icon, style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.width(10.dp))
                Text(s.habit.name, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                StatBadge("🔥 ${s.streak} ${s.habit.frequency.noun}", "Chuỗi liên tiếp")
                StatBadge("${s.completionRatePercent}%", "Tỉ lệ hoàn thành")
            }
            Spacer(Modifier.height(16.dp))
            MiniBarChart(s.last14Days, accent, Modifier.fillMaxWidth().height(70.dp))
            Spacer(Modifier.height(4.dp))
            Text("Số lần check-in — 14 ngày gần nhất", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun StatBadge(value: String, label: String) {
    Column {
        Text(value, style = MaterialTheme.typography.titleMedium)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun MiniBarChart(values: List<Int>, barColor: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    val maxVal = (values.maxOrNull() ?: 0).coerceAtLeast(1)
    Canvas(modifier) {
        val barCount = values.size
        if (barCount == 0) return@Canvas
        val gap = 3.dp.toPx()
        val barWidth = (size.width - gap * (barCount - 1)) / barCount
        values.forEachIndexed { i, v ->
            val barHeight = if (v == 0) 2.dp.toPx() else (v.toFloat() / maxVal) * size.height
            val x = i * (barWidth + gap)
            drawRoundRect(
                color = if (v > 0) barColor else barColor.copy(alpha = 0.2f),
                topLeft = Offset(x, size.height - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(3.dp.toPx())
            )
        }
    }
}

package com.example.myapplication.ui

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerformanceScreen(vm: HabitViewModel) {
    val stats by vm.statsList.collectAsState()
    val points by vm.totalPoints.collectAsState()
    val level = PerformanceEvaluator.levelInfo(points)

    Scaffold(topBar = { TopAppBar(title = { Text("Đánh giá") }) }) { padding ->
        if (stats.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(
                    "Chưa có dữ liệu.\nHãy tạo và check-in thói quen để bắt đầu nhận điểm thưởng.",
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { LevelCard(level) }
                item {
                    Text(
                        "Đánh giá từng thói quen",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(stats, key = { it.habit.id }) { s -> EvaluationCard(s) }
            }
        }
    }
}

@Composable
private fun LevelCard(level: LevelInfo) {
    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(20.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(level.emoji, style = MaterialTheme.typography.displayMedium)
            Spacer(Modifier.height(8.dp))
            Text(level.title, style = MaterialTheme.typography.titleLarge)
            Text("${level.points} điểm", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(progress = { level.progress }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(4.dp))
            Text(
                if (level.nextThreshold != null)
                    "Còn ${level.nextThreshold - level.points} điểm để lên cấp tiếp theo"
                else "Bạn đã đạt cấp cao nhất!",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun EvaluationCard(s: HabitStatsUi) {
    val eval = PerformanceEvaluator.evaluationFor(s.completionRatePercent)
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
                Column {
                    Text(s.habit.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${eval.emoji} ${eval.label} • ${s.completionRatePercent}% hoàn thành",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(eval.suggestion, style = MaterialTheme.typography.bodySmall)
        }
    }
}

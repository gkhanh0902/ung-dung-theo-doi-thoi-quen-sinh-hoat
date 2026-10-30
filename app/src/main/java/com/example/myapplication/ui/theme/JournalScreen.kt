package com.example.myapplication.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(vm: HabitViewModel) {
    val entries by vm.journal.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Nhật ký") }) }) { padding ->
        if (entries.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(
                    "Chưa có ghi chú nào.\nKhi check-in một thói quen, bạn có thể thêm cảm nhận và ghi chú — chúng sẽ hiện ở đây.",
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(entries, key = { it.logId }) { e -> JournalItem(e) }
            }
        }
    }
}

@Composable
private fun JournalItem(e: JournalEntryUi) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (e.mood != null) {
                    Text(moodEmoji(e.mood), style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.width(8.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(e.habitName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        LocalDate.ofEpochDay(e.epochDay).format(dateFormatter),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            if (!e.note.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(e.note, style = MaterialTheme.typography.bodyMedium)
            } else if (e.mood == null) {
                Spacer(Modifier.height(4.dp))
                Text("Đã check-in", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

private fun moodEmoji(mood: Int): String = when (mood) {
    1 -> "😞"
    2 -> "😕"
    3 -> "😐"
    4 -> "🙂"
    5 -> "😄"
    else -> "❓"
}

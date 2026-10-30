package com.example.myapplication.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.*
import com.example.myapplication.notifications.ReminderScheduler
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

data class HabitUi(val habit: Habit, val done: Int) {
    val progress: Float get() = (done.toFloat() / habit.targetCount).coerceIn(0f, 1f)
    val completed: Boolean get() = done >= habit.targetCount
}

data class HabitStatsUi(
    val habit: Habit,
    val streak: Int,
    val completionRatePercent: Int,
    val last14Days: List<Int>
)

data class JournalEntryUi(
    val logId: Long,
    val habitName: String,
    val epochDay: Long,
    val mood: Int?,
    val note: String?
)

class HabitViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).habitDao()

    val habits: StateFlow<List<HabitUi>> =
        combine(dao.observeHabits(), dao.observeLogs()) { habits, logs ->
            habits.map { h ->
                val range = periodRange(h.frequency)
                val done = logs.count { it.habitId == h.id && it.epochDay in range }
                HabitUi(h, done)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val statsList: StateFlow<List<HabitStatsUi>> =
        combine(dao.observeHabits(), dao.observeLogs()) { habits, logs ->
            habits.map { h ->
                val dates = logs.filter { it.habitId == h.id }.map { LocalDate.ofEpochDay(it.epochDay) }
                HabitStatsUi(
                    habit = h,
                    streak = HabitStats.streak(h, dates.toSet()),
                    completionRatePercent = HabitStats.completionRate(h, dates.toSet()),
                    last14Days = HabitStats.recentDailyCounts(dates)
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalPoints: StateFlow<Int> =
        combine(dao.observeLogs(), statsList) { logs, stats ->
            val basePoints = logs.size * 10
            val streakBonus = stats.sumOf { it.streak } * 20
            basePoints + streakBonus
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val journal: StateFlow<List<JournalEntryUi>> =
        combine(dao.observeHabits(), dao.observeLogs()) { habits, logs ->
            logs.sortedByDescending { it.epochDay }.mapNotNull { log ->
                val habitName = habits.find { it.id == log.habitId }?.name ?: return@mapNotNull null
                JournalEntryUi(log.id, habitName, log.epochDay, log.mood, log.note)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun periodRange(f: Frequency): LongRange {
        val today = LocalDate.now()
        val (start, end) = when (f) {
            Frequency.DAILY -> today to today
            Frequency.WEEKLY -> today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) to
                    today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
            Frequency.MONTHLY -> today.withDayOfMonth(1) to today.with(TemporalAdjusters.lastDayOfMonth())
        }
        return start.toEpochDay()..end.toEpochDay()
    }

    fun save(
        existing: Habit?,
        name: String,
        frequency: Frequency,
        target: Int,
        reminderHour: Int?,
        reminderMinute: Int?,
        icon: String,
        colorHex: String
    ) = viewModelScope.launch {
        val app = getApplication<Application>()
        val id = if (existing == null) {
            dao.insertHabit(
                Habit(
                    name = name, frequency = frequency, targetCount = target,
                    reminderHour = reminderHour, reminderMinute = reminderMinute,
                    icon = icon, colorHex = colorHex
                )
            )
        } else {
            dao.updateHabit(
                existing.copy(
                    name = name, frequency = frequency, targetCount = target,
                    reminderHour = reminderHour, reminderMinute = reminderMinute,
                    icon = icon, colorHex = colorHex
                )
            )
            existing.id
        }

        ReminderScheduler.cancel(app, id)
        if (reminderHour != null) {
            ReminderScheduler.schedule(
                app,
                Habit(
                    id = id, name = name, frequency = frequency, targetCount = target,
                    reminderHour = reminderHour, reminderMinute = reminderMinute,
                    icon = icon, colorHex = colorHex
                )
            )
        }
    }

    fun checkIn(habit: Habit, note: String? = null, mood: Int? = null) = viewModelScope.launch {
        dao.insertLog(
            HabitLog(
                habitId = habit.id,
                epochDay = LocalDate.now().toEpochDay(),
                note = note,
                mood = mood
            )
        )
    }

    fun delete(habit: Habit) = viewModelScope.launch {
        ReminderScheduler.cancel(getApplication(), habit.id)
        dao.deleteLogsOf(habit.id)
        dao.deleteHabit(habit)
    }
}

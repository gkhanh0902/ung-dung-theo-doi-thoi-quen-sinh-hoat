
package com.example.myapplication.ui

import com.example.myapplication.data.Frequency
import com.example.myapplication.data.Habit
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** Tính chuỗi ngày liên tiếp (streak), tỉ lệ hoàn thành và lịch sử check-in. */
object HabitStats {

    fun periodRange(frequency: Frequency, date: LocalDate): ClosedRange<LocalDate> = when (frequency) {
        Frequency.DAILY -> date..date
        Frequency.WEEKLY -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))..
                date.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        Frequency.MONTHLY -> date.withDayOfMonth(1)..date.with(TemporalAdjusters.lastDayOfMonth())
    }

    private fun previousPeriod(frequency: Frequency, date: LocalDate): LocalDate = when (frequency) {
        Frequency.DAILY -> date.minusDays(1)
        Frequency.WEEKLY -> date.minusWeeks(1)
        Frequency.MONTHLY -> date.minusMonths(1)
    }

    /** Số chu kỳ liên tiếp (đến hiện tại) đã đạt mục tiêu. Chu kỳ hiện tại chưa xong không làm đứt chuỗi. */
    fun streak(habit: Habit, logDates: Set<LocalDate>): Int {
        var count = 0
        var cursor = LocalDate.now()
        var isCurrentPeriod = true
        while (true) {
            val range = periodRange(habit.frequency, cursor)
            val done = logDates.count { it in range }
            if (done >= habit.targetCount) {
                count++
            } else if (!isCurrentPeriod) {
                break
            }
            isCurrentPeriod = false
            cursor = previousPeriod(habit.frequency, cursor)
        }
        return count
    }

    /** % số chu kỳ gần đây (mặc định 7) đã đạt mục tiêu. */
    fun completionRate(habit: Habit, logDates: Set<LocalDate>, periods: Int = 7): Int {
        var completed = 0
        var cursor = LocalDate.now()
        repeat(periods) {
            val range = periodRange(habit.frequency, cursor)
            if (logDates.count { it in range } >= habit.targetCount) completed++
            cursor = previousPeriod(habit.frequency, cursor)
        }
        return (completed * 100) / periods
    }

    /** Số lần check-in mỗi ngày trong [days] ngày gần nhất; phần tử cuối là hôm nay. */
    fun recentDailyCounts(logDates: List<LocalDate>, days: Int = 14): List<Int> {
        val today = LocalDate.now()
        return (days - 1 downTo 0).map { offset ->
            val day = today.minusDays(offset.toLong())
            logDates.count { it == day }
        }
    }
}

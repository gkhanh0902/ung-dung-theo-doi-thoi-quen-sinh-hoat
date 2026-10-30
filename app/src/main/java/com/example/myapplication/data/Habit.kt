package com.example.myapplication.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class Frequency(val label: String, val unit: String, val noun: String) {
    DAILY("Hàng ngày", "hôm nay", "ngày"),
    WEEKLY("Hàng tuần", "tuần này", "tuần"),
    MONTHLY("Hàng tháng", "tháng này", "tháng")
}

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val frequency: Frequency,
    val targetCount: Int,
    val reminderHour: Int? = null,
    val reminderMinute: Int? = null,
    val icon: String = "⭐",
    val colorHex: String = "4FA8E0"
)

@Entity(tableName = "habit_logs", indices = [Index("habitId")])
data class HabitLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val epochDay: Long,
    val note: String? = null,
    val mood: Int? = null
)

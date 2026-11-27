package com.example.myapplication.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.myapplication.data.Habit
import java.util.Calendar

/** Đặt / hủy báo thức hàng ngày chính xác từng phút cho từng thói quen bằng AlarmManager. */
object ReminderScheduler {

    fun schedule(context: Context, habit: Habit) {
        val hour = habit.reminderHour ?: return
        val minute = habit.reminderMinute ?: 0
        val triggerTime = nextTrigger(hour, minute, allowToday = true)
        setAlarm(context, habit.id, habit.name, hour, minute, triggerTime)
    }

    fun rescheduleNextDay(context: Context, habitId: Long, habitName: String, hour: Int, minute: Int) {
        val triggerTime = nextTrigger(hour, minute, allowToday = false)
        setAlarm(context, habitId, habitName, hour, minute, triggerTime)
    }

    fun cancel(context: Context, habitId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent(context, habitId, "", 0, 0))
    }

    private fun nextTrigger(hour: Int, minute: Int, allowToday: Boolean): Long =
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            val now = System.currentTimeMillis()
            if (!allowToday || timeInMillis <= now) add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis

    private fun setAlarm(
        context: Context,
        habitId: Long,
        habitName: String,
        hour: Int,
        minute: Int,
        triggerTime: Long
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val operation = pendingIntent(context, habitId, habitName, hour, minute)

        val canScheduleExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canScheduleExact) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                operation
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                operation
            )
        }
    }

    private fun pendingIntent(
        context: Context,
        habitId: Long,
        habitName: String,
        hour: Int,
        minute: Int
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_HABIT_ID, habitId)
            putExtra(ReminderReceiver.EXTRA_HABIT_NAME, habitName)
            putExtra(ReminderReceiver.EXTRA_HOUR, hour)
            putExtra(ReminderReceiver.EXTRA_MINUTE, minute)
        }
        return PendingIntent.getBroadcast(
            context,
            habitId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
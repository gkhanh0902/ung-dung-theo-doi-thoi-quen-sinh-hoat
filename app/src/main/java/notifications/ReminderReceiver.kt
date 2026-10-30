package com.example.myapplication.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Được gọi đúng giờ hẹn: hiển thị thông báo rồi tự đặt lại lịch cho ngày hôm sau. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getLongExtra(EXTRA_HABIT_ID, -1L)
        val habitName = intent.getStringExtra(EXTRA_HABIT_NAME) ?: return
        val hour = intent.getIntExtra(EXTRA_HOUR, -1)
        val minute = intent.getIntExtra(EXTRA_MINUTE, 0)
        if (habitId == -1L || hour == -1) return

        NotificationHelper.createChannel(context)
        NotificationHelper.show(context, habitId, habitName)
        ReminderScheduler.rescheduleNextDay(context, habitId, habitName, hour, minute)
    }

    companion object {
        const val EXTRA_HABIT_ID = "habit_id"
        const val EXTRA_HABIT_NAME = "habit_name"
        const val EXTRA_HOUR = "hour"
        const val EXTRA_MINUTE = "minute"
    }
}


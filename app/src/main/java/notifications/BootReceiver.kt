package com.example.myapplication.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.myapplication.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Sau khi khởi động lại máy, AlarmManager bị xóa hết — nên phải đặt lại báo thức. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.get(context).habitDao()
                val habits = dao.observeHabits().first()
                habits.filter { it.reminderHour != null }.forEach { habit ->
                    ReminderScheduler.schedule(context, habit)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}



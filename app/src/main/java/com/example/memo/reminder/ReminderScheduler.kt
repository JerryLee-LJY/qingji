package com.example.memo.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.memo.Note

object ReminderScheduler {
    private const val ACTION_REMIND = "com.example.memo.action.REMIND"
    const val EXTRA_NOTE_ID = "note_id"

    /** 按当前数据同步闹钟：开启提醒且未完成且未过期的设置闹钟，其余取消。 */
    fun sync(context: Context, notes: List<Note>) {
        val appContext = context.applicationContext
        val am = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()
        for (note in notes) {
            val pi = pendingIntent(appContext, note.id)
            if (note.remind && !note.completed && note.dueAt > now) {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, note.dueAt, pi)
                    } else {
                        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, note.dueAt, pi)
                    }
                } catch (e: SecurityException) {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, note.dueAt, pi)
                }
            } else {
                am.cancel(pi)
            }
        }
    }

    fun cancel(context: Context, noteId: String) {
        val appContext = context.applicationContext
        val am = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pendingIntent(appContext, noteId))
    }

    private fun pendingIntent(context: Context, noteId: String): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
            .setAction(ACTION_REMIND)
            .putExtra(EXTRA_NOTE_ID, noteId)
        return PendingIntent.getBroadcast(
            context,
            noteId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

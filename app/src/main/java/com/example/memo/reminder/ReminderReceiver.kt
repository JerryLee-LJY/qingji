package com.example.memo.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.memo.NotesStore

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val noteId = intent.getStringExtra(ReminderScheduler.EXTRA_NOTE_ID) ?: return
        val pending = goAsync()
        Thread {
            try {
                val appContext = context.applicationContext
                val note = NotesStore(appContext).load().firstOrNull { it.id == noteId }
                if (note != null && note.remind && !note.completed) {
                    NotificationHelper.showReminder(appContext, note)
                }
            } finally {
                pending.finish()
            }
        }.start()
    }
}

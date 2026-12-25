package com.example.memo.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.memo.NotesStore
import com.example.memo.SettingsStore
import com.example.memo.widget.CountdownWidgetProvider
import com.example.memo.widget.MemoWidgetProvider

/** 手机重启后重新安排提醒，并更新桌面小组件。 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val pending = goAsync()
        Thread {
            try {
                val appContext = context.applicationContext
                val notes = NotesStore(appContext).loadNormalized()
                ReminderScheduler.sync(appContext, notes)
                MemoWidgetProvider.updateAll(appContext)
                CountdownWidgetProvider.updateAll(appContext)
                TodayNotification.update(
                    appContext,
                    notes,
                    SettingsStore.load(appContext).todayNotification,
                )
            } finally {
                pending.finish()
            }
        }.start()
    }
}

package com.example.memo.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.app.PendingIntent
import android.widget.RemoteViews
import com.example.memo.MainActivity
import com.example.memo.NotesStore
import com.example.memo.R
import com.example.memo.SettingsStore
import com.example.memo.reminder.TodayNotification
import com.example.memo.completeNote
import com.example.memo.reminder.ReminderScheduler
import com.example.memo.ui.paletteAccentColor

class MemoWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        for (id in appWidgetIds) updateWidget(context, appWidgetManager, id)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle,
    ) {
        updateWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_COMPLETE, ACTION_REFRESH -> runAsync(context, intent)
            else -> super.onReceive(context, intent)
        }
    }

    private fun runAsync(context: Context, intent: Intent) {
        val pending = goAsync()
        val appContext = context.applicationContext
        Thread {
            try {
                val store = NotesStore(appContext)
                when (intent.action) {
                    ACTION_COMPLETE -> {
                        val id = intent.getStringExtra(EXTRA_NOTE_ID)
                        if (id != null) {
                            val before = store.loadNormalized()
                            val target = before.firstOrNull { it.id == id }
                            if (target != null && !target.locked) {
                                val after = before.completeNote(id, System.currentTimeMillis())
                                if (after !== before) {
                                    store.save(after)
                                    ReminderScheduler.sync(appContext, after)
                                    updateAll(appContext)
                                    TodayNotification.update(
                                        appContext,
                                        after,
                                        SettingsStore.load(appContext).todayNotification,
                                    )
                                }
                            }
                        }
                    }
                    ACTION_REFRESH -> {
                        val notes = store.loadNormalized()
                        ReminderScheduler.sync(appContext, notes)
                        updateAll(appContext)
                        TodayNotification.update(
                            appContext,
                            notes,
                            SettingsStore.load(appContext).todayNotification,
                        )
                    }
                }
            } finally {
                pending.finish()
            }
        }.start()
    }

    companion object {
        const val ACTION_COMPLETE = "com.example.memo.widget.ACTION_COMPLETE"
        const val ACTION_REFRESH = "com.example.memo.widget.ACTION_REFRESH"
        private const val EXTRA_NOTE_ID = "note_id"

        fun updateAll(context: Context) {
            val appContext = context.applicationContext
            val mgr = AppWidgetManager.getInstance(appContext)
            val ids = mgr.getAppWidgetIds(ComponentName(appContext, MemoWidgetProvider::class.java))
            for (id in ids) updateWidget(appContext, mgr, id)
        }

        private fun updateWidget(context: Context, mgr: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_memo)
            val accent = paletteAccentColor(SettingsStore.load(context).palette)
            views.setInt(R.id.widget_new, "setColorFilter", accent)
            views.setInt(R.id.widget_refresh, "setColorFilter", accent)

            val newIntent = Intent(context, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_OPEN_NEW, true)
                .addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
            views.setOnClickPendingIntent(
                R.id.widget_new,
                PendingIntent.getActivity(
                    context,
                    9101,
                    newIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                ),
            )
            val refreshIntent = Intent(context, MemoWidgetProvider::class.java).setAction(ACTION_REFRESH)
            views.setOnClickPendingIntent(
                R.id.widget_refresh,
                PendingIntent.getBroadcast(
                    context,
                    9102,
                    refreshIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                ),
            )

            // 集合小组件：列表数据由 MemoWidgetService 提供，可上下滑动查看今天的全部未完成事项。
            val serviceIntent = Intent(context, MemoWidgetService::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                data = Uri.parse(toUri(Intent.URI_INTENT_SCHEME))
            }
            views.setRemoteAdapter(R.id.widget_list, serviceIntent)
            views.setEmptyView(R.id.widget_list, R.id.widget_empty)

            // 集合项点击统一走透明中转页：完成 or 打开详情。
            val templateIntent = Intent(context, MemoWidgetActionActivity::class.java)
            val templateFlags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
            views.setPendingIntentTemplate(
                R.id.widget_list,
                PendingIntent.getActivity(context, 9103, templateIntent, templateFlags),
            )

            mgr.updateAppWidget(appWidgetId, views)
            // 通知系统重新调用 RemoteViewsFactory.onDataSetChanged()，刷新列表内容。
            mgr.notifyAppWidgetViewDataChanged(appWidgetId, R.id.widget_list)
        }
    }
}

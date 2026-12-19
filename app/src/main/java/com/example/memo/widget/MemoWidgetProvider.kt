package com.example.memo.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.memo.MainActivity
import com.example.memo.NotesStore
import com.example.memo.R
import com.example.memo.SettingsStore
import com.example.memo.reminder.TodayNotification
import com.example.memo.subtaskProgress
import com.example.memo.completeNote
import com.example.memo.reminder.ReminderScheduler
import com.example.memo.sortedForDisplay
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
                android.app.PendingIntent.getActivity(
                    context,
                    9101,
                    newIntent,
                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE,
                ),
            )
            val refreshIntent = Intent(context, MemoWidgetProvider::class.java).setAction(ACTION_REFRESH)
            views.setOnClickPendingIntent(
                R.id.widget_refresh,
                android.app.PendingIntent.getBroadcast(
                    context,
                    9102,
                    refreshIntent,
                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE,
                ),
            )

            val notes = NotesStore(context).loadNormalized()
                .filter { !it.completed && !it.locked }
                .sortedForDisplay()

            views.removeAllViews(R.id.widget_list)
            if (notes.isEmpty()) {
                views.addView(
                    R.id.widget_list,
                    RemoteViews(context.packageName, R.layout.widget_empty),
                )
            } else {
                val options = mgr.getAppWidgetOptions(appWidgetId)
                val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
                val maxRows = if (minHeight > 0) ((minHeight - 55) / 34).coerceIn(1, 8) else 4
                for (note in notes.take(maxRows)) {
                    val row = RemoteViews(context.packageName, R.layout.widget_row)
                    row.setInt(R.id.row_complete, "setColorFilter", accent)
                    val progress = note.subtaskProgress()
                    row.setTextViewText(R.id.row_title, note.title.ifBlank { "无标题" })
                    if (progress != null) {
                        row.setTextViewText(R.id.row_progress, progress)
                        row.setViewVisibility(R.id.row_progress, android.view.View.VISIBLE)
                    } else {
                        row.setViewVisibility(R.id.row_progress, android.view.View.GONE)
                    }

                    val completeIntent = Intent(context, MemoWidgetProvider::class.java)
                        .setAction(ACTION_COMPLETE)
                        .putExtra(EXTRA_NOTE_ID, note.id)
                    row.setOnClickPendingIntent(
                        R.id.row_complete,
                        android.app.PendingIntent.getBroadcast(
                            context,
                            ("c:" + note.id).hashCode(),
                            completeIntent,
                            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE,
                        ),
                    )

                    val openIntent = Intent(context, NoteQuickViewActivity::class.java)
                        .putExtra(NoteQuickViewActivity.EXTRA_NOTE_ID, note.id)
                        .addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                        )
                    row.setOnClickPendingIntent(
                        R.id.row_title,
                        android.app.PendingIntent.getActivity(
                            context,
                            ("o:" + note.id).hashCode(),
                            openIntent,
                            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE,
                        ),
                    )
                    views.addView(R.id.widget_list, row)
                }
            }
            mgr.updateAppWidget(appWidgetId, views)
        }
    }
}

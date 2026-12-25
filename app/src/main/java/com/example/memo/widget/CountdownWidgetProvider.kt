package com.example.memo.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.example.memo.R
import com.example.memo.SettingsStore
import com.example.memo.dayDiff
import com.example.memo.ui.paletteAccentColor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class CountdownWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        for (id in appWidgetIds) updateWidget(context, appWidgetManager, id)
        scheduleNext(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle,
    ) {
        updateWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        for (id in appWidgetIds) CountdownStore.remove(context, id)
        super.onDeleted(context, appWidgetIds)
    }

    override fun onEnabled(context: Context) {
        scheduleNext(context)
    }

    override fun onDisabled(context: Context) {
        cancelTick(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_TICK) {
            updateAll(context)
        } else {
            super.onReceive(context, intent)
        }
    }

    companion object {
        const val ACTION_TICK = "com.example.memo.countdown.ACTION_TICK"
        private const val REQUEST_TICK = 9301

        fun updateAll(context: Context) {
            val appContext = context.applicationContext
            val mgr = AppWidgetManager.getInstance(appContext)
            val ids = mgr.getAppWidgetIds(
                ComponentName(appContext, CountdownWidgetProvider::class.java)
            )
            for (id in ids) updateWidget(appContext, mgr, id)
            if (ids.isEmpty()) cancelTick(appContext) else scheduleNext(appContext)
        }

        private fun updateWidget(context: Context, mgr: AppWidgetManager, appWidgetId: Int) {
            val events = CountdownStore.rolloverIfNeeded(context, appWidgetId)
            val views = RemoteViews(context.packageName, R.layout.widget_countdown)
            val accent = paletteAccentColor(SettingsStore.load(context).palette)
            views.setInt(R.id.countdown_edit, "setColorFilter", accent)
            views.removeAllViews(R.id.countdown_list)

            val options = mgr.getAppWidgetOptions(appWidgetId)
            val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
            val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
            val compact = (minHeight in 1..140) || (minWidth in 1..160)
            val maxRows = if (minHeight > 0) {
                ((minHeight - 36) / 24).coerceIn(2, 6)
            } else {
                4
            }

            if (events.isEmpty()) {
                views.addView(
                    R.id.countdown_list,
                    RemoteViews(context.packageName, R.layout.widget_countdown_empty),
                )
            } else {
                val now = System.currentTimeMillis()
                for (event in events.take(maxRows)) {
                    val row = RemoteViews(context.packageName, R.layout.widget_countdown_row)
                    row.setTextViewText(R.id.row_title, event.title)
                    row.setTextViewText(R.id.row_date, formatDate(event.targetDay))
                    val diff = dayDiff(now, event.targetDay)
                    if (diff >= 0) {
                        row.setTextViewText(R.id.row_days, "$diff 天")
                        row.setTextColor(R.id.row_days, accent)
                    } else {
                        row.setTextViewText(R.id.row_days, "过去 ${-diff} 天")
                        row.setTextColor(R.id.row_days, 0xFF8E8E93.toInt())
                    }
                    if (compact) {
                        row.setViewVisibility(R.id.row_date, View.GONE)
                        row.setTextViewTextSize(R.id.row_title, TypedValue.COMPLEX_UNIT_SP, 11f)
                        row.setTextViewTextSize(R.id.row_days, TypedValue.COMPLEX_UNIT_SP, 14f)
                    } else {
                        row.setViewVisibility(R.id.row_date, View.VISIBLE)
                        row.setTextViewTextSize(R.id.row_title, TypedValue.COMPLEX_UNIT_SP, 12f)
                        row.setTextViewTextSize(R.id.row_days, TypedValue.COMPLEX_UNIT_SP, 18f)
                    }
                    views.addView(R.id.countdown_list, row)
                }
            }

            val editIntent = Intent(context, CountdownConfigActivity::class.java)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            val editPending = PendingIntent.getActivity(
                context,
                9400 + appWidgetId,
                editIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.countdown_edit, editPending)
            views.setOnClickPendingIntent(R.id.countdown_root, editPending)

            mgr.updateAppWidget(appWidgetId, views)
        }

        private fun formatDate(day: Long): String =
            SimpleDateFormat("yyyy年M月d日 EEE", Locale.CHINA).format(Date(day))

        private fun tickPendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, CountdownWidgetProvider::class.java).setAction(ACTION_TICK)
            return PendingIntent.getBroadcast(
                context,
                REQUEST_TICK,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        fun scheduleNext(context: Context) {
            val appContext = context.applicationContext
            val am = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val nextMidnight = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 5)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val pi = tickPendingIntent(appContext)
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextMidnight, pi)
                } else {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextMidnight, pi)
                }
            } catch (e: SecurityException) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextMidnight, pi)
            }
        }

        private fun cancelTick(context: Context) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            am.cancel(tickPendingIntent(context.applicationContext))
        }
    }
}

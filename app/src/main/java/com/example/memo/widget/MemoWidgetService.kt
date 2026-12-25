package com.example.memo.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.example.memo.NotesStore
import com.example.memo.R
import com.example.memo.SettingsStore
import com.example.memo.sortedForDisplay
import com.example.memo.startOfDay
import com.example.memo.subtaskProgress
import com.example.memo.ui.paletteAccentColor

/**
 * 备忘录小组件的可滚动列表。
 *
 * 桌面小组件不能使用普通 ScrollView 滚动，只能通过集合（ListView + RemoteViewsService）实现。
 * 这里只把“今天”的未完成、未加锁备忘录提供给小组件，未来日期的备忘录不会提前出现。
 */
class MemoWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory =
        MemoWidgetFactory(applicationContext)
}

private class MemoWidgetFactory(private val context: Context) : RemoteViewsService.RemoteViewsFactory {

    private var items: List<com.example.memo.Note> = emptyList()
    private var accent: Int = 0xFF7C5CFF.toInt()

    override fun onCreate() = Unit

    override fun onDataSetChanged() {
        val today = startOfDay(System.currentTimeMillis())
        items = runCatching { NotesStore(context).loadNormalized() }
            .getOrDefault(emptyList())
            .filter { !it.completed && !it.locked && startOfDay(it.dueAt) == today }
            .sortedForDisplay()
        accent = paletteAccentColor(SettingsStore.load(context).palette)
    }

    override fun onDestroy() {
        items = emptyList()
    }

    override fun getCount(): Int = items.size

    override fun getViewAt(position: Int): RemoteViews? {
        val note = items.getOrNull(position) ?: return null
        val row = RemoteViews(context.packageName, R.layout.widget_row)
        row.setInt(R.id.row_complete, "setColorFilter", accent)
        row.setTextViewText(R.id.row_title, note.title.ifBlank { "无标题" })
        val progress = note.subtaskProgress()
        if (progress != null) {
            row.setTextViewText(R.id.row_progress, progress)
            row.setViewVisibility(R.id.row_progress, android.view.View.VISIBLE)
        } else {
            row.setViewVisibility(R.id.row_progress, android.view.View.GONE)
        }

        // 集合项不能直接 setOnClickPendingIntent，需要填写 fill-in Intent，
        // 再由 AppWidget 的 pendingIntentTemplate 统一分发（见 MemoWidgetProvider）。
        row.setOnClickFillInIntent(
            R.id.row_complete,
            Intent()
                .putExtra(NoteQuickViewActivity.EXTRA_NOTE_ID, note.id)
                .putExtra(MemoWidgetActionActivity.EXTRA_ACTION, MemoWidgetActionActivity.ACTION_COMPLETE),
        )
        val openIntent = Intent()
            .putExtra(NoteQuickViewActivity.EXTRA_NOTE_ID, note.id)
            .putExtra(MemoWidgetActionActivity.EXTRA_ACTION, MemoWidgetActionActivity.ACTION_OPEN)
        row.setOnClickFillInIntent(R.id.row_title, openIntent)
        row.setOnClickFillInIntent(R.id.row_root, openIntent)
        return row
    }

    override fun getLoadingView(): RemoteViews? = null

    override fun getViewTypeCount(): Int = 1

    override fun getItemId(position: Int): Long =
        items.getOrNull(position)?.id?.hashCode()?.toLong() ?: position.toLong()

    override fun hasStableIds(): Boolean = true
}

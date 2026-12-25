package com.example.memo.widget

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.example.memo.NotesStore
import com.example.memo.SettingsStore
import com.example.memo.completeNote
import com.example.memo.reminder.ReminderScheduler
import com.example.memo.reminder.TodayNotification

/**
 * 桌面小组件列表项的透明中转页。
 *
 * 集合小组件的点击只能通过 fill-in Intent + 一个统一的 PendingIntent 模板分发。为了既能
 * 标记完成（不离开桌面），又能打开内容详情（Activity），这里先接住点击，再按动作分发。
 * 界面完全透明，不显示任何内容。
 */
class MemoWidgetActionActivity : Activity() {
    companion object {
        const val EXTRA_ACTION = "memo_widget_action"
        const val ACTION_COMPLETE = "complete"
        const val ACTION_OPEN = "open"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val noteId = intent?.getStringExtra(NoteQuickViewActivity.EXTRA_NOTE_ID)
        val action = intent?.getStringExtra(EXTRA_ACTION)
        if (noteId.isNullOrBlank()) {
            finish()
            return
        }
        when (action) {
            ACTION_COMPLETE -> completeInBackground(noteId)
            ACTION_OPEN -> {
                startActivity(
                    Intent(this, NoteQuickViewActivity::class.java)
                        .putExtra(NoteQuickViewActivity.EXTRA_NOTE_ID, noteId)
                        .addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                        )
                )
                finish()
            }
            else -> finish()
        }
    }

    private fun completeInBackground(noteId: String) {
        val appContext = applicationContext
        Thread {
            try {
                val store = NotesStore(appContext)
                val before = store.loadNormalized()
                val target = before.firstOrNull { it.id == noteId }
                if (target != null && !target.locked) {
                    val after = before.completeNote(noteId, System.currentTimeMillis())
                    if (after !== before) {
                        store.save(after)
                        ReminderScheduler.sync(appContext, after)
                        MemoWidgetProvider.updateAll(appContext)
                        TodayNotification.update(
                            appContext,
                            after,
                            SettingsStore.load(appContext).todayNotification,
                        )
                    }
                } else if (target == null) {
                    Handler(Looper.getMainLooper()).post {
                        Toast.makeText(appContext, "备忘录不存在或已删除", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (_: Throwable) {
                // 小组件点击失败时保持桌面不变，不弹崩溃。
            } finally {
                Handler(Looper.getMainLooper()).post {
                    finish()
                    overridePendingTransition(0, 0)
                }
            }
        }.start()
    }
}

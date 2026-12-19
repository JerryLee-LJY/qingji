package com.example.memo.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.memo.MainActivity
import com.example.memo.Note
import com.example.memo.R
import com.example.memo.sortedForDisplay
import com.example.memo.startOfDay

/** 常驻通知展示今日待办（功能 10），在锁屏上也可显示。 */
object TodayNotification {
    private const val CHANNEL_ID = "memo_today"
    private const val NOTIFICATION_ID = 9200

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (mgr.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "今日待办",
                    NotificationManager.IMPORTANCE_LOW,
                ).apply {
                    description = "在通知栏和锁屏上显示今天的待办"
                    lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                    setShowBadge(false)
                }
                mgr.createNotificationChannel(channel)
            }
        }
    }

    @Suppress("MissingPermission")
    fun update(context: Context, notes: List<Note>, enabled: Boolean, now: Long = System.currentTimeMillis()) {
        val appContext = context.applicationContext
        if (!enabled) {
            NotificationManagerCompat.from(appContext).cancel(NOTIFICATION_ID)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(appContext, android.Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        ensureChannel(appContext)
        val today = startOfDay(now)
        val todos = notes.filter {
            !it.completed && !it.locked && startOfDay(it.dueAt) <= today
        }.sortedForDisplay()
        val title = if (todos.isEmpty()) "今日待办" else "今日待办 · ${todos.size} 项"
        val text = if (todos.isEmpty()) {
            "今天没有待办，点一下新建吧"
        } else {
            todos.take(5).joinToString("、") { it.title.ifBlank { "无标题" } }
        }
        val bigText = if (todos.isEmpty()) {
            text
        } else {
            todos.joinToString("\n") { "• " + it.title.ifBlank { "无标题" } }
        }
        val openIntent = Intent(appContext, MainActivity::class.java).addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        )
        val pi = PendingIntent.getActivity(
            appContext,
            9201,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setContentIntent(pi)
            .build()
        NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, notification)
    }
}

package com.example.memo

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun dayDiff(from: Long, to: Long): Int {
    val a = startOfDay(from)
    val b = startOfDay(to)
    return Math.round((b - a) / 86_400_000.0).toInt()
}

fun formatDueDateTime(millis: Long, now: Long = System.currentTimeMillis(), allDay: Boolean = false): String {
    val diff = dayDiff(now, millis)
    val hm = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(millis))
    if (allDay) {
        return when (diff) {
            0 -> "今天 全天"
            1 -> "明天 全天"
            -1 -> "昨天 全天"
            else -> {
                val cal = Calendar.getInstance().apply { timeInMillis = millis }
                val nowCal = Calendar.getInstance().apply { timeInMillis = now }
                if (cal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR)) {
                    "${cal.get(Calendar.MONTH) + 1}月${cal.get(Calendar.DAY_OF_MONTH)}日 全天"
                } else {
                    "${cal.get(Calendar.YEAR)}年${cal.get(Calendar.MONTH) + 1}月${cal.get(Calendar.DAY_OF_MONTH)}日 全天"
                }
            }
        }
    }
    return when (diff) {
        0 -> "今天 $hm"
        1 -> "明天 $hm"
        -1 -> "昨天 $hm"
        else -> {
            val cal = Calendar.getInstance().apply { timeInMillis = millis }
            val nowCal = Calendar.getInstance().apply { timeInMillis = now }
            if (cal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR)) {
                "${cal.get(Calendar.MONTH) + 1}月${cal.get(Calendar.DAY_OF_MONTH)}日 $hm"
            } else {
                "${cal.get(Calendar.YEAR)}年${cal.get(Calendar.MONTH) + 1}月${cal.get(Calendar.DAY_OF_MONTH)}日 $hm"
            }
        }
    }
}

fun formatFullDate(millis: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = millis }
    return "${cal.get(Calendar.YEAR)}年${cal.get(Calendar.MONTH) + 1}月${cal.get(Calendar.DAY_OF_MONTH)}日"
}

fun formatCalendarMonth(monthCal: Calendar): String =
    "${monthCal.get(Calendar.YEAR)}年${monthCal.get(Calendar.MONTH) + 1}月"

fun formatDayTitle(millis: Long): String =
    SimpleDateFormat("M月d日 EEE", Locale.CHINA).format(Date(millis))

package com.example.memo

import java.util.Calendar
import java.util.UUID

enum class Priority(val label: String) {
    URGENT_IMPORTANT("紧急且重要"),
    URGENT_NOT_IMPORTANT("紧急但不重要"),
    NOT_URGENT_IMPORTANT("不紧急但重要"),
    NOT_URGENT_NOT_IMPORTANT("不紧急且不重要"),
}

enum class RepeatType(val label: String) {
    NONE("不重复"),
    DAILY("每天"),
    WEEKLY("每周"),
    MONTHLY("每月"),
}

/** 备忘录内的子任务条目（功能 1：子任务清单）。 */
data class SubTask(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val done: Boolean = false,
)

/** 备忘录附件（功能 5：图片或语音）。fileName 是 filesDir/attachments 下的相对文件名。 */
data class Attachment(
    val id: String = UUID.randomUUID().toString(),
    val type: String, // "image" | "audio"
    val fileName: String,
    val name: String = "",
)

/** 分类预设（功能 2）。 */
val CATEGORY_OPTIONS = listOf(
    "WORK" to "工作",
    "STUDY" to "学习",
    "LIFE" to "生活",
    "OTHER" to "其他",
)

fun categoryLabel(key: String): String =
    CATEGORY_OPTIONS.firstOrNull { it.first == key }?.second ?: "其他"

data class Note(
    val id: String,
    val title: String,
    val content: String,
    val dueAt: Long,
    val allDay: Boolean = false,
    val priority: Priority = Priority.NOT_URGENT_IMPORTANT,
    val repeat: RepeatType = RepeatType.NONE,
    val repeatEndAt: Long? = null,
    val remind: Boolean = false,
    val rollover: Boolean = false,
    val completed: Boolean = false,
    val completedAt: Long? = null,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val subtasks: List<SubTask> = emptyList(),
    val category: String = "NONE",
    val tags: List<String> = emptyList(),
    val attachments: List<Attachment> = emptyList(),
    val locked: Boolean = false,
)

fun Note.subtaskProgress(): String? =
    if (subtasks.isEmpty()) null
    else "${subtasks.count { it.done }}/${subtasks.size}"

fun startOfDay(millis: Long): Long = Calendar.getInstance().apply {
    timeInMillis = millis
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

/**
 * 开启「未完成自动顺延」的备忘录过了计划日期还没完成时，
 * 把计划日期顺延到今天（保留原来的时分），这样它会继续出现在今天的待办里。
 */
fun List<Note>.normalizeRollover(now: Long = System.currentTimeMillis()): List<Note> {
    val todayStart = startOfDay(now)
    var changed = false
    val result = map { note ->
        if (!note.completed && note.rollover && startOfDay(note.dueAt) < todayStart) {
            val due = Calendar.getInstance().apply { timeInMillis = note.dueAt }
            val target = Calendar.getInstance().apply {
                timeInMillis = now
                set(Calendar.HOUR_OF_DAY, due.get(Calendar.HOUR_OF_DAY))
                set(Calendar.MINUTE, due.get(Calendar.MINUTE))
                set(Calendar.SECOND, due.get(Calendar.SECOND))
                set(Calendar.MILLISECOND, due.get(Calendar.MILLISECOND))
            }
            changed = true
            note.copy(dueAt = target.timeInMillis)
        } else {
            note
        }
    }
    return if (changed) result else this
}

/**
 * 重复任务的下一期：从当前计划时间按频率往后推，直到晚于 now。
 * 超过重复截止日期时不再生成下一期。
 */
fun Note.nextOccurrence(now: Long = System.currentTimeMillis()): Note? {
    if (repeat == RepeatType.NONE) return null
    val cal = Calendar.getInstance().apply { timeInMillis = dueAt }
    var guard = 0
    do {
        when (repeat) {
            RepeatType.DAILY -> cal.add(Calendar.DAY_OF_MONTH, 1)
            RepeatType.WEEKLY -> cal.add(Calendar.DAY_OF_MONTH, 7)
            RepeatType.MONTHLY -> cal.add(Calendar.MONTH, 1)
            RepeatType.NONE -> return null
        }
        guard++
    } while (cal.timeInMillis <= now && guard < 500)
    val nextDue = cal.timeInMillis
    val end = repeatEndAt
    if (end != null && nextDue > end) return null
    return copy(
        id = UUID.randomUUID().toString(),
        dueAt = nextDue,
        completed = false,
        completedAt = null,
        createdAt = now,
        updatedAt = now,
    )
}

/** 标记完成：本身保留在「已完成」里；如果是重复任务，再生成下一期。 */
fun List<Note>.completeNote(noteId: String, now: Long = System.currentTimeMillis()): List<Note> {
    val index = indexOfFirst { it.id == noteId }
    if (index < 0) return this
    val note = this[index]
    if (note.completed) return this
    val out = toMutableList()
    out[index] = note.copy(completed = true, completedAt = now, updatedAt = now)
    note.nextOccurrence(now)?.let { out.add(it) }
    return out
}

fun List<Note>.uncompleteNote(noteId: String, now: Long = System.currentTimeMillis()): List<Note> =
    map {
        if (it.id == noteId) it.copy(completed = false, completedAt = null, updatedAt = now) else it
    }

/** 按优先级（紧急且重要 → 不紧急且不重要）排序，同级按计划时间。 */
fun List<Note>.sortedForDisplay(): List<Note> =
    sortedWith(compareBy({ it.priority.ordinal }, { it.dueAt }, { it.createdAt }))

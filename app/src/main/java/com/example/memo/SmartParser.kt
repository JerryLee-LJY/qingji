package com.example.memo

import java.util.Calendar

data class SmartParseResult(
    val title: String,
    val dueAt: Long,
    val priority: Priority,
    val matched: Boolean,
)

/**
 * 自然语言快速新建（功能 3）：
 * 例：“明天下午3点交作业 紧急” -> 标题“交作业”，明天 15:00，紧急且重要。
 * 支持：今天/明天/后天/大后天、周X/下周X、上午/下午/晚上/中午/早上 + N点(半/分)、
 * 以及优先级关键词（紧急且重要 / 紧急 / 重要 等）。
 */
object SmartParser {
    private val weekdayMap = mapOf(
        "一" to Calendar.MONDAY, "二" to Calendar.TUESDAY, "三" to Calendar.WEDNESDAY,
        "四" to Calendar.THURSDAY, "五" to Calendar.FRIDAY, "六" to Calendar.SATURDAY,
        "日" to Calendar.SUNDAY, "天" to Calendar.SUNDAY,
    )

    fun parse(input: String, now: Long = System.currentTimeMillis()): SmartParseResult {
        var text = input.trim()
        val cal = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        var dateSet = false
        var timeSet = false
        var priority = Priority.NOT_URGENT_IMPORTANT
        var prioritySet = false

        // 优先级
        val priorityTokens = listOf(
            "不紧急且不重要" to Priority.NOT_URGENT_NOT_IMPORTANT,
            "紧急但不重要" to Priority.URGENT_NOT_IMPORTANT,
            "不紧急但重要" to Priority.NOT_URGENT_IMPORTANT,
            "紧急且重要" to Priority.URGENT_IMPORTANT,
        )
        for ((token, p) in priorityTokens) {
            if (text.contains(token)) {
                priority = p
                prioritySet = true
                text = text.replace(token, " ")
            }
        }
        if (!prioritySet && text.contains("紧急")) {
            priority = if (text.contains("不重要")) Priority.URGENT_NOT_IMPORTANT else Priority.URGENT_IMPORTANT
            prioritySet = true
            text = text.replace("紧急", " ")
        }
        if (!prioritySet && text.contains("重要") && !text.contains("不重要")) {
            priority = Priority.NOT_URGENT_IMPORTANT
            prioritySet = true
            text = text.replace("重要", " ")
        }
        text = text.replace("很急", " ").replace("不急", " ")

        // 相对日期
        val dayWords = listOf("大后天" to 3, "后天" to 2, "明天" to 1, "今天" to 0)
        for ((word, offset) in dayWords) {
            if (text.contains(word)) {
                cal.add(Calendar.DAY_OF_MONTH, offset)
                dateSet = true
                text = text.replace(word, " ")
                break
            }
        }

        // 周几
        val weekRegex = Regex("(下)?(?:周|星期)([一二三四五六日天])")
        if (!dateSet) {
            weekRegex.find(text)?.let { m ->
                val nextWeek = m.groupValues[1].isNotEmpty()
                val target = weekdayMap[m.groupValues[2]] ?: Calendar.MONDAY
                var ahead = (target - cal.get(Calendar.DAY_OF_WEEK) + 7) % 7
                if (ahead == 0) ahead = 7
                if (nextWeek) ahead += 7
                cal.add(Calendar.DAY_OF_MONTH, ahead)
                dateSet = true
                text = text.replace(m.value, " ")
            }
        }

        // 时间
        val timeRegex = Regex("""(上午|下午|晚上|中午|早上|凌晨)?\s*(\d{1,2})\s*(?:点|:|：|时)\s*(半|\d{1,2})?\s*分?""")
        timeRegex.find(text)?.let { m ->
            val noon = m.groupValues[1]
            var hour = m.groupValues[2].toIntOrNull() ?: -1
            val minutePart = m.groupValues[3]
            var minute = when {
                minutePart == "半" -> 30
                minutePart.isNotBlank() -> minutePart.toIntOrNull() ?: 0
                else -> 0
            }
            if (minute !in 0..59) minute = 0
            if (hour in 0..24) {
                if (hour == 24) hour = 0
                if ((noon == "下午" || noon == "晚上") && hour < 12) hour += 12
                if (noon == "中午" && hour in 1..5) hour += 12
                if (hour !in 0..23) hour = 9
                cal.set(Calendar.HOUR_OF_DAY, hour)
                cal.set(Calendar.MINUTE, minute)
                timeSet = true
                text = text.replace(m.value, " ")
            }
        }

        if (dateSet && !timeSet) {
            cal.set(Calendar.HOUR_OF_DAY, 9)
            cal.set(Calendar.MINUTE, 0)
        }
        if (timeSet && !dateSet && cal.timeInMillis < now) {
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }

        val title = text
            .replace(Regex("""\s+"""), " ")
            .trim()
            .trim('，', ',', '。', '.', '：', ':', '、', ' ', '\n', '\t')
        return SmartParseResult(
            title = title.ifBlank { input.trim() },
            dueAt = cal.timeInMillis,
            priority = priority,
            matched = dateSet || timeSet || prioritySet,
        )
    }
}

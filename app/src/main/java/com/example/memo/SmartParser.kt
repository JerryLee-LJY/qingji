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
 * 例1：“明天下午3点交作业 紧急” -> 标题“交作业”，明天 15:00，紧急且重要。
 * 例2：“这周五晚上考试” -> 标题“考试”，本周五 20:00。
 * 支持：
 *  - 日期：今天/明天/后天/大后天；这（本）周X、下周X、下下周X、周X/星期X/礼拜X；周末；
 *  - 时间：今天下午、上午、晚上、今晚、明晚、今早、明早等时间段；
 *          下午3点、15:30、晚上8点半、三点半、下午两点一刻等带数字或不带数字的说法；
 *  - 优先级：紧急且重要 / 紧急但不重要 / 重要但不紧急 / 不紧急也不重要，以及紧急、重要等简写。
 * 识别到的关键词会从标题中移除并压缩多余空格。
 */
object SmartParser {
    private val weekdayMap = mapOf(
        "一" to Calendar.MONDAY, "二" to Calendar.TUESDAY, "三" to Calendar.WEDNESDAY,
        "四" to Calendar.THURSDAY, "五" to Calendar.FRIDAY, "六" to Calendar.SATURDAY,
        "日" to Calendar.SUNDAY, "天" to Calendar.SUNDAY,
    )

    private val periodAlternatives = listOf(
        "上午", "下午", "晚上", "晚间", "中午", "早上", "早晨", "傍晚", "凌晨", "夜里",
        "今晚", "明晚", "今早", "明早",
    )
    private val periodPattern = periodAlternatives.joinToString("|")

    // 带数字的时间：3点、3点半、15:30、下午3点20分、24点
    private val numericTimeRegex = Regex(
        """($periodPattern)?\s*(\d{1,2})\s*(?:点|时|:|：)\s*(半|一刻|三刻|\d{1,2})?\s*分?"""
    )

    // 中文数字的时间：三点半、下午两点、十点一刻；“快/早/晚一点”之类不算时间
    private val chineseTimeRegex = Regex(
        """($periodPattern)?\s*(?<![快早晚多少好差有这那慢大小高低轻迟])""" +
            """([零〇一二两三四五六七八九十]{1,3})\s*点(?![点儿的])\s*""" +
            """(半|一刻|三刻|[零〇一二两三四五六七八九十]{1,3})?\s*分?"""
    )

    private val periodRegex = Regex("($periodPattern)")
    private val weekRegex = Regex("""(下下|下|这|本)?\s*个?\s*(?:周|星期|礼拜)([一二三四五六日天])""")
    private val weekendRegex = Regex("""(下下|下|这|本)?\s*个?\s*周末""")

    private val periodDefaults = mapOf(
        "早上" to 8, "早晨" to 8, "上午" to 9, "中午" to 12, "下午" to 14,
        "傍晚" to 18, "晚上" to 20, "晚间" to 20, "夜里" to 20,
        "今晚" to 20, "明晚" to 20, "今早" to 8, "明早" to 8,
    )

    private val priorityPhrases = listOf(
        "不紧急且不重要" to Priority.NOT_URGENT_NOT_IMPORTANT,
        "不紧急也不重要" to Priority.NOT_URGENT_NOT_IMPORTANT,
        "不重要不紧急" to Priority.NOT_URGENT_NOT_IMPORTANT,
        "不紧急不重要" to Priority.NOT_URGENT_NOT_IMPORTANT,
        "紧急但不重要" to Priority.URGENT_NOT_IMPORTANT,
        "紧急不重要" to Priority.URGENT_NOT_IMPORTANT,
        "不紧急但重要" to Priority.NOT_URGENT_IMPORTANT,
        "重要但不紧急" to Priority.NOT_URGENT_IMPORTANT,
        "重要不紧急" to Priority.NOT_URGENT_IMPORTANT,
        "紧急且重要" to Priority.URGENT_IMPORTANT,
        "重要且紧急" to Priority.URGENT_IMPORTANT,
        "又急又重要" to Priority.URGENT_IMPORTANT,
        "紧急重要" to Priority.URGENT_IMPORTANT,
        "重要紧急" to Priority.URGENT_IMPORTANT,
    ).sortedByDescending { it.first.length }

    private val chineseDigits = mapOf(
        '零' to 0, '〇' to 0, '一' to 1, '二' to 2, '两' to 2, '三' to 3, '四' to 4,
        '五' to 5, '六' to 6, '七' to 7, '八' to 8, '九' to 9,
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

        // 优先级：先匹配完整的组合说法（长的优先），避免“紧急但不重要”被拆成“紧急”。
        for ((token, p) in priorityPhrases) {
            if (text.contains(token)) {
                priority = p
                prioritySet = true
                text = text.replaceFirst(token, " ")
                break
            }
        }
        if (!prioritySet) {
            val urgent = text.contains("紧急") || text.contains("很急")
            val important = text.contains("重要")
            val notImportant = text.contains("不重要")
            if (urgent) {
                priority = if (notImportant) Priority.URGENT_NOT_IMPORTANT else Priority.URGENT_IMPORTANT
                prioritySet = true
                text = text.replace("紧急", " ").replace("很急", " ")
                if (notImportant) text = text.replace("不重要", " ")
            } else if (important && !notImportant) {
                priority = Priority.NOT_URGENT_IMPORTANT
                prioritySet = true
                text = text.replace("重要", " ")
            } else if (notImportant) {
                priority = Priority.NOT_URGENT_NOT_IMPORTANT
                prioritySet = true
                text = text.replace("不重要", " ")
            }
            text = text.replace("不急", " ")
        }

        // 时间：先解析带数字的明确时间（上午/下午/晚上等前缀会被一起吃掉）。
        val numericTime = numericTimeRegex.find(text)
        if (numericTime != null) {
            val period = numericTime.groupValues[1].ifEmpty { null }
            val hour = numericTime.groupValues[2].toIntOrNull()
            val minute = parseMinute(numericTime.groupValues[3])
            if (hour != null && minute != null && hour in 0..24 && minute in 0..59) {
                setTime(cal, applyPeriod(hour, period), minute)
                timeSet = true
                applyPeriodDayOffset(cal, period)?.let { dateSet = true }
                text = text.replaceFirst(numericTime.value, " ")
            }
        }
        if (!timeSet) {
            val chineseTime = chineseTimeRegex.find(text)
            if (chineseTime != null) {
                val period = chineseTime.groupValues[1].ifEmpty { null }
                val hour = parseChineseNumber(chineseTime.groupValues[2])
                val minute = parseMinute(chineseTime.groupValues[3])
                if (hour != null && minute != null && hour in 0..24 && minute in 0..59) {
                    setTime(cal, applyPeriod(hour, period), minute)
                    timeSet = true
                    applyPeriodDayOffset(cal, period)?.let { dateSet = true }
                    text = text.replaceFirst(chineseTime.value, " ")
                }
            }
        }
        // 没有数字的时间段：晚上 -> 20:00，下午 -> 14:00，今晚 -> 今天20:00 等。
        if (!timeSet) {
            val periodMatch = periodRegex.find(text)
            if (periodMatch != null) {
                val period = periodMatch.groupValues[1]
                val defaultHour = periodDefaults[period]
                if (defaultHour != null) {
                    setTime(cal, defaultHour, 0)
                    timeSet = true
                    if (period == "今晚" || period == "明晚" || period == "今早" || period == "明早") {
                        cal.add(
                            Calendar.DAY_OF_MONTH,
                            if (period.startsWith("明")) 1 else 0,
                        )
                        dateSet = true
                    }
                    text = text.replaceFirst(periodMatch.value, " ")
                }
            }
        }

        // 相对日期（“大后天”必须排在“后天”之前）。
        if (!dateSet) {
            val dayWords = listOf("大后天" to 3, "后天" to 2, "明天" to 1, "今天" to 0)
            for ((word, offset) in dayWords) {
                if (text.contains(word)) {
                    cal.add(Calendar.DAY_OF_MONTH, offset)
                    dateSet = true
                    text = text.replaceFirst(word, " ")
                    break
                }
            }
        }

        // 周几：这/本/下/下下/星期/礼拜/周，均以周一为一周的开始计算。
        if (!dateSet) {
            val weekMatch = weekRegex.find(text)
            if (weekMatch != null) {
                val prefix = weekMatch.groupValues[1]
                val target = weekdayMap[weekMatch.groupValues[2]] ?: Calendar.MONDAY
                val ahead = aheadDays(prefix, target, cal.get(Calendar.DAY_OF_WEEK))
                cal.add(Calendar.DAY_OF_MONTH, ahead)
                dateSet = true
                text = text.replaceFirst(weekMatch.value, " ")
            } else {
                val weekendMatch = weekendRegex.find(text)
                if (weekendMatch != null) {
                    val prefix = weekendMatch.groupValues[1]
                    val ahead = aheadDays(prefix, Calendar.SATURDAY, cal.get(Calendar.DAY_OF_WEEK))
                    cal.add(Calendar.DAY_OF_MONTH, ahead)
                    dateSet = true
                    text = text.replaceFirst(weekendMatch.value, " ")
                }
            }
        }

        if (dateSet && !timeSet) {
            setTime(cal, 9, 0)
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

    private fun setTime(cal: Calendar, hour: Int, minute: Int) {
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
    }

    /** 给时间段搭配的小时数：晚上8点 -> 20点，下午3点 -> 15点；12小时制以外的小时原样保留。 */
    private fun applyPeriod(hour: Int, period: String?): Int {
        var h = if (hour == 24) 0 else hour
        when (period) {
            "下午", "晚上", "晚间", "傍晚", "夜里", "今晚", "明晚" -> if (h in 1..11) h += 12
            "中午" -> if (h in 1..5) h += 12
            "凌晨" -> if (h == 12) h = 0
        }
        return h.coerceIn(0, 23)
    }

    /** “今晚8点”这类词既有时间含义也会确定日期（今天/明天）。 */
    private fun applyPeriodDayOffset(cal: Calendar, period: String?): Unit? {
        val offset = when (period) {
            "今晚", "今早" -> 0
            "明晚", "明早" -> 1
            else -> return null
        }
        cal.add(Calendar.DAY_OF_MONTH, offset)
        return Unit
    }

    private fun parseMinute(raw: String): Int? = when {
        raw.isBlank() -> 0
        raw == "半" -> 30
        raw == "一刻" -> 15
        raw == "三刻" -> 45
        else -> raw.toIntOrNull() ?: parseChineseNumber(raw)
    }

    /** 解析 零~九十九 的中文数字，例如 三、十、十二、二十三。 */
    private fun parseChineseNumber(raw: String): Int? {
        if (raw.isEmpty()) return null
        if (raw == "零" || raw == "〇") return 0
        var total = 0
        var current = 0
        var seen = false
        for (ch in raw) {
            if (ch == '十') {
                if (current == 0) current = 1
                total += current * 10
                current = 0
                seen = true
            } else {
                val digit = chineseDigits[ch] ?: return null
                current = digit
                seen = true
            }
        }
        return if (seen) total + current else null
    }

    /** 以周一为一周开始，计算“prefix + 周X”距离今天还有几天。 */
    private fun aheadDays(prefix: String, target: Int, todayDow: Int): Int {
        val todayIndex = (todayDow + 5) % 7 // 周一=0 ... 周日=6
        val targetIndex = (target + 5) % 7
        val thisWeek = targetIndex - todayIndex
        return when (prefix) {
            "下" -> thisWeek + 7
            "下下" -> thisWeek + 14
            "这", "本" -> if (thisWeek < 0) thisWeek + 7 else thisWeek
            else -> if (thisWeek > 0) thisWeek else thisWeek + 7
        }
    }
}

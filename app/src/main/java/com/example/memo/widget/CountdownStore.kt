package com.example.memo.widget

import android.content.Context
import com.example.memo.startOfDay
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID

data class CountdownEvent(
    val id: String,
    val title: String,
    val targetDay: Long,
)

/** 倒计时小组件的配置：每个小组件可以保存多条事件，每条事件有名称和目标日期。 */
object CountdownStore {
    private const val PREFS = "countdown_widgets"
    const val DEFAULT_TITLE = "春节"
    private const val KEY_EVENTS = "events_"
    private const val KEY_TITLE = "title_"
    private const val KEY_DAY = "day_"

    private val springFestivals = listOf(
        intArrayOf(2025, 1, 29),
        intArrayOf(2026, 2, 17),
        intArrayOf(2027, 2, 6),
        intArrayOf(2028, 1, 26),
        intArrayOf(2029, 2, 13),
        intArrayOf(2030, 2, 3),
        intArrayOf(2031, 1, 23),
        intArrayOf(2032, 2, 11),
        intArrayOf(2033, 1, 31),
        intArrayOf(2034, 2, 19),
        intArrayOf(2035, 2, 8),
        intArrayOf(2036, 1, 28),
        intArrayOf(2037, 2, 15),
        intArrayOf(2038, 2, 4),
        intArrayOf(2039, 1, 24),
        intArrayOf(2040, 2, 12),
        intArrayOf(2041, 2, 1),
        intArrayOf(2042, 1, 22),
        intArrayOf(2043, 2, 10),
        intArrayOf(2044, 1, 30),
        intArrayOf(2045, 2, 17),
        intArrayOf(2046, 2, 6),
        intArrayOf(2047, 1, 26),
        intArrayOf(2048, 2, 14),
        intArrayOf(2049, 2, 2),
        intArrayOf(2050, 1, 23),
    )

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun defaultEvents(now: Long): List<CountdownEvent> = listOf(
        CountdownEvent("spring", "春节", nextSpringFestival(now)),
        CountdownEvent("newyear", "元旦", nextNewYear(now)),
    )

    fun getEvents(context: Context, widgetId: Int): List<CountdownEvent> {
        val p = prefs(context)
        val raw = p.getString(KEY_EVENTS + widgetId, null)
        if (raw != null) {
            val parsed = parse(raw)
            if (parsed.isNotEmpty()) return parsed.sortedBy { it.targetDay }
        }
        val legacyTitle = p.getString(KEY_TITLE + widgetId, null)
        val legacyDay = p.getLong(KEY_DAY + widgetId, 0L)
        if (legacyTitle != null && legacyDay > 0) {
            return listOf(
                CountdownEvent(
                    id = "legacy",
                    title = legacyTitle.ifBlank { "目标" },
                    targetDay = startOfDay(legacyDay),
                )
            )
        }
        return defaultEvents(System.currentTimeMillis()).sortedBy { it.targetDay }
    }

    fun saveEvents(context: Context, widgetId: Int, events: List<CountdownEvent>) {
        val sorted = events.sortedBy { it.targetDay }
        val array = JSONArray()
        sorted.forEach { event ->
            array.put(
                JSONObject()
                    .put("id", event.id)
                    .put("title", event.title.ifBlank { "目标" })
                    .put("target", startOfDay(event.targetDay))
            )
        }
        prefs(context).edit()
            .putString(KEY_EVENTS + widgetId, array.toString())
            .remove(KEY_TITLE + widgetId)
            .remove(KEY_DAY + widgetId)
            .apply()
    }

    fun remove(context: Context, widgetId: Int) {
        prefs(context).edit()
            .remove(KEY_EVENTS + widgetId)
            .remove(KEY_TITLE + widgetId)
            .remove(KEY_DAY + widgetId)
            .apply()
    }

    /** 春节/元旦这类节日倒计时过了之后，自动滚到下一年；其他事件保持“已过去”。 */
    fun rolloverIfNeeded(context: Context, widgetId: Int): List<CountdownEvent> {
        val p = prefs(context)
        val stored = getEvents(context, widgetId)
        val now = System.currentTimeMillis()
        val today = startOfDay(now)
        var changed = p.contains(KEY_TITLE + widgetId) || p.contains(KEY_DAY + widgetId)
        val updated = stored.map { event ->
            if (startOfDay(event.targetDay) < today) {
                val next = when (event.title) {
                    "春节" -> nextSpringFestival(now)
                    "元旦" -> nextNewYear(now)
                    else -> null
                }
                if (next != null && next > event.targetDay) {
                    changed = true
                    event.copy(targetDay = startOfDay(next))
                } else event
            } else event
        }.sortedBy { it.targetDay }
        if (changed) saveEvents(context, widgetId, updated)
        return updated
    }

    private fun parse(raw: String): List<CountdownEvent> = runCatching {
        val array = JSONArray(raw)
        val result = ArrayList<CountdownEvent>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val title = obj.optString("title")
            if (title.isBlank()) continue
            val target = obj.optLong("target", 0L)
            if (target <= 0L) continue
            val id = obj.optString("id").ifBlank { UUID.randomUUID().toString() }
            result.add(CountdownEvent(id, title, startOfDay(target)))
        }
        result
    }.getOrDefault(emptyList())

    // 兼容旧调用
    fun getTitle(context: Context, widgetId: Int): String =
        getEvents(context, widgetId).firstOrNull()?.title ?: DEFAULT_TITLE

    fun getDay(context: Context, widgetId: Int): Long =
        getEvents(context, widgetId).firstOrNull()?.targetDay ?: nextSpringFestival(System.currentTimeMillis())

    fun save(context: Context, widgetId: Int, title: String, day: Long) {
        saveEvents(
            context,
            widgetId,
            listOf(CountdownEvent(UUID.randomUUID().toString(), title.ifBlank { "目标" }, day)),
        )
    }

    fun nextSpringFestival(now: Long): Long {
        val today = startOfDay(now)
        for (item in springFestivals) {
            val millis = dateMillis(item[0], item[1], item[2])
            if (millis >= today) return millis
        }
        return dateMillis(springFestivals.last()[0] + 1, 2, 6)
    }

    fun nextNewYear(now: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val year = cal.get(Calendar.YEAR)
        val thisYear = dateMillis(year, 1, 1)
        return if (thisYear >= cal.timeInMillis) thisYear else dateMillis(year + 1, 1, 1)
    }

    private fun dateMillis(year: Int, month: Int, day: Int): Long =
        Calendar.getInstance().apply {
            set(year, month - 1, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
}

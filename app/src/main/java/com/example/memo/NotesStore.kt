package com.example.memo

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * 把备忘录保存在应用私有目录的 notes.json 里，离线可用，不需要存储权限。
 * 同时提供文本序列化/解析，供「备份导出 / 导入」使用。
 */
class NotesStore(context: Context) {
    private val appContext = context.applicationContext
    private val file = File(appContext.filesDir, "notes.json")

    fun load(): List<Note> {
        if (!file.exists()) return emptyList()
        return parseJson(runCatching { file.readText(Charsets.UTF_8) }.getOrDefault("[]"))
    }

    /** 读取并执行「未完成自动顺延」，有变化时写回文件。 */
    fun loadNormalized(now: Long = System.currentTimeMillis()): List<Note> {
        val loaded = load()
        val normalized = loaded.normalizeRollover(now)
        if (normalized !== loaded) save(normalized)
        return normalized
    }

    fun save(notes: List<Note>) {
        val text = toJson(notes)
        val tmp = File(file.parentFile, "notes.json.tmp")
        tmp.writeText(text, Charsets.UTF_8)
        if (!tmp.renameTo(file)) {
            file.writeText(text, Charsets.UTF_8)
            tmp.delete()
        }
    }

    companion object {
        /** 把备忘录列表编码为备份 JSON（带版本号，方便以后扩展）。 */
        fun toJson(notes: List<Note>): String = encode(notes)

        /** 解析文件或备份文本；无法解析时返回空列表。 */
        fun parseJson(text: String): List<Note> = parse(text)

        private fun encode(notes: List<Note>): String {
            val arr = JSONArray()
            notes.forEach { n ->
                val subtasks = JSONArray()
                n.subtasks.forEach { s ->
                    subtasks.put(JSONObject().put("id", s.id).put("text", s.text).put("done", s.done))
                }
                val tags = JSONArray()
                n.tags.forEach { tags.put(it) }
                val attachments = JSONArray()
                n.attachments.forEach { a ->
                    attachments.put(
                        JSONObject()
                            .put("id", a.id)
                            .put("type", a.type)
                            .put("fileName", a.fileName)
                            .put("name", a.name)
                    )
                }
                arr.put(
                    JSONObject()
                        .put("id", n.id)
                        .put("title", n.title)
                    .put("content", n.content)
                    .put("dueAt", n.dueAt)
                    .put("allDay", n.allDay)
                    .put("priority", n.priority.name)
                        .put("repeat", n.repeat.name)
                        .put("repeatEndAt", n.repeatEndAt ?: JSONObject.NULL)
                        .put("remind", n.remind)
                        .put("rollover", n.rollover)
                        .put("completed", n.completed)
                        .put("completedAt", n.completedAt ?: JSONObject.NULL)
                        .put("createdAt", n.createdAt)
                        .put("updatedAt", n.updatedAt)
                        .put("subtasks", subtasks)
                        .put("category", n.category)
                        .put("tags", tags)
                        .put("attachments", attachments)
                        .put("locked", n.locked)
                )
            }
            return arr.toString()
        }

        private fun parse(text: String): List<Note> = runCatching {
            val arr = JSONArray(text)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val updatedAt = o.optLong("updatedAt", 0L)
                    val dueAt = o.optLong("dueAt", updatedAt)
                    val subtasks = buildList {
                        val a = o.optJSONArray("subtasks") ?: JSONArray()
                        for (j in 0 until a.length()) {
                            val s = a.optJSONObject(j) ?: continue
                            val st = s.optString("text")
                            if (st.isNotBlank()) {
                                add(
                                    SubTask(
                                        id = s.optString("id").ifBlank { UUID.randomUUID().toString() },
                                        text = st,
                                        done = s.optBoolean("done", false),
                                    )
                                )
                            }
                        }
                    }
                    val tags = buildList {
                        val a = o.optJSONArray("tags") ?: JSONArray()
                        for (j in 0 until a.length()) {
                            val t = a.optString(j).trim()
                            if (t.isNotBlank()) add(t)
                        }
                    }
                    val attachments = buildList {
                        val a = o.optJSONArray("attachments") ?: JSONArray()
                        for (j in 0 until a.length()) {
                            val s = a.optJSONObject(j) ?: continue
                            val fn = s.optString("fileName")
                            if (fn.isNotBlank()) {
                                add(
                                    Attachment(
                                        id = s.optString("id").ifBlank { UUID.randomUUID().toString() },
                                        type = s.optString("type", "image"),
                                        fileName = fn,
                                        name = s.optString("name"),
                                    )
                                )
                            }
                        }
                    }
                    add(
                        Note(
                            id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                            title = o.optString("title"),
                            content = o.optString("content"),
                            dueAt = dueAt,
                            allDay = o.optBoolean("allDay", false),
                            priority = runCatching {
                                Priority.valueOf(o.optString("priority", Priority.NOT_URGENT_IMPORTANT.name))
                            }.getOrDefault(Priority.NOT_URGENT_IMPORTANT),
                            repeat = runCatching {
                                RepeatType.valueOf(o.optString("repeat", RepeatType.NONE.name))
                            }.getOrDefault(RepeatType.NONE),
                            repeatEndAt = if (o.isNull("repeatEndAt")) null else o.optLong("repeatEndAt").takeIf { it > 0 },
                            remind = o.optBoolean("remind", false),
                            rollover = o.optBoolean("rollover", false),
                            completed = o.optBoolean("completed", false),
                            completedAt = if (o.isNull("completedAt")) null else o.optLong("completedAt").takeIf { it > 0 },
                            createdAt = o.optLong("createdAt", updatedAt),
                            updatedAt = updatedAt,
                            subtasks = subtasks,
                            category = o.optString("category", "NONE"),
                            tags = tags,
                            attachments = attachments,
                            locked = o.optBoolean("locked", false),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}

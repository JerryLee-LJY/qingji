package com.example.memo

import android.content.Context

/** 外观与通知偏好（功能 7 主题与字体、功能 10 今日待办通知）。 */
data class AppSettings(
    val darkMode: String = "system", // system | light | dark
    val palette: String = "purple",  // blue | green | purple | orange | pink
    val fontScale: Float = 1.0f,     // 0.9 | 1.0 | 1.15 | 1.3
    val todayNotification: Boolean = false,
)

object SettingsStore {
    private const val PREFS = "memo_settings"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(context: Context): AppSettings {
        val p = prefs(context)
        return AppSettings(
            darkMode = p.getString("dark_mode", "system") ?: "system",
            palette = p.getString("palette", "purple") ?: "purple",
            fontScale = p.getFloat("font_scale", 1.0f),
            todayNotification = p.getBoolean("today_notification", false),
        )
    }

    fun save(context: Context, settings: AppSettings) {
        prefs(context).edit()
            .putString("dark_mode", settings.darkMode)
            .putString("palette", settings.palette)
            .putFloat("font_scale", settings.fontScale)
            .putBoolean("today_notification", settings.todayNotification)
            .apply()
    }
}

package com.example.memo

import android.content.Context

/** 记录用户是否已经看过首次启动的简明使用说明。 */
object GuideStore {
    private const val PREFS = "memo_guide"
    private const val KEY_SEEN = "quick_guide_seen_v1"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun hasSeen(context: Context): Boolean = prefs(context).getBoolean(KEY_SEEN, false)

    fun markSeen(context: Context) {
        prefs(context).edit().putBoolean(KEY_SEEN, true).apply()
    }
}

package com.example.memo

import android.content.Context
import java.security.MessageDigest
import java.security.SecureRandom

/** 私密分组的密码管理（功能 6）；用加盐 SHA-256 保存，不保存明文。 */
object SecurityStore {
    private const val PREFS = "memo_security"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun hasPin(context: Context): Boolean =
        !prefs(context).getString("pin_hash", null).isNullOrBlank()

    fun setPin(context: Context, pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }.toHex()
        val hash = hash(salt, pin)
        prefs(context).edit().putString("salt", salt).putString("pin_hash", hash).apply()
    }

    fun verify(context: Context, pin: String): Boolean {
        val p = prefs(context)
        val salt = p.getString("salt", null) ?: return false
        val stored = p.getString("pin_hash", null) ?: return false
        return hash(salt, pin) == stored
    }

    fun clear(context: Context) {
        prefs(context).edit().clear().apply()
    }

    private fun hash(salt: String, pin: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest((salt + ":" + pin).toByteArray(Charsets.UTF_8))
            .toHex()

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}

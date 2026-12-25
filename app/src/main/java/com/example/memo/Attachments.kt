package com.example.memo

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import java.io.File
import java.util.UUID

/** 附件文件管理（功能 5）：把图片/音频复制到应用私有目录。 */
object Attachments {
    fun dir(context: Context): File =
        File(context.applicationContext.filesDir, "attachments").apply { mkdirs() }

    fun file(context: Context, fileName: String): File = File(dir(context), fileName)

    fun copyFromUri(context: Context, uri: Uri, type: String): Attachment? {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri)
        val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)
            ?: if (type == "image") "jpg" else "m4a"
        val fileName = "${UUID.randomUUID()}.$ext"
        val dest = file(context, fileName)
        return runCatching {
            resolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            val displayName = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { c ->
                    if (c.moveToFirst()) c.getString(0) else null
                } ?: fileName
            Attachment(type = type, fileName = fileName, name = displayName)
        }.getOrNull()
    }

    fun newAudioFileName(): String = "${UUID.randomUUID()}.m4a"

    fun delete(context: Context, attachments: List<Attachment>) {
        attachments.forEach { a -> runCatching { file(context, a.fileName).delete() } }
    }
}

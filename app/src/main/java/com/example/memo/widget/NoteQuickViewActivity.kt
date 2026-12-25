package com.example.memo.widget

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memo.Attachments
import com.example.memo.MainActivity
import com.example.memo.Note
import com.example.memo.NotesStore
import com.example.memo.RepeatType
import com.example.memo.SettingsStore
import com.example.memo.formatDueDateTime
import com.example.memo.subtaskProgress
import com.example.memo.ui.LocalAppleColors
import com.example.memo.ui.MemoTheme
import com.example.memo.ui.priorityColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** 点击桌面小组件标题时弹出的内容浮层；点击浮层外的空白区域关闭。 */
class NoteQuickViewActivity : ComponentActivity() {
    companion object {
        const val EXTRA_NOTE_ID = "note_id"
    }

    private val noteIdState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        noteIdState.value = intent.getStringExtra(EXTRA_NOTE_ID)
        enableEdgeToEdge()
        setContent {
            val settings = remember { SettingsStore.load(applicationContext) }
            MemoTheme(
                darkMode = settings.darkMode,
                palette = settings.palette,
                fontScale = settings.fontScale,
            ) {
                QuickView(noteId = noteIdState.value, onClose = { finish() })
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        noteIdState.value = intent.getStringExtra(EXTRA_NOTE_ID)
    }
}

@Composable
private fun QuickView(noteId: String?, onClose: () -> Unit) {
    val context = LocalContext.current
    var note by remember { mutableStateOf<Note?>(null) }
    var loaded by remember { mutableStateOf(false) }
    var playingFile by remember { mutableStateOf<String?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    fun stopAudio() {
        runCatching { player?.release() }
        player = null
        playingFile = null
    }

    fun toggleAudio(fileName: String) {
        val wasPlaying = playingFile == fileName
        stopAudio()
        if (wasPlaying) return
        val file = Attachments.file(context, fileName)
        val p = runCatching {
            MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                start()
                setOnCompletionListener { playingFile = null }
            }
        }.getOrNull()
        if (p != null) {
            player = p
            playingFile = fileName
        } else {
            Toast.makeText(context, "无法播放这段录音", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(noteId) {
        runCatching { player?.release() }
        player = null
        playingFile = null
        loaded = false
        note = if (noteId == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                NotesStore(context.applicationContext).load().firstOrNull { it.id == noteId }
            }
        }
        loaded = true
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { player?.release() }
        }
    }

    val colors = LocalAppleColors.current
    BackHandler(onBack = onClose)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.scrim)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(colors.card)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
        ) {
            if (!loaded) {
                Text("加载中…", color = colors.secondaryText, fontSize = 14.sp)
            } else if (note == null) {
                Text("备忘录不存在或已删除", color = colors.secondaryText, fontSize = 14.sp)
            } else {
                val n = note!!
                if (n.locked) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("私密备忘录", color = colors.secondaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("这条备忘录已加锁", color = colors.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                Text("请在轻记内输入密码查看", color = colors.secondaryText, fontSize = 14.sp)
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text("点击空白处关闭", color = colors.secondaryText, fontSize = 12.sp)
                    }
                    return@Column
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(priorityColor(n.priority, colors))
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        n.priority.label,
                        color = priorityColor(n.priority, colors),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (n.completed) {
                        Spacer(Modifier.width(8.dp))
                        Text("已完成", color = colors.secondaryText, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    n.title.ifBlank { "无标题" },
                    color = colors.text,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                Text(formatDueDateTime(n.dueAt, allDay = n.allDay), color = colors.secondaryText, fontSize = 13.sp)
                val meta = buildList {
                    if (n.repeat != RepeatType.NONE) add("重复：${n.repeat.label}")
                    if (n.rollover) add("未完成自动顺延")
                    if (n.remind) add("到点提醒")
                }.joinToString(" · ")
                if (meta.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(meta, color = colors.secondaryText, fontSize = 12.sp)
                }
                if (n.content.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Text(n.content, color = colors.text, fontSize = 16.sp, lineHeight = 24.sp)
                } else {
                    Spacer(Modifier.height(12.dp))
                    Text("（没有填写内容）", color = colors.tertiaryText, fontSize = 14.sp)
                }
                if (n.subtasks.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    n.subtaskProgress()?.let { progress ->
                        Text(
                            "子任务 $progress",
                            color = colors.secondaryText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                    n.subtasks.forEach { task ->
                        Text(
                            (if (task.done) "✓ " else "○ ") + task.text,
                            color = if (task.done) colors.green else colors.text,
                            fontSize = 14.sp,
                            textDecoration = if (task.done) TextDecoration.LineThrough else null,
                        )
                    }
                }
                if (n.attachments.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "附件 ${n.attachments.size}",
                        color = colors.secondaryText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(6.dp))
                    n.attachments.forEach { att ->
                        if (att.type == "image") {
                            val bmp = remember(att.fileName) {
                                decodeSampledBitmap(Attachments.file(context, att.fileName).absolutePath)
                            }
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = att.name,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop,
                                )
                                Spacer(Modifier.height(6.dp))
                            } else {
                                Text(
                                    "图片无法加载",
                                    color = colors.secondaryText,
                                    fontSize = 13.sp,
                                )
                                Spacer(Modifier.height(6.dp))
                            }
                        } else {
                            val playing = playingFile == att.fileName
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.background)
                                    .clickable { toggleAudio(att.fileName) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    if (playing) "■" else "▶",
                                    color = colors.accent,
                                    fontSize = 16.sp,
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        att.name.ifBlank { "音频" },
                                        color = colors.text,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                    )
                                    Text(
                                        if (playing) "正在播放，点击停止" else "点击播放音频",
                                        color = colors.secondaryText,
                                        fontSize = 11.sp,
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
                if (n.category != "NONE" || n.tags.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    val tags = buildList {
                        if (n.category != "NONE") add(com.example.memo.categoryLabel(n.category))
                        n.tags.forEach { add("#$it") }
                    }.joinToString("  ")
                    Text(tags, color = colors.accent, fontSize = 12.sp)
                }
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(colors.accent)
                        .clickable {
                            val intent = Intent(context, MainActivity::class.java)
                                .putExtra(MainActivity.EXTRA_OPEN_NOTE_ID, n.id)
                                .addFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK or
                                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                                )
                            context.startActivity(intent)
                            onClose()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "编辑内容",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text("点击空白处关闭", color = colors.secondaryText, fontSize = 12.sp)
                }
            }
        }
    }
}

private fun decodeSampledBitmap(path: String, maxDim: Int = 720): Bitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    var sample = 1
    while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) sample *= 2
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    BitmapFactory.decodeFile(path, opts)
}.getOrNull()

package com.example.memo.widget

import android.app.DatePickerDialog
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memo.SettingsStore
import com.example.memo.dayDiff
import com.example.memo.startOfDay
import com.example.memo.ui.LocalAppleColors
import com.example.memo.ui.MemoTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

private data class EventDraft(
    val id: String,
    val title: String,
    val day: Long,
)

class CountdownConfigActivity : ComponentActivity() {
    companion object {
        const val ACTION_EDIT_SHARED = "com.example.memo.action.EDIT_COUNTDOWNS"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val widgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        // widgetId 无效时只接受应用内“添加倒计时”入口：事件对所有倒计时小组件共享。
        val fromHome = widgetId == AppWidgetManager.INVALID_APPWIDGET_ID &&
            intent?.action == ACTION_EDIT_SHARED
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID && !fromHome) {
            finish()
            return
        }
        setContent {
            val settings = remember { SettingsStore.load(applicationContext) }
            MemoTheme(
                darkMode = settings.darkMode,
                palette = settings.palette,
                fontScale = settings.fontScale,
            ) {
                CountdownConfigScreen(
                    widgetId = widgetId,
                    fromHome = fromHome,
                    onCancel = { finish() },
                    onSave = { events ->
                        CountdownStore.saveEvents(this, widgetId, events)
                        CountdownWidgetProvider.updateAll(this)
                        if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                            setResult(
                                RESULT_OK,
                                Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId),
                            )
                        } else if (AppWidgetManager.getInstance(this).getAppWidgetIds(
                                ComponentName(this, CountdownWidgetProvider::class.java)
                            ).isEmpty()
                        ) {
                            Toast.makeText(
                                this,
                                "已保存，在桌面添加倒计时小组件后即可显示",
                                Toast.LENGTH_LONG,
                            ).show()
                        }
                        finish()
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CountdownConfigScreen(
    widgetId: Int,
    fromHome: Boolean = false,
    onCancel: () -> Unit,
    onSave: (List<CountdownEvent>) -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalAppleColors.current
    var events by remember(widgetId) {
        mutableStateOf(
            CountdownStore.getEvents(context, widgetId).map {
                EventDraft(it.id, it.title, it.targetDay)
            }
        )
    }

    fun pickDate(draftId: String) {
        val current = events.firstOrNull { it.id == draftId } ?: return
        val cal = Calendar.getInstance().apply { timeInMillis = current.day }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val chosen = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                events = events.map {
                    if (it.id == draftId) it.copy(day = chosen) else it
                }
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH),
        ).show()
    }

    fun updateEvent(draftId: String, transform: (EventDraft) -> EventDraft) {
        events = events.map { if (it.id == draftId) transform(it) else it }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = colors.background,
        unfocusedContainerColor = colors.background,
        focusedBorderColor = colors.accent,
        unfocusedBorderColor = colors.separator,
        cursorColor = colors.accent,
        focusedTextColor = colors.text,
        unfocusedTextColor = colors.text,
        focusedPlaceholderColor = colors.secondaryText,
        unfocusedPlaceholderColor = colors.secondaryText,
    )

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    titleContentColor = colors.text,
                    navigationIconContentColor = colors.accent,
                ),
                title = { Text(if (fromHome) "添加倒计时" else "倒计时小组件", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(
                if (fromHome) "倒计时事件（保存后会同步到桌面的倒计时小组件）" else "倒计时事件",
                color = colors.secondaryText,
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(8.dp))
            if (events.isEmpty()) {
                Text(
                    "还没有事件，点击下方按钮添加一个吧",
                    color = colors.secondaryText,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            }
            events.forEachIndexed { index, draft ->
                if (index > 0) Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.card)
                        .border(1.dp, colors.separator, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = draft.title,
                            onValueChange = { value ->
                                updateEvent(draft.id) { it.copy(title = value) }
                            },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("事件名称", color = colors.secondaryText) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                        )
                        TextButton(onClick = {
                            events = events.filterNot { it.id == draft.id }
                        }) {
                            Text("删除", color = colors.red, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.chipFill)
                            .clickable { pickDate(draft.id) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                formatTargetDate(draft.day),
                                color = colors.text,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Text("点击修改日期", color = colors.secondaryText, fontSize = 11.sp)
                        }
                        Icon(Icons.Default.DateRange, contentDescription = null, tint = colors.accent)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PresetChip("设为春节") {
                            updateEvent(draft.id) {
                                it.copy(
                                    title = "春节",
                                    day = CountdownStore.nextSpringFestival(System.currentTimeMillis()),
                                )
                            }
                        }
                        PresetChip("设为元旦") {
                            updateEvent(draft.id) {
                                it.copy(
                                    title = "元旦",
                                    day = CountdownStore.nextNewYear(System.currentTimeMillis()),
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("添加事件", color = colors.secondaryText, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PresetChip("+ 春节") {
                    events = events + EventDraft(
                        UUID.randomUUID().toString(),
                        "春节",
                        CountdownStore.nextSpringFestival(System.currentTimeMillis()),
                    )
                }
                PresetChip("+ 元旦") {
                    events = events + EventDraft(
                        UUID.randomUUID().toString(),
                        "元旦",
                        CountdownStore.nextNewYear(System.currentTimeMillis()),
                    )
                }
                PresetChip("+ 自定义") {
                    val cal = Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_MONTH, 7)
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    events = events + EventDraft(UUID.randomUUID().toString(), "新事件", cal.timeInMillis)
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "小组件预览：",
                color = colors.secondaryText,
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(4.dp))
            val now = System.currentTimeMillis()
            events.forEach { draft ->
                val diff = dayDiff(now, draft.day)
                val label = if (diff >= 0) {
                    "离${draft.title.ifBlank { "目标" }}还剩 $diff 天"
                } else {
                    "${draft.title.ifBlank { "目标" }}已过去 ${-diff} 天"
                }
                Text(
                    label,
                    color = colors.text,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 2.dp),
                )
            }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    if (events.isEmpty()) {
                        Toast.makeText(context, "请至少添加一个倒计时事件", Toast.LENGTH_SHORT).show()
                    } else {
                        onSave(
                            events.map {
                                CountdownEvent(
                                    id = it.id,
                                    title = it.title.trim().ifBlank { "目标" },
                                    targetDay = startOfDay(it.day),
                                )
                            }
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.card,
                ),
            ) {
                Text("保存", fontSize = 16.sp)
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                Text("取消", color = colors.accent)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PresetChip(label: String, onClick: () -> Unit) {
    val colors = LocalAppleColors.current
    Text(
        text = label,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(colors.chipFill)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        color = colors.accent,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
    )
}

private fun formatTargetDate(day: Long): String =
    SimpleDateFormat("yyyy年M月d日 EEE", Locale.CHINA).format(Date(day))

@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.memo.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import com.example.memo.AppSettings
import com.example.memo.Note
import com.example.memo.SecurityStore
import com.example.memo.startOfDay
import java.util.Calendar

@Composable
fun SettingsScreen(
    settings: AppSettings,
    hasPin: Boolean,
    onSettingsChange: (AppSettings) -> Unit,
    onBack: () -> Unit,
    onSwipeRight: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onSetPin: (String) -> Unit,
    onClearPin: () -> Unit,
    onOpenGuide: () -> Unit,
    onCheckUpdate: () -> Unit,
    checkingUpdate: Boolean,
    currentVersion: String,
    bottomBar: @Composable () -> Unit = {},
) {
    BackHandler(onBack = onBack)
    val colors = LocalAppleColors.current
    val density = LocalDensity.current
    val swipeThreshold = with(density) { 72.dp.toPx() }
    var showSetPin by remember { mutableStateOf(false) }
    var showChangePin by remember { mutableStateOf(false) }
    var showClearPin by remember { mutableStateOf(false) }

    if (showSetPin) {
        PinSetDialog(
            requireOld = false,
            title = "设置私密密码",
            onDismiss = { showSetPin = false },
            onSet = { pin ->
                onSetPin(pin)
                showSetPin = false
            },
        )
    }
    if (showChangePin) {
        PinSetDialog(
            requireOld = true,
            title = "修改私密密码",
            onDismiss = { showChangePin = false },
            onSet = { pin ->
                onSetPin(pin)
                showChangePin = false
            },
        )
    }
    if (showClearPin) {
        PinVerifyDialog(
            title = "关闭私密密码",
            onDismiss = { showClearPin = false },
            onVerified = {
                showClearPin = false
                onClearPin()
            },
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(onSwipeRight, swipeThreshold) {
                    var total = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { total = 0f },
                        onDragCancel = { total = 0f },
                        onDragEnd = {
                            if (total >= swipeThreshold) onSwipeRight()
                            total = 0f
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            total += dragAmount
                        },
                    )
                },
            containerColor = colors.background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colors.background,
                        titleContentColor = colors.text,
                    ),
                    title = { Text("设置", fontWeight = FontWeight.SemiBold) },
                )
            },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 96.dp),
            ) {
            SettingsSection("帮助与更新")
            SettingsCard {
                SettingsRow("使用说明", "1 分钟了解轻记的主要功能（含桌面小组件）") { onOpenGuide() }
                Divider(colors.separator)
                SettingsRow(
                    if (checkingUpdate) "正在检查更新…" else "检查更新",
                    if (currentVersion.isNotBlank()) "当前版本 $currentVersion" else "点击检查新版本",
                ) { if (!checkingUpdate) onCheckUpdate() }
            }

            SettingsSection("外观")
            SettingsCard {
                SettingLabel("深色模式")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("system" to "跟随系统", "light" to "浅色", "dark" to "深色").forEach { (k, label) ->
                        ChoiceChip(label, settings.darkMode == k) {
                            onSettingsChange(settings.copy(darkMode = k))
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                SettingLabel("主题配色")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PALETTES.forEach { (k, label) ->
                        val preview = when (k) {
                            "green" -> Color(0xFF34C759)
                            "purple" -> Color(0xFFAF52DE)
                            "orange" -> Color(0xFFFF9500)
                            "pink" -> Color(0xFFFF2D55)
                            else -> Color(0xFF007AFF)
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (settings.palette == k) preview.copy(alpha = 0.16f) else colors.chipFill)
                                .border(
                                    1.dp,
                                    if (settings.palette == k) preview else Color.Transparent,
                                    RoundedCornerShape(20.dp),
                                )
                                .clickable { onSettingsChange(settings.copy(palette = k)) }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(preview)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(label, color = colors.text, fontSize = 12.sp)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                SettingLabel("字体大小")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.9f to "小", 1.0f to "标准", 1.15f to "大", 1.3f to "特大").forEach { (scale, label) ->
                        ChoiceChip(label, settings.fontScale == scale) {
                            onSettingsChange(settings.copy(fontScale = scale))
                        }
                    }
                }
            }

            SettingsSection("通知")
            SettingsCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("通知栏/锁屏显示今日待办", color = colors.text, fontSize = 15.sp)
                        Text(
                            "常驻通知展示今天要做的待办；锁屏是否显示还取决于系统设置",
                            color = colors.secondaryText,
                            fontSize = 11.sp,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = settings.todayNotification,
                        onCheckedChange = { checked ->
                            if (checked) onRequestNotificationPermission()
                            onSettingsChange(settings.copy(todayNotification = checked))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = colors.switchTrack,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = colors.tertiaryText,
                        ),
                    )
                }
            }

            SettingsSection("隐私")
            SettingsCard {
                if (hasPin) {
                    SettingsRow("修改私密密码", "修改查看私密分组所需的密码") { showChangePin = true }
                    Divider(colors.separator)
                    SettingsRow("关闭私密密码", "关闭后所有私密备忘录会解除锁定", danger = true) {
                        showClearPin = true
                    }
                } else {
                    SettingsRow("设置私密密码", "为私密分组设置 4 位以上数字密码") { showSetPin = true }
                }
            }

            SettingsSection("数据")
            SettingsCard {
                SettingsRow("导出备份（JSON）", "保存到文件，可发送到其他手机") { onExport() }
                Divider(colors.separator)
                SettingsRow("导入备份", "从 JSON 备份文件恢复（可选合并或覆盖）") { onImport() }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                "轻记 · 数据保存在本机",
                modifier = Modifier.fillMaxWidth(),
                color = colors.tertiaryText,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        ) {
            bottomBar()
        }
    }
}

@Composable
private fun SettingsSection(title: String) {
    val colors = LocalAppleColors.current
    Text(
        title,
        modifier = Modifier.padding(start = 4.dp, top = 16.dp, bottom = 6.dp),
        color = colors.secondaryText,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    val colors = LocalAppleColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.card)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        content()
    }
}

@Composable
private fun SettingLabel(text: String) {
    Text(
        text,
        modifier = Modifier.padding(bottom = 6.dp),
        color = LocalAppleColors.current.text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
    )
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = LocalAppleColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) colors.accent else colors.chipFill)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = if (selected) Color.White else colors.text,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String,
    danger: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = LocalAppleColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = if (danger) colors.red else colors.text, fontSize = 15.sp)
            Text(subtitle, color = colors.secondaryText, fontSize = 11.sp)
        }
        Text("›", color = colors.tertiaryText, fontSize = 20.sp)
    }
}

@Composable
private fun Divider(color: Color) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(color)
    )
}

@Composable
fun PinVerifyDialog(
    title: String = "输入私密密码",
    onDismiss: () -> Unit,
    onVerified: () -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalAppleColors.current
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        title = { Text(title, color = colors.text) },
        text = {
            Column {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { v ->
                        pin = v.filter { it.isDigit() }.take(12)
                        error = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("数字密码", color = colors.secondaryText) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(12.dp),
                    colors = pinFieldColors(colors),
                )
                if (error.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(error, color = colors.red, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (SecurityStore.verify(context, pin)) {
                    onVerified()
                } else {
                    error = "密码错误"
                }
            }) {
                Text("确定", color = colors.accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = colors.secondaryText)
            }
        },
    )
}

@Composable
fun PinSetDialog(
    requireOld: Boolean,
    title: String,
    onDismiss: () -> Unit,
    onSet: (String) -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalAppleColors.current
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        title = { Text(title, color = colors.text) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (requireOld) {
                    OutlinedTextField(
                        value = oldPin,
                        onValueChange = { oldPin = it.filter(Char::isDigit).take(12); error = "" },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("原密码", color = colors.secondaryText) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(12.dp),
                        colors = pinFieldColors(colors),
                    )
                }
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { newPin = it.filter(Char::isDigit).take(12); error = "" },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("新密码（4 位以上数字）", color = colors.secondaryText) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(12.dp),
                    colors = pinFieldColors(colors),
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { confirmPin = it.filter(Char::isDigit).take(12); error = "" },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("再次输入新密码", color = colors.secondaryText) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(12.dp),
                    colors = pinFieldColors(colors),
                )
                if (error.isNotBlank()) {
                    Text(error, color = colors.red, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                when {
                    requireOld && !SecurityStore.verify(context, oldPin) -> error = "原密码错误"
                    newPin.length < 4 -> error = "密码至少 4 位"
                    newPin != confirmPin -> error = "两次输入不一致"
                    else -> onSet(newPin)
                }
            }) {
                Text("保存", color = colors.accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = colors.secondaryText)
            }
        },
    )
}

@Composable
fun pinFieldColors(colors: AppleColors) = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = colors.chipFill,
    unfocusedContainerColor = colors.chipFill,
    focusedBorderColor = colors.accent,
    unfocusedBorderColor = Color.Transparent,
    cursorColor = colors.accent,
    focusedTextColor = colors.text,
    unfocusedTextColor = colors.text,
    focusedPlaceholderColor = colors.secondaryText,
    unfocusedPlaceholderColor = colors.secondaryText,
)

@Composable
fun StatsScreen(
    notes: List<Note>,
    onBack: () -> Unit,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    bottomBar: @Composable () -> Unit = {},
) {
    BackHandler(onBack = onBack)
    val colors = LocalAppleColors.current
    val now = remember { System.currentTimeMillis() }
    val today = remember(now) { startOfDay(now) }
    var trendRange by remember { mutableStateOf("month") }
    val completedNotes = remember(notes) { notes.filter { it.completed } }
    val total = notes.size
    val completedCount = completedNotes.size
    val rate = if (total == 0) 0 else (completedCount * 100) / total

    val completionDays = remember(notes) {
        notes.filter { it.completed }
            .map { startOfDay(it.completedAt ?: it.updatedAt) }
            .toSet()
    }

    val streak = remember(notes, today) {
        var day = if (completionDays.contains(today)) today else {
            Calendar.getInstance().apply {
                timeInMillis = today
                add(Calendar.DAY_OF_MONTH, -1)
            }.timeInMillis
        }
        var count = 0
        while (completionDays.contains(day)) {
            count++
            day = Calendar.getInstance().apply {
                timeInMillis = day
                add(Calendar.DAY_OF_MONTH, -1)
            }.timeInMillis
        }
        count
    }

    val weekTotal = remember(notes, today) {
        val start = Calendar.getInstance().apply {
            timeInMillis = today
            add(Calendar.DAY_OF_MONTH, -6)
        }.timeInMillis
        notes.count { it.completed && startOfDay(it.completedAt ?: it.updatedAt) >= start }
    }
    val trendData = remember(notes, today, trendRange) {
        val completedDays = notes.filter { it.completed }
            .map { startOfDay(it.completedAt ?: it.updatedAt) }
        when (trendRange) {
            "month" -> (0 until 30).map { idx ->
                val offset = idx - 29
                val day = Calendar.getInstance().apply {
                    timeInMillis = today
                    add(Calendar.DAY_OF_MONTH, offset)
                }.timeInMillis
                val label = when {
                    offset == 0 -> "今天"
                    idx % 5 == 0 -> "${
                        Calendar.getInstance().apply { timeInMillis = day }
                            .get(Calendar.DAY_OF_MONTH)
                    }日"
                    else -> ""
                }
                label to completedDays.count { it == day }
            }
            "year" -> (0 until 12).map { idx ->
                val cal = Calendar.getInstance().apply {
                    timeInMillis = today
                    set(Calendar.DAY_OF_MONTH, 1)
                    add(Calendar.MONTH, idx - 11)
                }
                val monthStart = startOfDay(cal.timeInMillis)
                val nextStart = startOfDay(
                    (cal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }.timeInMillis
                )
                "${cal.get(Calendar.MONTH) + 1}月" to completedDays.count { it >= monthStart && it < nextStart }
            }
            else -> {
                if (completedDays.isEmpty()) {
                    listOf("暂无" to 0)
                } else {
                    val earliest = completedDays.minOrNull() ?: today
                    val cursor = Calendar.getInstance().apply {
                        timeInMillis = earliest
                        set(Calendar.DAY_OF_MONTH, 1)
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val out = mutableListOf<Pair<String, Int>>()
                    var guard = 0
                    while (cursor.timeInMillis <= today && guard < 240) {
                        val start = startOfDay(cursor.timeInMillis)
                        val next = (cursor.clone() as Calendar).apply {
                            set(Calendar.DAY_OF_MONTH, 1)
                            add(Calendar.MONTH, 1)
                        }
                        val nextStart = startOfDay(next.timeInMillis)
                        out.add(
                            "${cursor.get(Calendar.YEAR) % 100}/${cursor.get(Calendar.MONTH) + 1}" to
                                completedDays.count { it >= start && it < nextStart }
                        )
                        cursor.timeInMillis = next.timeInMillis
                        guard++
                    }
                    if (out.size > 24) {
                        val firstYear = Calendar.getInstance().apply {
                            timeInMillis = earliest
                        }.get(Calendar.YEAR)
                        val lastYear = Calendar.getInstance().apply {
                            timeInMillis = today
                        }.get(Calendar.YEAR)
                        (firstYear..lastYear).map { year ->
                            val yearStart = Calendar.getInstance().apply {
                                set(year, Calendar.JANUARY, 1, 0, 0, 0)
                                set(Calendar.MILLISECOND, 0)
                            }.timeInMillis
                            val nextYearStart = Calendar.getInstance().apply {
                                set(year + 1, Calendar.JANUARY, 1, 0, 0, 0)
                                set(Calendar.MILLISECOND, 0)
                            }.timeInMillis
                            "$year" to completedDays.count { it >= yearStart && it < nextYearStart }
                        }
                    } else {
                        out.ifEmpty { listOf("暂无" to 0) }
                    }
                }
            }
        }
    }
    val maxTrend = (trendData.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    val todayDone = notes.count {
        it.completed && startOfDay(it.completedAt ?: it.updatedAt) == today
    }
    val active = notes.count { !it.completed && !it.locked }
    val overdue = notes.count { !it.completed && !it.locked && startOfDay(it.dueAt) < today }

    val density = LocalDensity.current
    val swipeThreshold = with(density) { 72.dp.toPx() }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(onSwipeLeft, onSwipeRight, swipeThreshold) {
                    var total = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { total = 0f },
                        onDragCancel = { total = 0f },
                        onDragEnd = {
                            if (total <= -swipeThreshold) onSwipeLeft()
                            else if (total >= swipeThreshold) onSwipeRight()
                            total = 0f
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            total += dragAmount
                        },
                    )
                },
            containerColor = colors.background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colors.background,
                        titleContentColor = colors.text,
                    ),
                    title = { Text("统计与打卡", fontWeight = FontWeight.SemiBold) },
                )
            },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 96.dp),
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatCard("完成率", "$rate%", "共 $total 条，已完成 $completedCount 条", Modifier.weight(1f))
                StatCard("连续打卡", "$streak 天", "每天至少完成一条", Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatCard("今日完成", "$todayDone 条", "待办 $active 条，已过期 $overdue 条", Modifier.weight(1f))
                StatCard("本周完成", "$weekTotal 条", "近 7 天完成 $weekTotal 条", Modifier.weight(1f))
            }

            Spacer(Modifier.height(18.dp))
            Text(
                "完成趋势",
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
                color = colors.secondaryText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("month" to "一个月", "year" to "一年", "all" to "全部").forEach { (key, label) ->
                    ChoiceChip(label, trendRange == key) { trendRange = key }
                }
            }
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.card)
                    .padding(16.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(if (trendRange == "month") 1.dp else 2.dp),
                ) {
                    trendData.forEach { (_, count) ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier
                                .weight(1f)
                                .height(150.dp),
                        ) {
                            Text(
                                count.toString(),
                                color = colors.text,
                                fontSize = if (trendData.size > 20) 7.sp else 9.sp,
                                maxLines = 1,
                            )
                            Spacer(Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.62f)
                                    .height((8 + 90f * count / maxTrend).dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (count > 0) colors.accent else colors.chipFill),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                when {
                    trendRange == "month" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            val cal0 = Calendar.getInstance().apply {
                                timeInMillis = today
                                add(Calendar.DAY_OF_MONTH, -29)
                            }
                            val cal1 = Calendar.getInstance().apply {
                                timeInMillis = today
                                add(Calendar.DAY_OF_MONTH, -14)
                            }
                            Text(
                                "${cal0.get(Calendar.DAY_OF_MONTH)}日",
                                color = colors.secondaryText,
                                fontSize = 9.sp,
                            )
                            Text(
                                "${cal1.get(Calendar.DAY_OF_MONTH)}日",
                                color = colors.secondaryText,
                                fontSize = 9.sp,
                            )
                            Text("今天", color = colors.secondaryText, fontSize = 9.sp)
                        }
                    }
                    trendData.size <= 12 -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            trendData.forEach { (label, _) ->
                                Text(
                                    label,
                                    modifier = Modifier.weight(1f),
                                    color = colors.secondaryText,
                                    fontSize = 9.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                    else -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            val mid = (trendData.size - 1) / 2
                            Text(trendData.first().first, color = colors.secondaryText, fontSize = 9.sp)
                            Text(trendData[mid].first, color = colors.secondaryText, fontSize = 9.sp)
                            Text(trendData.last().first, color = colors.secondaryText, fontSize = 9.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.card)
                    .padding(16.dp),
            ) {
                Text("小提示", color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "在列表里勾选圆圈即可完成一条备忘录；完成一条重复任务是明天继续打卡的好办法。长按卡片可以批量完成、删除或调整日期与优先级。",
                    color = colors.secondaryText,
                    fontSize = 13.sp,
                )
            }
            Spacer(Modifier.height(12.dp))
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        ) {
            bottomBar()
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, subtitle: String, modifier: Modifier = Modifier) {
    val colors = LocalAppleColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(colors.card)
            .padding(14.dp),
    ) {
        Text(title, color = colors.secondaryText, fontSize = 12.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = colors.accent, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Text(subtitle, color = colors.secondaryText, fontSize = 10.sp)
    }
}

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalAnimationApi::class)

package com.example.memo.ui

import android.Manifest
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.example.memo.AppSettings
import com.example.memo.Attachments
import com.example.memo.Attachment
import com.example.memo.CATEGORY_OPTIONS
import com.example.memo.GuideStore
import com.example.memo.Note
import com.example.memo.NotesStore
import com.example.memo.Priority
import com.example.memo.RepeatType
import com.example.memo.SecurityStore
import com.example.memo.SettingsStore
import com.example.memo.SmartParser
import com.example.memo.SubTask
import com.example.memo.reminder.TodayNotification
import com.example.memo.categoryLabel
import com.example.memo.completeNote
import com.example.memo.formatCalendarMonth
import com.example.memo.formatDayTitle
import com.example.memo.formatDueDateTime
import com.example.memo.formatFullDate
import com.example.memo.reminder.ReminderScheduler
import com.example.memo.sortedForDisplay
import com.example.memo.startOfDay
import com.example.memo.subtaskProgress
import com.example.memo.uncompleteNote
import com.example.memo.update.UpdateCheckResult
import com.example.memo.update.UpdateChecker
import com.example.memo.update.UpdateDownloadState
import com.example.memo.update.UpdateDownloader
import com.example.memo.update.UpdateInfo
import com.example.memo.update.UpdateInstaller
import com.example.memo.update.UpdatePendingStore
import com.example.memo.widget.CountdownWidgetProvider
import com.example.memo.widget.CountdownConfigActivity
import com.example.memo.widget.MemoWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Executors
import kotlin.math.roundToInt

private data class NoteDraft(
    val title: String,
    val content: String,
    val dueAt: Long,
    val allDay: Boolean,
    val priority: Priority,
    val repeat: RepeatType,
    val repeatEndAt: Long?,
    val remind: Boolean,
    val rollover: Boolean,
    val subtasks: List<SubTask>,
    val category: String,
    val tags: List<String>,
    val attachments: List<Attachment>,
    val locked: Boolean,
)

private data class RootScreen(
    val page: String,
    val transition: String = "NONE",
    val isEditor: Boolean = false,
    val editorId: String? = null,
    val editingNote: Note? = null,
)

@Composable
fun MemoApp(
    route: String? = null,
    reloadKey: Int = 0,
    onRouteConsumed: () -> Unit = {},
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val store = remember { NotesStore(appContext) }
    val io = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) {
        onDispose { io.shutdown() }
    }

    var notes by remember { mutableStateOf<List<Note>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var selectedDay by remember { mutableStateOf<Long?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Note?>(null) }
    var page by remember { mutableStateOf(MemoPage.HOME) }
    var pageTransition by remember { mutableStateOf("NONE") }
    var settings by remember { mutableStateOf(SettingsStore.load(appContext)) }
    var hasPin by remember { mutableStateOf(SecurityStore.hasPin(appContext)) }
    var privateUnlocked by remember { mutableStateOf(false) }
    var pendingLockedNote by remember { mutableStateOf<Note?>(null) }
    var pendingImport by remember { mutableStateOf<List<Note>?>(null) }
    var showNewEntryChooser by remember { mutableStateOf(false) }
    val guideSeenAtLaunch = remember { GuideStore.hasSeen(appContext) }
    var showGuide by remember { mutableStateOf(!guideSeenAtLaunch) }
    var guideIsFirstLaunch by remember { mutableStateOf(!guideSeenAtLaunch) }
    var pendingUpdate by remember { mutableStateOf<UpdateInfo?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var updateDownloadState by remember { mutableStateOf<UpdateDownloadState>(UpdateDownloadState.Idle) }
    var checkingUpdate by remember { mutableStateOf(false) }
    var autoUpdateChecked by remember { mutableStateOf(false) }
    val updateScope = rememberCoroutineScope()

    val navigatePage: (MemoPage, String) -> Unit = { target, effect ->
        if (target != page) {
            pageTransition = effect
            page = target
        }
    }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(context, "未授予通知权限，今日待办不会显示", Toast.LENGTH_SHORT).show()
        }
        TodayNotification.update(appContext, notes, settings.todayNotification)
    }

    fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val ok = runCatching {
                val text = NotesStore.toJson(notes)
                appContext.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(text.toByteArray(Charsets.UTF_8))
                }
            }.isSuccess
            Toast.makeText(context, if (ok) "备份已导出" else "导出失败", Toast.LENGTH_SHORT).show()
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val text = runCatching {
                appContext.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.getOrNull()
            val parsed = text?.let { runCatching { NotesStore.parseJson(it) }.getOrNull() }
            if (parsed == null) {
                Toast.makeText(context, "无法读取备份文件", Toast.LENGTH_SHORT).show()
            } else {
                pendingImport = parsed
            }
        }
    }

    LaunchedEffect(reloadKey) {
        val loadedNotes = withContext(Dispatchers.IO) {
            runCatching {
                val data = store.loadNormalized()
                ReminderScheduler.sync(appContext, data)
                MemoWidgetProvider.updateAll(appContext)
                CountdownWidgetProvider.updateAll(appContext)
                data
            }.getOrDefault(emptyList())
        }
        notes = loadedNotes
        loaded = true
        hasPin = SecurityStore.hasPin(appContext)
        settings = SettingsStore.load(appContext)
        TodayNotification.update(appContext, loadedNotes, settings.todayNotification)
    }

    // 每次启动自动检查一次新版本；失败不打扰用户（设置里仍可手动检查）。
    LaunchedEffect(loaded) {
        if (loaded && !autoUpdateChecked) {
            autoUpdateChecked = true
            val result = UpdateChecker.fetchLatest(appContext)
            if (result is UpdateCheckResult.Available) {
                pendingUpdate = result.info
                val cached = UpdatePendingStore.readyFile(appContext, result.info.versionName)
                if (cached != null && updateDownloadState !is UpdateDownloadState.Downloading) {
                    updateDownloadState = UpdateDownloadState.Ready(cached)
                }
                if (!showGuide) showUpdateDialog = true
            } else if (result is UpdateCheckResult.UpToDate) {
                UpdatePendingStore.clearDownloaded(appContext)
            }
        }
    }

    fun checkForUpdate(manual: Boolean) {
        if (checkingUpdate) return
        updateScope.launch {
            checkingUpdate = true
            val result = UpdateChecker.fetchLatest(appContext)
            checkingUpdate = false
            when (result) {
                is UpdateCheckResult.Available -> {
                    pendingUpdate = result.info
                    val cached = UpdatePendingStore.readyFile(appContext, result.info.versionName)
                    updateDownloadState = if (cached != null) UpdateDownloadState.Ready(cached) else UpdateDownloadState.Idle
                    showUpdateDialog = true
                }
                is UpdateCheckResult.UpToDate -> {
                    UpdatePendingStore.clearDownloaded(appContext)
                    if (manual) {
                        Toast.makeText(
                            context,
                            "已是最新版本（${UpdateChecker.currentVersionName(appContext)}）",
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                }
                is UpdateCheckResult.Failed -> if (manual) {
                    Toast.makeText(context, "检查更新失败：${result.reason}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun startUpdateDownload(info: UpdateInfo) {
        if (updateDownloadState is UpdateDownloadState.Downloading) return
        updateScope.launch {
            updateDownloadState = UpdateDownloadState.Downloading(null)
            try {
                val file = UpdateDownloader.download(appContext, info) { percent ->
                    updateDownloadState = UpdateDownloadState.Downloading(percent)
                }
                UpdatePendingStore.recordDownloaded(appContext, info, file)
                updateDownloadState = UpdateDownloadState.Ready(file)
                if (UpdateInstaller.canInstall(appContext)) {
                    UpdatePendingStore.clearWaitingForPermission(appContext)
                    runCatching { UpdateInstaller.openInstaller(appContext, file) }
                        .onFailure {
                            updateDownloadState = UpdateDownloadState.Failed(it.message ?: "无法打开系统安装界面")
                        }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                updateDownloadState = UpdateDownloadState.Failed(e.message ?: "下载失败，请重试")
            }
        }
    }

    fun openReadyInstaller(file: File) {
        if (UpdateInstaller.canInstall(appContext)) {
            UpdatePendingStore.clearWaitingForPermission(appContext)
            runCatching { UpdateInstaller.openInstaller(appContext, file) }
                .onFailure {
                    updateDownloadState = UpdateDownloadState.Failed(it.message ?: "无法打开系统安装界面")
                }
        } else {
            val permissionIntent = UpdateInstaller.unknownSourcesIntent(appContext)
            if (permissionIntent != null) {
                UpdatePendingStore.markWaitingForPermission(appContext)
                runCatching { appContext.startActivity(permissionIntent) }
                    .onFailure {
                        UpdatePendingStore.clearWaitingForPermission(appContext)
                        updateDownloadState = UpdateDownloadState.Failed("无法打开安装权限设置")
                    }
            } else {
                updateDownloadState = UpdateDownloadState.Failed("无法打开安装权限设置")
            }
        }
    }

    LaunchedEffect(route, loaded) {
        if (route == null || !loaded) return@LaunchedEffect
        when {
            route == "new" -> {
                editing = null
                showEditor = true
            }
            route.startsWith("note:") -> {
                val id = route.removePrefix("note:")
                val note = notes.firstOrNull { it.id == id }
                if (note != null) {
                    if (note.locked && !privateUnlocked) {
                        pendingLockedNote = note
                    } else {
                        editing = note
                        showEditor = true
                    }
                }
            }
        }
        onRouteConsumed()
    }

    fun persist(list: List<Note>) {
        notes = list
        io.execute {
            runCatching { store.save(list) }
            runCatching { ReminderScheduler.sync(appContext, list) }
            runCatching { MemoWidgetProvider.updateAll(appContext) }
            runCatching { CountdownWidgetProvider.updateAll(appContext) }
            runCatching { TodayNotification.update(appContext, list, settings.todayNotification) }
        }
    }

    fun saveNote(id: String?, draft: NoteDraft) {
        val hasText = draft.title.isNotBlank() || draft.content.isNotBlank() ||
            draft.subtasks.any { it.text.isNotBlank() }
        if (!hasText) return
        val now = System.currentTimeMillis()
        val existing = id?.let { noteId -> notes.firstOrNull { it.id == noteId } }
        existing?.attachments?.filter { old -> draft.attachments.none { it.fileName == old.fileName } }
            ?.let { removed -> Attachments.delete(appContext, removed) }
        val note = if (existing != null) {
            existing.copy(
                title = draft.title.trim(),
                content = draft.content,
                dueAt = draft.dueAt,
                allDay = draft.allDay,
                priority = draft.priority,
                repeat = draft.repeat,
                repeatEndAt = draft.repeatEndAt,
                remind = draft.remind,
                rollover = draft.rollover,
                subtasks = draft.subtasks,
                category = draft.category,
                tags = draft.tags,
                attachments = draft.attachments,
                locked = draft.locked,
                updatedAt = now,
            )
        } else {
            Note(
                id = UUID.randomUUID().toString(),
                title = draft.title.trim(),
                content = draft.content,
                dueAt = draft.dueAt,
                allDay = draft.allDay,
                priority = draft.priority,
                repeat = draft.repeat,
                repeatEndAt = draft.repeatEndAt,
                remind = draft.remind,
                rollover = draft.rollover,
                subtasks = draft.subtasks,
                category = draft.category,
                tags = draft.tags,
                attachments = draft.attachments,
                locked = draft.locked,
                createdAt = now,
                updatedAt = now,
            )
        }
        val updated = notes.toMutableList()
        val index = updated.indexOfFirst { it.id == note.id }
        if (index >= 0) updated[index] = note else updated.add(note)
        persist(updated)
    }

    fun setCompleted(id: String, completed: Boolean) {
        val now = System.currentTimeMillis()
        val updated = if (completed) notes.completeNote(id, now) else notes.uncompleteNote(id, now)
        persist(updated)
    }

    fun deleteNote(id: String) {
        notes.firstOrNull { it.id == id }?.let { Attachments.delete(appContext, it.attachments) }
        persist(notes.filterNot { it.id == id })
    }

    fun quickAdd(text: String): Note {
        val parsed = SmartParser.parse(text)
        val now = System.currentTimeMillis()
        val note = Note(
            id = UUID.randomUUID().toString(),
            title = parsed.title.ifBlank { "无标题" },
            content = "",
            dueAt = parsed.dueAt,
            priority = parsed.priority,
            createdAt = now,
            updatedAt = now,
        )
        persist(notes + note)
        return note
    }

    fun batchComplete(ids: Set<String>, completed: Boolean) {
        val now = System.currentTimeMillis()
        var updated = notes
        if (completed) {
            ids.forEach { id -> updated = updated.completeNote(id, now) }
        } else {
            ids.forEach { id -> updated = updated.uncompleteNote(id, now) }
        }
        persist(updated)
    }

    fun batchDelete(ids: Set<String>) {
        notes.filter { ids.contains(it.id) }.forEach { Attachments.delete(appContext, it.attachments) }
        persist(notes.filterNot { ids.contains(it.id) })
    }

    fun batchSetDue(ids: Set<String>, dueAt: Long) {
        val now = System.currentTimeMillis()
        persist(notes.map { if (ids.contains(it.id)) it.copy(dueAt = dueAt, updatedAt = now) else it })
    }

    fun batchSetPriority(ids: Set<String>, priority: Priority) {
        val now = System.currentTimeMillis()
        persist(notes.map { if (ids.contains(it.id)) it.copy(priority = priority, updatedAt = now) else it })
    }

    MemoTheme(
        darkMode = settings.darkMode,
        palette = settings.palette,
        fontScale = settings.fontScale,
    ) {
        val rootTarget = if (showEditor) {
            RootScreen(
                page = page.name,
                isEditor = true,
                editorId = editing?.id ?: "new",
                editingNote = editing,
            )
        } else {
            RootScreen(page = page.name, transition = pageTransition)
        }

        AnimatedContent(
            targetState = rootTarget,
            transitionSpec = {
                val fromEditor = initialState.isEditor
                val toEditor = targetState.isEditor
                if (fromEditor || toEditor) {
                    (fadeIn(tween(190, easing = FastOutSlowInEasing)) +
                        slideInVertically(tween(220, easing = FastOutSlowInEasing)) { it / 30 }) togetherWith
                        fadeOut(tween(140))
                } else if (targetState.transition == "SLIDE_FORWARD") {
                    (fadeIn(tween(190, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { it / 3 }) togetherWith
                        fadeOut(tween(140))
                } else if (targetState.transition == "SLIDE_BACK") {
                    (fadeIn(tween(190, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { -it / 3 }) togetherWith
                        fadeOut(tween(140))
                } else {
                    fadeIn(tween(150, easing = FastOutSlowInEasing)) togetherWith
                        fadeOut(tween(120))
                }
            },
            modifier = Modifier.fillMaxSize(),
            label = "root",
        ) { target ->
            if (target.isEditor) {
                val noteId = if (target.editorId == "new") null else target.editorId
                key(target.editorId ?: "new") {
                    EditorScreen(
                        initial = target.editingNote,
                        hasPin = hasPin,
                        onBack = {
                            showEditor = false
                            editing = null
                        },
                        onSave = { draft ->
                            saveNote(noteId, draft)
                            showEditor = false
                            editing = null
                        },
                        onDelete = { id ->
                            deleteNote(id)
                            showEditor = false
                            editing = null
                        },
                        onToggleCompleted = { id, completed ->
                            setCompleted(id, completed)
                            showEditor = false
                            editing = null
                        },
                    )
                }
            } else {
                when (MemoPage.valueOf(target.page)) {
                    MemoPage.SETTINGS -> SettingsScreen(
                        settings = settings,
                        hasPin = hasPin,
                        onSettingsChange = { newSettings ->
                            settings = newSettings
                            SettingsStore.save(appContext, newSettings)
                            TodayNotification.update(appContext, notes, newSettings.todayNotification)
                            MemoWidgetProvider.updateAll(appContext)
                            CountdownWidgetProvider.updateAll(appContext)
                        },
                        onBack = { navigatePage(MemoPage.HOME, "NONE") },
                        onSwipeRight = { navigatePage(MemoPage.STATS, "SLIDE_BACK") },
                        onRequestNotificationPermission = { ensureNotificationPermission() },
                        onExport = {
                            val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
                            exportLauncher.launch("轻记备份_$stamp.json")
                        },
                        onImport = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                        onSetPin = { pin ->
                            SecurityStore.setPin(appContext, pin)
                            hasPin = true
                            Toast.makeText(context, "私密密码已保存", Toast.LENGTH_SHORT).show()
                        },
                        onClearPin = {
                            SecurityStore.clear(appContext)
                            hasPin = false
                            privateUnlocked = false
                            val unlocked = notes.map { if (it.locked) it.copy(locked = false) else it }
                            if (unlocked != notes) persist(unlocked) else notes = unlocked
                            Toast.makeText(context, "私密密码已关闭", Toast.LENGTH_SHORT).show()
                        },
                        onOpenGuide = {
                            guideIsFirstLaunch = false
                            showGuide = true
                        },
                        onCheckUpdate = { checkForUpdate(manual = true) },
                        checkingUpdate = checkingUpdate,
                        currentVersion = UpdateChecker.currentVersionName(appContext),
                        bottomBar = {
                            MemoBottomBar(
                                active = MemoPage.SETTINGS,
                                onNavigate = { navigatePage(it, "NONE") },
                                onNew = {
                                    showNewEntryChooser = true
                                },
                            )
                        },
                    )
                    MemoPage.STATS -> StatsScreen(
                        notes = notes,
                        onBack = { navigatePage(MemoPage.HOME, "NONE") },
                        onSwipeLeft = { navigatePage(MemoPage.SETTINGS, "SLIDE_FORWARD") },
                        onSwipeRight = { navigatePage(MemoPage.HOME, "SLIDE_BACK") },
                        bottomBar = {
                            MemoBottomBar(
                                active = MemoPage.STATS,
                                onNavigate = { navigatePage(it, "NONE") },
                                onNew = {
                                    showNewEntryChooser = true
                                },
                            )
                        },
                    )
                    MemoPage.HOME -> ListScreen(
                        notes = notes,
                        loaded = loaded,
                        query = query,
                        selectedDay = selectedDay,
                        hasPin = hasPin,
                        privateUnlocked = privateUnlocked,
                        onPrivateUnlockedChange = { privateUnlocked = it },
                        onQueryChange = { query = it },
                        onSelectDay = { selectedDay = it },
                        onOpen = { note ->
                            if (note.locked && !privateUnlocked) {
                                pendingLockedNote = note
                            } else {
                                editing = note
                                showEditor = true
                            }
                        },
                        onToggleCompleted = { note, completed -> setCompleted(note.id, completed) },
                        onDelete = { note -> deleteNote(note.id) },
                        onSwipeLeft = { navigatePage(MemoPage.STATS, "SLIDE_FORWARD") },
                        onQuickAdd = { text -> quickAdd(text) },
                        onEditNote = { note ->
                            editing = note
                            showEditor = true
                        },
                        onBatchComplete = { ids, completed -> batchComplete(ids, completed) },
                        onBatchDelete = { ids -> batchDelete(ids) },
                        onBatchSetDue = { ids, dueAt -> batchSetDue(ids, dueAt) },
                        onBatchSetPriority = { ids, p -> batchSetPriority(ids, p) },
                        bottomBar = {
                            MemoBottomBar(
                                active = MemoPage.HOME,
                                onNavigate = { navigatePage(it, "NONE") },
                                onNew = {
                                    showNewEntryChooser = true
                                },
                            )
                        },
                    )
                }
            }
        }

        if (showGuide) {
            QuickGuideDialog(
                isFirstLaunch = guideIsFirstLaunch,
                onDismiss = {
                    showGuide = false
                    GuideStore.markSeen(appContext)
                    if (pendingUpdate != null) showUpdateDialog = true
                },
            )
        }

        if (showUpdateDialog) {
            pendingUpdate?.let { info ->
                UpdateDialog(
                    info = info,
                    currentVersion = UpdateChecker.currentVersionName(appContext),
                    state = updateDownloadState,
                    onDismiss = { showUpdateDialog = false },
                    onUpdate = {
                        if (info.apkUrl != null) {
                            startUpdateDownload(info)
                        } else {
                            val releaseUrl = info.releaseUrl
                            if (releaseUrl != null) {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(releaseUrl)))
                                }.onFailure {
                                    Toast.makeText(context, "无法打开发布页面", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                Toast.makeText(context, "这个版本没有可下载的安装包", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onInstall = {
                        val ready = updateDownloadState as? UpdateDownloadState.Ready
                        if (ready != null) openReadyInstaller(ready.file)
                    },
                )
            }
        }

        pendingLockedNote?.let { target ->
            PinVerifyDialog(
                title = "查看私密备忘录",
                onDismiss = { pendingLockedNote = null },
                onVerified = {
                    pendingLockedNote = null
                    privateUnlocked = true
                    editing = target
                    showEditor = true
                },
            )
        }

        pendingImport?.let { imported ->
            AlertDialog(
                onDismissRequest = { pendingImport = null },
                containerColor = LocalAppleColors.current.card,
                title = { Text("导入备份", color = LocalAppleColors.current.text) },
                text = {
                    Text(
                        "备份中有 ${imported.size} 条备忘录。选择“合并”会保留现有数据并追加；选择“覆盖”会用备份替换现有数据。",
                        color = LocalAppleColors.current.secondaryText,
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        pendingImport = null
                        val existingIds = notes.map { it.id }.toSet()
                        val merged = imported.map {
                            if (existingIds.contains(it.id)) it.copy(id = UUID.randomUUID().toString()) else it
                        }
                        persist(notes + merged)
                        Toast.makeText(context, "已合并导入 ${imported.size} 条", Toast.LENGTH_SHORT).show()
                    }) {
                        Text("合并", color = LocalAppleColors.current.accent)
                    }
                },
                dismissButton = {
                    Row {
                        TextButton(onClick = {
                            pendingImport = null
                            notes.forEach { Attachments.delete(appContext, it.attachments) }
                            persist(imported)
                            Toast.makeText(context, "已覆盖导入 ${imported.size} 条", Toast.LENGTH_SHORT).show()
                        }) {
                            Text("覆盖", color = LocalAppleColors.current.red)
                        }
                        TextButton(onClick = { pendingImport = null }) {
                            Text("取消", color = LocalAppleColors.current.secondaryText)
                        }
                    }
                },
            )
        }

        if (showNewEntryChooser) {
            val colors = LocalAppleColors.current
            AlertDialog(
                onDismissRequest = { showNewEntryChooser = false },
                containerColor = colors.card,
                title = { Text("新建", color = colors.text, fontWeight = FontWeight.SemiBold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NewEntryOption(
                            title = "新建备忘录",
                            subtitle = "写一条带时间、优先级或重复计划的备忘录",
                            icon = { Icon(Icons.Default.List, contentDescription = null, tint = colors.accent) },
                            onClick = {
                                showNewEntryChooser = false
                                editing = null
                                showEditor = true
                            },
                        )
                        NewEntryOption(
                            title = "添加倒计时",
                            subtitle = "记录倒数日，并同步到桌面倒计时小组件",
                            icon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = colors.accent) },
                            onClick = {
                                showNewEntryChooser = false
                                context.startActivity(
                                    Intent(context, CountdownConfigActivity::class.java)
                                        .setAction(CountdownConfigActivity.ACTION_EDIT_SHARED)
                                )
                            },
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showNewEntryChooser = false }) {
                        Text("取消", color = colors.secondaryText)
                    }
                },
            )
        }
    }
}

@Composable
private fun NewEntryOption(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    val colors = LocalAppleColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.background)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(colors.accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) { icon() }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = colors.secondaryText, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ListScreen(
    notes: List<Note>,
    loaded: Boolean,
    query: String,
    selectedDay: Long?,
    hasPin: Boolean,
    privateUnlocked: Boolean,
    onPrivateUnlockedChange: (Boolean) -> Unit,
    onQueryChange: (String) -> Unit,
    onSelectDay: (Long?) -> Unit,
    onOpen: (Note) -> Unit,
    onToggleCompleted: (Note, Boolean) -> Unit,
    onDelete: (Note) -> Unit,
    onSwipeLeft: () -> Unit,
    onQuickAdd: (String) -> Note?,
    onEditNote: (Note) -> Unit,
    onBatchComplete: (Set<String>, Boolean) -> Unit,
    onBatchDelete: (Set<String>) -> Unit,
    onBatchSetDue: (Set<String>, Long) -> Unit,
    onBatchSetPriority: (Set<String>, Priority) -> Unit,
    bottomBar: @Composable () -> Unit = {},
) {
    val context = LocalContext.current
    val colors = LocalAppleColors.current
    var noteToDelete by remember { mutableStateOf<Note?>(null) }
    var filterCategory by remember { mutableStateOf<String?>(null) }
    var selectedTag by remember { mutableStateOf<String?>(null) }
    var quickText by remember { mutableStateOf("") }
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showBatchDelete by remember { mutableStateOf(false) }
    var showBatchDate by remember { mutableStateOf(false) }
    var showBatchPriority by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pendingPrivateAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showMonthCalendar by remember { mutableStateOf(false) }
    var showAllDates by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    var monthCal by remember { mutableStateOf(Calendar.getInstance()) }
    val today = startOfDay(System.currentTimeMillis())
    val displayedDay = selectedDay ?: today
    val filterDay = if (showAllDates) null else displayedDay
    val stripDays = remember(today) { buildDateStrip(today) }
    val stripState = rememberLazyListState(initialFirstVisibleItemIndex = DATE_STRIP_RADIUS - 3)
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val swipeThreshold = with(density) { 72.dp.toPx() }

    LaunchedEffect(selectedDay) {
        val index = selectedDay?.let { day -> stripDays.indexOf(day) } ?: -1
        if (index >= 0) {
            stripState.animateScrollToItem((index - 3).coerceAtLeast(0))
        }
    }

    val tagPool = remember(notes, filterCategory, privateUnlocked) {
        val base = if (filterCategory == "PRIVATE") {
            if (privateUnlocked) notes.filter { it.locked } else emptyList()
        } else {
            notes.filter { !it.locked }
        }
        base.flatMap { it.tags }.filter { it.isNotBlank() }.distinct().sorted()
    }

    val filtered = remember(notes, query, filterDay, filterCategory, selectedTag, privateUnlocked) {
        val q = query.trim()
        notes.filter { note ->
            val visible = if (filterCategory == "PRIVATE") {
                privateUnlocked && note.locked
            } else {
                !note.locked && (filterCategory == null || note.category == filterCategory)
            }
            val matchesQuery = q.isBlank() ||
                note.title.contains(q, ignoreCase = true) ||
                note.content.contains(q, ignoreCase = true) ||
                note.tags.any { it.contains(q, ignoreCase = true) } ||
                note.subtasks.any { it.text.contains(q, ignoreCase = true) }
            val matchesTag = selectedTag == null || note.tags.contains(selectedTag)
            val matchesDay = filterDay == null ||
                startOfDay(note.dueAt) == filterDay ||
                (note.completed && note.completedAt?.let { startOfDay(it) == filterDay } == true)
            visible && matchesQuery && matchesTag && matchesDay
        }
    }
    val noteDates = remember(notes) {
        notes.filter { !it.locked }.flatMap { note ->
            buildList {
                add(startOfDay(note.dueAt))
                note.completedAt?.let { add(startOfDay(it)) }
            }
        }.toSet()
    }
    val active = remember(filtered) { filtered.filter { !it.completed }.sortedForDisplay() }
    val done = remember(filtered) {
        filtered.filter { it.completed }
            .sortedByDescending { it.completedAt ?: it.updatedAt }
    }
    val selectionMode = selectedIds.isNotEmpty()
    val selectedNotes = notes.filter { selectedIds.contains(it.id) }
    val allSelectedDone = selectedNotes.isNotEmpty() && selectedNotes.all { it.completed }
    val lockedCount = notes.count { it.locked }

    BackHandler(enabled = selectionMode) { selectedIds = emptySet() }

    if (showPinDialog) {
        PinVerifyDialog(
            title = "查看私密分组",
            onDismiss = {
                showPinDialog = false
                pendingPrivateAction = null
            },
            onVerified = {
                showPinDialog = false
                onPrivateUnlockedChange(true)
                pendingPrivateAction?.invoke()
                pendingPrivateAction = null
            },
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = colors.background,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 92.dp),
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = colors.card,
                        contentColor = colors.text,
                        actionColor = colors.accent,
                        dismissActionContentColor = colors.secondaryText,
                    )
                }
            },
            topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    titleContentColor = colors.text,
                    actionIconContentColor = colors.accent,
                ),
                title = {
                    if (selectionMode) {
                        Column {
                            Text("已选 ${selectedIds.size} 项", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("点击卡片继续选择", fontSize = 12.sp, color = colors.secondaryText)
                        }
                    } else {
                        Column {
                Text("轻记", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (showAllDates) {
                                    "全部备忘录"
                                } else if ((selectedDay ?: today) == today) {
                                    "今天 · ${formatDayTitle(today)}"
                                } else {
                                    formatDayTitle(selectedDay ?: today)
                                },
                                fontSize = 12.sp,
                                color = colors.secondaryText,
                            )
                        }
                    }
                },
                actions = {
                    if (selectionMode) {
                        TextButton(onClick = {
                            selectedIds = (active + done).map { it.id }.toSet()
                        }) {
                            Text("全选", color = colors.accent, fontSize = 14.sp)
                        }
                        TextButton(onClick = { selectedIds = emptySet() }) {
                            Text("取消", color = colors.accent, fontSize = 14.sp)
                        }
                    } else {
                        TextButton(onClick = { showAllDates = !showAllDates }) {
                            Text(
                                if (showAllDates) "按日期" else "显示全部",
                                color = colors.accent,
                                fontSize = 14.sp,
                            )
                        }
                    }
                },
            )
            },
        ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .pointerInput(Unit) {
                    var total = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { total = 0f },
                        onDragCancel = { total = 0f },
                        onDragEnd = {
                            if (total <= -swipeThreshold) onSwipeLeft()
                            total = 0f
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            total += dragAmount
                        },
                    )
                },
        ) {
            if (!selectionMode) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    placeholder = { Text("搜索备忘录", color = colors.secondaryText) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = colors.secondaryText)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.searchFill,
                        unfocusedContainerColor = colors.searchFill,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        cursorColor = colors.accent,
                        focusedTextColor = colors.text,
                        unfocusedTextColor = colors.text,
                        focusedPlaceholderColor = colors.secondaryText,
                        unfocusedPlaceholderColor = colors.secondaryText,
                    ),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = quickText,
                        onValueChange = { quickText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text("快速添加：明天下午3点交作业 紧急", color = colors.secondaryText, fontSize = 13.sp)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = appleFieldColors(colors),
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                    )
                    TextButton(onClick = {
                        val input = quickText.trim()
                        if (input.isNotBlank()) {
                            val added = onQuickAdd(input)
                            quickText = ""
                            if (added != null) {
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val result = snackbarHostState.showSnackbar(
                                        message = "已添加：${added.title} · ${formatDueDateTime(added.dueAt)}",
                                        actionLabel = "修改",
                                        withDismissAction = true,
                                        duration = SnackbarDuration.Long,
                                    )
                                    if (result == SnackbarResult.ActionPerformed) onEditNote(added)
                                }
                            }
                        }
                    }) {
                        Text("添加", color = colors.accent, fontSize = 14.sp)
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val filters = buildList {
                        add("ALL" to "全部")
                        addAll(CATEGORY_OPTIONS)
                        add("PRIVATE" to "私密${if (lockedCount > 0) " $lockedCount" else ""}")
                    }
                    filters.forEach { (key, label) ->
                        val selected = if (key == "ALL") filterCategory == null else filterCategory == key
                        val chipColor = when (key) {
                            "WORK" -> categoryColor("WORK", colors)
                            "STUDY" -> categoryColor("STUDY", colors)
                            "LIFE" -> categoryColor("LIFE", colors)
                            "OTHER" -> categoryColor("OTHER", colors)
                            "PRIVATE" -> colors.text
                            else -> colors.accent
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) chipColor else colors.chipFill)
                                .clickable {
                                    if (key == "PRIVATE") {
                                        if (privateUnlocked) {
                                            filterCategory = "PRIVATE"
                                        } else if (!hasPin) {
                                            Toast.makeText(context, "请先在设置中设置私密密码", Toast.LENGTH_SHORT).show()
                                        } else {
                                            pendingPrivateAction = { filterCategory = "PRIVATE" }
                                            showPinDialog = true
                                        }
                                    } else {
                                        onPrivateUnlockedChange(false)
                                        filterCategory = if (key == "ALL") null else key
                                        selectedTag = null
                                    }
                                }
                                .padding(horizontal = 11.dp, vertical = 6.dp),
                        ) {
                            Text(
                                label,
                                color = if (selected) Color.White else colors.text,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        }
                    }
                }
                if (tagPool.isNotEmpty() && filterCategory != "PRIVATE") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        tagPool.forEach { tag ->
                            val selected = selectedTag == tag
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) colors.accent.copy(alpha = 0.18f) else Color.Transparent)
                                    .border(
                                        1.dp,
                                        if (selected) colors.accent else colors.separator,
                                        RoundedCornerShape(14.dp),
                                    )
                                    .clickable { selectedTag = if (selected) null else tag }
                                    .padding(horizontal = 9.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    "#$tag",
                                    color = if (selected) colors.accent else colors.secondaryText,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = when {
                            showAllDates -> "全部备忘录"
                            selectedDay != null && selectedDay != today ->
                                "${formatFullDate(selectedDay)} ${weekdayLabel(selectedDay)}"
                            else -> "今天 · ${formatDayTitle(today)}"
                        },
                        color = colors.text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.weight(1f))
                    TextButton(
                        onClick = {
                            if (!showMonthCalendar) {
                                monthCal = Calendar.getInstance().apply {
                                    timeInMillis = selectedDay ?: today
                                    set(Calendar.DAY_OF_MONTH, 1)
                                    set(Calendar.HOUR_OF_DAY, 12)
                                    set(Calendar.MINUTE, 0)
                                    set(Calendar.SECOND, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }
                            }
                            showMonthCalendar = !showMonthCalendar
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    ) {
                        Text(if (showMonthCalendar) "收起月历" else "月历", color = colors.accent, fontSize = 13.sp)
                    }
                    TextButton(
                        onClick = {
                            showAllDates = false
                            onSelectDay(null)
                            showMonthCalendar = false
                            scope.launch {
                                stripState.animateScrollToItem((DATE_STRIP_RADIUS - 3).coerceAtLeast(0))
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    ) {
                        Text("回到今天", color = colors.accent, fontSize = 13.sp)
                    }
                }
                AnimatedVisibility(
                    visible = showMonthCalendar,
                    enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                    exit = fadeOut(tween(140)) + shrinkVertically(tween(180)),
                ) {
                    val firstOffset = monthCal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
                    val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
                    val cellCount = ((firstOffset + daysInMonth + 6) / 7) * 7
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.card)
                            .padding(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "‹",
                                color = colors.accent,
                                fontSize = 24.sp,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        monthCal = (monthCal.clone() as Calendar).apply {
                                            add(Calendar.MONTH, -1)
                                        }
                                    }
                                    .padding(horizontal = 12.dp),
                            )
                            Text(
                                formatCalendarMonth(monthCal),
                                modifier = Modifier.weight(1f),
                                color = colors.text,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            )
                            Text(
                                "›",
                                color = colors.accent,
                                fontSize = 24.sp,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        monthCal = (monthCal.clone() as Calendar).apply {
                                            add(Calendar.MONTH, 1)
                                        }
                                    }
                                    .padding(horizontal = 12.dp),
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("日", "一", "二", "三", "四", "五", "六").forEach { label ->
                                Text(
                                    label,
                                    modifier = Modifier.weight(1f),
                                    color = colors.secondaryText,
                                    fontSize = 12.sp,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        for (rowIndex in 0 until cellCount / 7) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                for (col in 0 until 7) {
                                    val cellIndex = rowIndex * 7 + col
                                    val dayNumber = cellIndex - firstOffset + 1
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (dayNumber in 1..daysInMonth) {
                                            val dayStart = startOfDay(
                                                (monthCal.clone() as Calendar).apply {
                                                    set(Calendar.DAY_OF_MONTH, dayNumber)
                                                }.timeInMillis
                                            )
                                            val isSelected = !showAllDates && displayedDay == dayStart
                                            val isTodayCell = dayStart == today
                                            val hasNote = noteDates.contains(dayStart)
                                            Column(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            isSelected -> colors.accent
                                                            isTodayCell -> colors.chipFill
                                                            else -> Color.Transparent
                                                        }
                                                    )
                                                    .clickable {
                                                        onSelectDay(dayStart)
                                                        showAllDates = false
                                                        showMonthCalendar = false
                                                    },
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center,
                                            ) {
                                                Text(
                                                    dayNumber.toString(),
                                                    color = if (isSelected) Color.White else colors.text,
                                                    fontSize = 13.sp,
                                                    fontWeight = if (isTodayCell) FontWeight.Bold else FontWeight.Normal,
                                                )
                                                if (hasNote) {
                                                    Box(
                                                        modifier = Modifier
                                                            .padding(top = 1.dp)
                                                            .size(3.dp)
                                                            .clip(CircleShape)
                                                            .background(if (isSelected) Color.White else colors.accent),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                LazyRow(
                    state = stripState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    itemsIndexed(stripDays) { _, day ->
                        val selected = !showAllDates && displayedDay == day
                        Column(
                            modifier = Modifier
                                .width(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) colors.accent else Color.Transparent)
                                .clickable {
                                    val viewingThatDay = selected
                                    showAllDates = false
                                    onSelectDay(if (viewingThatDay) null else day)
                                }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                if (day == today) "今天" else weekdayLabel(day),
                                fontSize = 11.sp,
                                color = if (selected) Color.White else colors.secondaryText,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                monthDayLabel(day),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) Color.White else colors.text,
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    TextButton(onClick = {
                        onBatchComplete(selectedIds, !allSelectedDone)
                        selectedIds = emptySet()
                    }) {
                        Text(if (allSelectedDone) "恢复未完成" else "标记完成", color = colors.green, fontSize = 13.sp)
                    }
                    TextButton(onClick = { showBatchDelete = true }) {
                        Text("删除", color = colors.red, fontSize = 13.sp)
                    }
                    TextButton(onClick = { showBatchDate = true }) {
                        Text("改日期", color = colors.accent, fontSize = 13.sp)
                    }
                    TextButton(onClick = { showBatchPriority = true }) {
                        Text("改优先级", color = colors.accent, fontSize = 13.sp)
                    }
                }
            }
            when {
                !loaded -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = colors.accent)
                }

                active.isEmpty() && done.isEmpty() -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = when {
                            filterCategory == "PRIVATE" && !privateUnlocked -> "私密分组已锁定"
                            query.isNotBlank() -> "没有找到相关备忘录"
                            filterCategory != null -> if (showAllDates) {
                                "这个分类下还没有备忘录"
                            } else {
                                "这个分类下所选日期还没有备忘录"
                            }
                            showAllDates -> "还没有备忘录\n点右下角 + 新建第一条吧"
                            selectedDay == null -> "今天还没有安排\n点右下角 + 新建一条，或查看全部"
                            else -> "这一天还没有安排\n点右下角 + 新建一条吧"
                        },
                        color = colors.secondaryText,
                        fontSize = 15.sp,
                    )
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 6.dp,
                        bottom = 104.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (active.isNotEmpty()) {
                        item(key = "section_active") {
                            SectionHeader("未完成", active.size)
                        }
                        items(active, key = { it.id }) { note ->
                            SwipeableNoteCard(
                                note = note,
                                selected = selectedIds.contains(note.id),
                                selectionMode = selectionMode,
                                onClick = {
                                    if (selectionMode) {
                                        selectedIds = if (selectedIds.contains(note.id)) {
                                            selectedIds - note.id
                                        } else {
                                            selectedIds + note.id
                                        }
                                    } else onOpen(note)
                                },
                                onLongClick = {
                                    if (selectionMode) {
                                        selectedIds = if (selectedIds.contains(note.id)) {
                                            selectedIds - note.id
                                        } else {
                                            selectedIds + note.id
                                        }
                                    } else {
                                        selectedIds = selectedIds + note.id
                                    }
                                },
                                onToggleCompleted = { onToggleCompleted(note, true) },
                                onDeleteClick = { noteToDelete = note },
                            )
                        }
                    }
                    if (done.isNotEmpty()) {
                        item(key = "section_done") {
                            SectionHeader("已完成", done.size)
                        }
                        items(done, key = { it.id }) { note ->
                            SwipeableNoteCard(
                                note = note,
                                selected = selectedIds.contains(note.id),
                                selectionMode = selectionMode,
                                onClick = {
                                    if (selectionMode) {
                                        selectedIds = if (selectedIds.contains(note.id)) {
                                            selectedIds - note.id
                                        } else {
                                            selectedIds + note.id
                                        }
                                    } else onOpen(note)
                                },
                                onLongClick = {
                                    if (selectionMode) {
                                        selectedIds = if (selectedIds.contains(note.id)) {
                                            selectedIds - note.id
                                        } else {
                                            selectedIds + note.id
                                        }
                                    } else {
                                        selectedIds = selectedIds + note.id
                                    }
                                },
                                onToggleCompleted = { onToggleCompleted(note, false) },
                                onDeleteClick = { noteToDelete = note },
                            )
                        }
                    }
                }
            }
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

    noteToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { noteToDelete = null },
            title = { Text("删除备忘录") },
            text = { Text("确定要删除「${target.title.ifBlank { "无标题" }}」吗？删除后无法恢复。") },
            confirmButton = {
                TextButton(onClick = {
                    noteToDelete = null
                    onDelete(target)
                }) {
                    Text("删除", color = colors.red)
                }
            },
            dismissButton = {
                TextButton(onClick = { noteToDelete = null }) {
                    Text("取消", color = colors.accent)
                }
            },
            containerColor = colors.card,
            titleContentColor = colors.text,
            textContentColor = colors.secondaryText,
        )
    }

    if (showBatchDelete) {
        AlertDialog(
            onDismissRequest = { showBatchDelete = false },
            containerColor = colors.card,
            title = { Text("批量删除", color = colors.text) },
            text = { Text("确定删除选中的 ${selectedIds.size} 条备忘录吗？删除后无法恢复。", color = colors.secondaryText) },
            confirmButton = {
                TextButton(onClick = {
                    showBatchDelete = false
                    onBatchDelete(selectedIds)
                    selectedIds = emptySet()
                }) {
                    Text("删除", color = colors.red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBatchDelete = false }) {
                    Text("取消", color = colors.accent)
                }
            },
        )
    }

    if (showBatchDate) {
        AlertDialog(
            onDismissRequest = { showBatchDate = false },
            containerColor = colors.card,
            title = { Text("批量修改日期", color = colors.text) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    BatchDateChoice("今天") {
                        showBatchDate = false
                        onBatchSetDue(selectedIds, setDateKeepingTime(System.currentTimeMillis(), 0))
                        selectedIds = emptySet()
                    }
                    BatchDateChoice("明天") {
                        showBatchDate = false
                        onBatchSetDue(selectedIds, setDateKeepingTime(System.currentTimeMillis(), 1))
                        selectedIds = emptySet()
                    }
                    BatchDateChoice("选择其他日期") {
                        showBatchDate = false
                        val cal = Calendar.getInstance()
                        DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                val chosen = Calendar.getInstance().apply {
                                    set(year, month, day, 9, 0, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }.timeInMillis
                                onBatchSetDue(selectedIds, chosen)
                                selectedIds = emptySet()
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH),
                        ).show()
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showBatchDate = false }) {
                    Text("取消", color = colors.secondaryText)
                }
            },
        )
    }

    if (showBatchPriority) {
        AlertDialog(
            onDismissRequest = { showBatchPriority = false },
            containerColor = colors.card,
            title = { Text("批量修改优先级", color = colors.text) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Priority.entries.forEach { p ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    showBatchPriority = false
                                    onBatchSetPriority(selectedIds, p)
                                    selectedIds = emptySet()
                                }
                                .padding(vertical = 9.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(priorityColor(p, colors))
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(p.label, color = colors.text, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showBatchPriority = false }) {
                    Text("取消", color = colors.secondaryText)
                }
            },
        )
    }
}

@Composable
private fun BatchDateChoice(label: String, onClick: () -> Unit) {
    val colors = LocalAppleColors.current
    Text(
        label,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        color = colors.accent,
        fontSize = 14.sp,
    )
}

@Composable
private fun SectionHeader(title: String, count: Int) {
    val colors = LocalAppleColors.current
    Text(
        "$title · $count",
        modifier = Modifier.padding(start = 4.dp, top = 6.dp),
        color = colors.secondaryText,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun SwipeableNoteCard(
    note: Note,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onToggleCompleted: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val colors = LocalAppleColors.current
    val density = LocalDensity.current
    val actionWidth = with(density) { 88.dp.toPx() }
    val offsetX = remember(note.id) { Animatable(0f) }
    val scope = rememberCoroutineScope()

    fun settle() {
        val target = if (offsetX.value < -actionWidth * 0.4f) -actionWidth else 0f
        scope.launch { offsetX.animateTo(target) }
    }

    val dragModifier = if (selectionMode) {
        Modifier
    } else {
        Modifier.pointerInput(note.id) {
            detectHorizontalDragGestures(
                onHorizontalDrag = { change, dragAmount ->
                    change.consume()
                    scope.launch {
                        offsetX.snapTo(
                            (offsetX.value + dragAmount).coerceIn(-actionWidth, 0f)
                        )
                    }
                },
                onDragEnd = { settle() },
                onDragCancel = { settle() },
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
    ) {
        if (!selectionMode) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(colors.red),
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .width(88.dp)
                        .clickable(onClick = onDeleteClick),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "删除",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text("删除", color = Color.White, fontSize = 12.sp)
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .then(dragModifier),
        ) {
            NoteCard(
                note = note,
                selected = selected,
                selectionMode = selectionMode,
                onClick = {
                    if (!selectionMode && offsetX.value < -actionWidth * 0.2f) {
                        scope.launch { offsetX.animateTo(0f) }
                    } else {
                        onClick()
                    }
                },
                onLongClick = onLongClick,
                onToggleCompleted = onToggleCompleted,
            )
        }
    }
}

@Composable
private fun NoteCard(
    note: Note,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onToggleCompleted: () -> Unit,
) {
    val colors = LocalAppleColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) colors.accent.copy(alpha = 0.10f) else colors.card)
            .then(
                if (selected) Modifier.border(2.dp, colors.accent, RoundedCornerShape(16.dp)) else Modifier
            )
            .pointerInput(note.id, selectionMode) {
                detectTapGestures(
                    onTap = { onClick() },
                    onLongPress = { onLongClick() },
                )
            }
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            if (selectionMode) {
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, if (selected) colors.accent else colors.tertiaryText, CircleShape)
                        .background(if (selected) colors.accent else Color.Transparent)
                        .clickable(onClick = onClick),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .border(
                            width = 1.5.dp,
                            color = if (note.completed) colors.accent else colors.tertiaryText,
                            shape = CircleShape,
                        )
                        .background(if (note.completed) colors.accent else Color.Transparent)
                        .clickable(onClick = onToggleCompleted),
                    contentAlignment = Alignment.Center,
                ) {
                    if (note.completed) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "恢复未完成",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(priorityColor(note.priority, colors)),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = note.title.ifBlank { "无标题" },
                        modifier = Modifier.weight(1f),
                        color = colors.text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textDecoration = if (note.completed) TextDecoration.LineThrough else null,
                    )
                    if (note.locked) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = "私密",
                            tint = colors.secondaryText,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = formatDueDateTime(note.dueAt, allDay = note.allDay),
                        color = if (note.remind) colors.accent else colors.secondaryText,
                        fontSize = 12.sp,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = note.priority.label,
                        color = priorityColor(note.priority, colors),
                        fontSize = 11.sp,
                    )
                    if (note.repeat != RepeatType.NONE) {
                        Spacer(Modifier.width(8.dp))
                        Text(note.repeat.label, color = colors.secondaryText, fontSize = 11.sp)
                    }
                    if (note.rollover) {
                        Spacer(Modifier.width(8.dp))
                        Text("顺延", color = colors.secondaryText, fontSize = 11.sp)
                    }
                    if (note.remind) {
                        Spacer(Modifier.width(8.dp))
                        Text("提醒", color = colors.accent, fontSize = 11.sp)
                    }
                    if (note.category != "NONE") {
                        Spacer(Modifier.width(8.dp))
                        Text(categoryLabel(note.category), color = categoryColor(note.category, colors), fontSize = 11.sp)
                    }
                }
                if (note.subtasks.isNotEmpty() || note.attachments.isNotEmpty() || note.tags.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        note.subtaskProgress()?.let { progress ->
                            Text("✓ $progress", color = colors.secondaryText, fontSize = 11.sp)
                            Spacer(Modifier.width(8.dp))
                        }
                        if (note.attachments.isNotEmpty()) {
                            Text("附件 ${note.attachments.size}", color = colors.secondaryText, fontSize = 11.sp)
                            Spacer(Modifier.width(8.dp))
                        }
                        note.tags.forEach { tag ->
                            Text("#$tag", color = colors.secondaryText, fontSize = 11.sp)
                            Spacer(Modifier.width(6.dp))
                        }
                    }
                }
                if (note.content.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = note.content,
                        color = colors.secondaryText,
                        fontSize = 14.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private fun startRecorder(context: Context): Pair<MediaRecorder, String>? {
    val fileName = Attachments.newAudioFileName()
    val file = Attachments.file(context, fileName)
    return runCatching {
        @Suppress("DEPRECATION")
        val recorder = MediaRecorder()
        recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
        recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        recorder.setOutputFile(file.absolutePath)
        recorder.prepare()
        recorder.start()
        recorder to fileName
    }.getOrNull()
}

private fun decodeSampledBitmap(path: String, maxDim: Int = 420): Bitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    var sample = 1
    while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) sample *= 2
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    BitmapFactory.decodeFile(path, opts)
}.getOrNull()

@Composable
private fun EditorScreen(
    initial: Note?,
    hasPin: Boolean,
    onBack: () -> Unit,
    onSave: (NoteDraft) -> Unit,
    onDelete: (String) -> Unit,
    onToggleCompleted: (String, Boolean) -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalAppleColors.current

    var title by remember { mutableStateOf(initial?.title ?: "") }
    var content by remember { mutableStateOf(initial?.content ?: "") }
    var dueMillis by remember { mutableStateOf(initial?.dueAt ?: System.currentTimeMillis()) }
    var allDay by remember { mutableStateOf(initial?.allDay ?: false) }
    var priority by remember { mutableStateOf(initial?.priority ?: Priority.NOT_URGENT_IMPORTANT) }
    var repeat by remember { mutableStateOf(initial?.repeat ?: RepeatType.NONE) }
    var repeatEndAt by remember { mutableStateOf(initial?.repeatEndAt) }
    var remind by remember { mutableStateOf(initial?.remind ?: false) }
    var rollover by remember { mutableStateOf(initial?.rollover ?: false) }
    var subtasks by remember { mutableStateOf(initial?.subtasks ?: emptyList<SubTask>()) }
    var newSubtask by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(initial?.category ?: "NONE") }
    var tags by remember { mutableStateOf(initial?.tags ?: emptyList<String>()) }
    var tagInput by remember { mutableStateOf("") }
    var attachments by remember { mutableStateOf(initial?.attachments ?: emptyList<Attachment>()) }
    var locked by remember { mutableStateOf(initial?.locked ?: false) }
    var smartInput by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var recording by remember { mutableStateOf<MediaRecorder?>(null) }
    var recordingFileName by remember { mutableStateOf<String?>(null) }
    var playingFile by remember { mutableStateOf<String?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var showTimePicker by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(context, "未授予通知权限，提醒不会显示", Toast.LENGTH_SHORT).show()
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val att = Attachments.copyFromUri(context, uri, "image")
            if (att != null) {
                attachments = attachments + att
            } else {
                Toast.makeText(context, "添加图片失败", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val att = Attachments.copyFromUri(context, uri, "audio")
            if (att != null) {
                attachments = attachments + att
            } else {
                Toast.makeText(context, "添加音频失败", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun startRecordingNow() {
        val result = startRecorder(context)
        if (result == null) {
            Toast.makeText(context, "无法开始录音，请检查麦克风权限", Toast.LENGTH_SHORT).show()
        } else {
            recording = result.first
            recordingFileName = result.second
            Toast.makeText(context, "正在录音…", Toast.LENGTH_SHORT).show()
        }
    }

    val audioPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startRecordingNow() else Toast.makeText(context, "未授予录音权限", Toast.LENGTH_SHORT).show()
    }

    fun toggleRecording() {
        val current = recording
        if (current != null) {
            runCatching { current.stop() }
            runCatching { current.release() }
            recording = null
            recordingFileName?.let { fn ->
                attachments = attachments + Attachment(
                    type = "audio",
                    fileName = fn,
                    name = "录音 ${attachments.count { it.type == "audio" } + 1}",
                )
            }
            recordingFileName = null
        } else {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
            if (granted) startRecordingNow() else audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun togglePlay(fileName: String) {
        runCatching { player?.release() }
        player = null
        if (playingFile == fileName) {
            playingFile = null
            return
        }
        val file = Attachments.file(context, fileName)
        val p = runCatching {
            MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                start()
                setOnCompletionListener {
                    playingFile = null
                }
            }
        }.getOrNull()
        if (p != null) {
            player = p
            playingFile = fileName
        } else {
            Toast.makeText(context, "无法播放这段录音", Toast.LENGTH_SHORT).show()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            recording?.let {
                runCatching { it.stop() }
                runCatching { it.release() }
            }
            player?.let { runCatching { it.release() } }
        }
    }

    fun ensureReminderPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!am.canScheduleExactAlarms()) {
                runCatching {
                    context.startActivity(
                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                            .setData(Uri.parse("package:${context.packageName}"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }
        }
    }

    fun pickDate() {
        val cal = Calendar.getInstance().apply { timeInMillis = dueMillis }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                cal.set(Calendar.YEAR, year)
                cal.set(Calendar.MONTH, month)
                cal.set(Calendar.DAY_OF_MONTH, day)
                dueMillis = if (allDay) startOfDay(cal.timeInMillis) else cal.timeInMillis
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH),
        ).show()
    }

    fun pickTime() {
        showTimePicker = true
    }

    fun pickRepeatEnd() {
        val cal = Calendar.getInstance().apply { timeInMillis = repeatEndAt ?: dueMillis }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val chosen = Calendar.getInstance().apply {
                    clear()
                    set(year, month, day, 23, 59, 59)
                    set(Calendar.MILLISECOND, 999)
                }
                repeatEndAt = chosen.timeInMillis
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH),
        ).show()
    }

    fun buildDraft() = NoteDraft(
        title = title,
        content = content,
        dueAt = dueMillis,
        allDay = allDay,
        priority = priority,
        repeat = repeat,
        repeatEndAt = repeatEndAt,
        remind = remind,
        rollover = rollover,
        subtasks = subtasks.filter { it.text.isNotBlank() },
        category = category,
        tags = tags,
        attachments = attachments,
        locked = locked,
    )

    fun changed(): Boolean =
        title != (initial?.title ?: "") ||
            content != (initial?.content ?: "") ||
            (initial != null && dueMillis != initial.dueAt) ||
            allDay != (initial?.allDay ?: false) ||
            priority != (initial?.priority ?: Priority.NOT_URGENT_IMPORTANT) ||
            repeat != (initial?.repeat ?: RepeatType.NONE) ||
            repeatEndAt != initial?.repeatEndAt ||
            remind != (initial?.remind ?: false) ||
            rollover != (initial?.rollover ?: false) ||
            subtasks != (initial?.subtasks ?: emptyList<SubTask>()) ||
            category != (initial?.category ?: "NONE") ||
            tags != (initial?.tags ?: emptyList<String>()) ||
            attachments != (initial?.attachments ?: emptyList<Attachment>()) ||
            locked != (initial?.locked ?: false)

    val canSave = title.isNotBlank() || content.isNotBlank() || subtasks.any { it.text.isNotBlank() }
    val handleBack: () -> Unit = {
        if (changed() && canSave) {
            onSave(buildDraft())
        } else {
            onBack()
        }
    }

    BackHandler(onBack = handleBack)

    if (showTimePicker) {
        val cal = Calendar.getInstance().apply { timeInMillis = dueMillis }
        TimeWheelDialog(
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE),
            onDismiss = { showTimePicker = false },
            onConfirm = { hour, minute ->
                val c = Calendar.getInstance().apply { timeInMillis = dueMillis }
                c.set(Calendar.HOUR_OF_DAY, hour)
                c.set(Calendar.MINUTE, minute)
                c.set(Calendar.SECOND, 0)
                c.set(Calendar.MILLISECOND, 0)
                dueMillis = c.timeInMillis
                showTimePicker = false
            },
        )
    }

    if (showDeleteDialog && initial != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("删除备忘录") },
            text = { Text("确定要删除这条备忘录吗？删除后无法恢复。") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDelete(initial.id)
                }) {
                    Text("删除", color = colors.red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("取消", color = colors.accent)
                }
            },
            containerColor = colors.card,
            titleContentColor = colors.text,
            textContentColor = colors.secondaryText,
        )
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    titleContentColor = colors.text,
                    navigationIconContentColor = colors.accent,
                    actionIconContentColor = colors.red,
                ),
                title = {
                    Text(
                        if (initial == null) "新建备忘录" else "编辑备忘录",
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = handleBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    if (initial != null) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "删除")
                        }
                    }
                    TextButton(
                        onClick = { onSave(buildDraft()) },
                        enabled = canSave,
                    ) {
                        Text(
                            "保存",
                            color = if (canSave) colors.accent else colors.tertiaryText,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
            FieldLabel("智能识别")
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = smartInput,
                    onValueChange = { smartInput = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("例如：明天下午3点交作业 紧急", color = colors.secondaryText, fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = appleFieldColors(colors),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                )
                TextButton(onClick = {
                    if (smartInput.isNotBlank()) {
                        val parsed = SmartParser.parse(smartInput)
                        title = parsed.title
                        dueMillis = parsed.dueAt
                        priority = parsed.priority
                        smartInput = ""
                        Toast.makeText(
                            context,
                            if (parsed.matched) "已识别：计划时间与优先级已填入" else "未识别到时间或优先级",
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                }) {
                    Text("解析", color = colors.accent)
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("标题", color = colors.secondaryText) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = appleFieldColors(colors),
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 110.dp),
                placeholder = { Text("内容（可选）", color = colors.secondaryText) },
                shape = RoundedCornerShape(14.dp),
                colors = appleFieldColors(colors),
            )

            Spacer(Modifier.height(16.dp))
            FieldLabel("子任务")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.card)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                subtasks.forEach { task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, if (task.done) colors.accent else colors.tertiaryText, CircleShape)
                                .background(if (task.done) colors.accent else Color.Transparent)
                                .clickable {
                                    subtasks = subtasks.map { if (it.id == task.id) it.copy(done = !it.done) else it }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (task.done) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            task.text,
                            modifier = Modifier.weight(1f),
                            color = if (task.done) colors.secondaryText else colors.text,
                            fontSize = 14.sp,
                            textDecoration = if (task.done) TextDecoration.LineThrough else null,
                        )
                        Text(
                            "删除",
                            color = colors.red,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { subtasks = subtasks.filterNot { it.id == task.id } }
                                .padding(6.dp),
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newSubtask,
                        onValueChange = { newSubtask = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("添加子任务", color = colors.secondaryText, fontSize = 13.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = appleFieldColors(colors),
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                    )
                    TextButton(onClick = {
                        if (newSubtask.isNotBlank()) {
                            subtasks = subtasks + SubTask(text = newSubtask.trim())
                            newSubtask = ""
                        }
                    }) {
                        Text("添加", color = colors.accent, fontSize = 13.sp)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            FieldLabel("计划时间")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.card)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.DateRange,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(
                        modifier = Modifier
                            .weight(1.2f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = { pickDate() })
                            .padding(vertical = 2.dp),
                    ) {
                        Text("日期", color = colors.secondaryText, fontSize = 11.sp)
                        Text(
                            "${formatFullDate(dueMillis)} ${weekdayLabel(dueMillis)}",
                            color = colors.text,
                            fontSize = 15.sp,
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.8f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = !allDay, onClick = { pickTime() })
                            .padding(vertical = 2.dp),
                    ) {
                        Text("时间", color = colors.secondaryText, fontSize = 11.sp)
                        Text(
                            if (allDay) "全天" else timeLabel(dueMillis),
                            color = if (allDay) colors.accent else colors.text,
                            fontSize = 15.sp,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { dueMillis = setDateKeepingTime(dueMillis, 0) }) {
                        Text("今天", color = colors.accent, fontSize = 12.sp)
                    }
                    TextButton(onClick = { dueMillis = setDateKeepingTime(dueMillis, 1) }) {
                        Text("明天", color = colors.accent, fontSize = 12.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (allDay) colors.accent else colors.chipFill)
                            .clickable {
                                allDay = !allDay
                                if (allDay) {
                                    dueMillis = startOfDay(dueMillis)
                                } else {
                                    val cal = Calendar.getInstance().apply { timeInMillis = dueMillis }
                                    if (cal.get(Calendar.HOUR_OF_DAY) == 0 && cal.get(Calendar.MINUTE) == 0) {
                                        cal.set(Calendar.HOUR_OF_DAY, 9)
                                        cal.set(Calendar.MINUTE, 0)
                                        dueMillis = cal.timeInMillis
                                    }
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Text(
                            "全天",
                            color = if (allDay) Color.White else colors.text,
                            fontSize = 12.sp,
                            fontWeight = if (allDay) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            FieldLabel("优先级")
            Priority.entries.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    row.forEach { p ->
                        val selected = priority == p
                        val color = priorityColor(p, colors)
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) color.copy(alpha = 0.14f) else colors.card)
                                .border(
                                    1.dp,
                                    if (selected) color else Color.Transparent,
                                    RoundedCornerShape(12.dp),
                                )
                                .clickable { priority = p }
                                .padding(horizontal = 10.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(color),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                p.label,
                                color = if (selected) color else colors.text,
                                fontSize = 12.sp,
                                maxLines = 1,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(8.dp))
            FieldLabel("分类")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                (listOf("NONE" to "无分类") + CATEGORY_OPTIONS).forEach { (key, label) ->
                    val selected = category == key
                    val c = if (key == "NONE") colors.accent else categoryColor(key, colors)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) c.copy(alpha = 0.16f) else colors.card)
                            .border(1.dp, if (selected) c else Color.Transparent, RoundedCornerShape(14.dp))
                            .clickable { category = key }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(label, color = if (selected) c else colors.text, fontSize = 12.sp)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            FieldLabel("标签")
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = tagInput,
                    onValueChange = { tagInput = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("输入标签，如 重要、家里", color = colors.secondaryText, fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = appleFieldColors(colors),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                )
                TextButton(onClick = {
                    val t = tagInput.trim().removePrefix("#")
                    if (t.isNotBlank() && tags.none { it.equals(t, ignoreCase = true) }) {
                        tags = tags + t
                    }
                    tagInput = ""
                }) {
                    Text("添加", color = colors.accent, fontSize = 13.sp)
                }
            }
            if (tags.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    tags.forEach { tag ->
                        Text(
                            "#$tag  ×",
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.accent.copy(alpha = 0.12f))
                                .clickable { tags = tags - tag }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            color = colors.accent,
                            fontSize = 12.sp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            FieldLabel("附件")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButtonSmall("添加图片") { imagePicker.launch("image/*") }
                OutlinedButtonSmall(
                    if (recording != null) "停止录音" else "录音"
                ) { toggleRecording() }
                OutlinedButtonSmall("选择音频") { audioPicker.launch("audio/*") }
            }
            attachments.forEach { att ->
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.card)
                        .padding(10.dp),
                ) {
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
                                    .height(150.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop,
                            )
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (att.type == "image") "图片" else "音频",
                            color = colors.accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            att.name.ifBlank { att.fileName },
                            modifier = Modifier.weight(1f),
                            color = colors.text,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (att.type == "audio") {
                            IconButton(onClick = { togglePlay(att.fileName) }) {
                                Icon(
                                    Icons.Default.PlayArrow,
                                    contentDescription = if (playingFile == att.fileName) "停止" else "播放",
                                    tint = colors.accent,
                                )
                            }
                        }
                        TextButton(onClick = {
                            if (playingFile == att.fileName) {
                                runCatching { player?.release() }
                                player = null
                                playingFile = null
                            }
                            Attachments.delete(context, listOf(att))
                            attachments = attachments.filterNot { it.fileName == att.fileName }
                        }) {
                            Text("移除", color = colors.red, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            FieldLabel("重复")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                RepeatType.entries.forEach { r ->
                    val selected = repeat == r
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) colors.accent.copy(alpha = 0.14f) else colors.card)
                            .border(
                                1.dp,
                                if (selected) colors.accent else Color.Transparent,
                                RoundedCornerShape(10.dp),
                            )
                            .clickable { repeat = r }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            r.label,
                            color = if (selected) colors.accent else colors.text,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
            if (repeat != RepeatType.NONE) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.card)
                        .clickable(onClick = { pickRepeatEnd() })
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "重复截止日期",
                        color = colors.secondaryText,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        repeatEndAt?.let { formatFullDate(it) } ?: "选择日期",
                        color = colors.accent,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(6.dp),
                    )
                    if (repeatEndAt != null) {
                        Text(
                            "清除",
                            color = colors.red,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { repeatEndAt = null }
                                .padding(6.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            FieldLabel("选项")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.card)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                SwitchRow(
                    title = "未完成自动顺延",
                    subtitle = "过了计划日期还没完成，会自动出现在今天",
                    checked = rollover,
                    onCheckedChange = { rollover = it },
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(colors.separator),
                )
                SwitchRow(
                    title = "定时通知提醒",
                    subtitle = "到计划时间时推送一条通知",
                    checked = remind,
                    onCheckedChange = { value ->
                        remind = value
                        if (value) ensureReminderPermissions()
                    },
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(colors.separator),
                )
                SwitchRow(
                    title = "设为私密",
                    subtitle = if (hasPin) "仅私密分组可见，需密码查看" else "请先在设置中设置私密密码",
                    checked = locked,
                    enabled = hasPin,
                    onCheckedChange = { locked = it },
                )
            }

            if (initial != null) {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.card)
                        .clickable {
                            onToggleCompleted(initial.id, !initial.completed)
                        }
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (!initial.completed) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = colors.green,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        if (initial.completed) "恢复为未完成" else "标记为已完成",
                        color = if (initial.completed) colors.orange else colors.green,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun OutlinedButtonSmall(label: String, onClick: () -> Unit) {
    val colors = LocalAppleColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colors.card)
            .border(1.dp, colors.separator, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
    ) {
        Text(label, color = colors.accent, fontSize = 13.sp)
    }
}

@Composable
private fun TimeWheelDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
) {
    val colors = LocalAppleColors.current
    var hour by remember { mutableStateOf(initialHour) }
    var minute by remember { mutableStateOf(initialMinute) }
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(colors.card)
                .padding(horizontal = 18.dp, vertical = 16.dp),
        ) {
            Text(
                "选择时间",
                color = colors.text,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                WheelColumn(
                    values = (0..23).toList(),
                    initial = hour,
                    onSelected = { hour = it },
                    modifier = Modifier.weight(1f),
                )
                Text(":", color = colors.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                WheelColumn(
                    values = (0..59).toList(),
                    initial = minute,
                    onSelected = { minute = it },
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDismiss) {
                    Text("取消", color = colors.secondaryText)
                }
                TextButton(onClick = { onConfirm(hour, minute) }) {
                    Text("确定", color = colors.accent)
                }
            }
        }
    }
}

@Composable
private fun WheelColumn(
    values: List<Int>,
    initial: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAppleColors.current
    val itemHeight = 40.dp
    val initialIndex = values.indexOf(initial).coerceAtLeast(0)
    val count = values.size
    val totalItems = count * 1000
    val state = rememberLazyListState(
        initialFirstVisibleItemIndex = 500 * count + initialIndex,
    )
    val itemHeightPx = with(LocalDensity.current) { itemHeight.roundToPx() }
    val selectedIndex by remember(count) {
        derivedStateOf {
            if (count == 0) {
                0
            } else {
                val center = state.firstVisibleItemIndex +
                if (state.firstVisibleItemScrollOffset >= itemHeightPx / 2) 1 else 0
                ((center % count) + count) % count
            }
        }
    }
    val haptic = LocalHapticFeedback.current
    var lastReported by remember { mutableStateOf(initialIndex) }
    LaunchedEffect(selectedIndex) {
        if (selectedIndex != lastReported) {
            lastReported = selectedIndex
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onSelected(values[selectedIndex])
        }
    }
    Box(
        modifier = modifier.height(itemHeight * 5),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.chipFill),
        )
        LazyColumn(
            state = state,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = itemHeight * 2),
            horizontalAlignment = Alignment.CenterHorizontally,
            flingBehavior = rememberSnapFlingBehavior(state),
        ) {
            items(totalItems) { itemIndex ->
                val actualIndex = itemIndex % count
                val value = values[actualIndex]
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    val selected = actualIndex == selectedIndex
                    Text(
                        value.toString().padStart(2, '0'),
                        color = if (selected) colors.accent else colors.secondaryText,
                        fontSize = if (selected) 24.sp else 18.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

@Composable
private fun appleFieldColors(colors: AppleColors) = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = colors.card,
    unfocusedContainerColor = colors.card,
    focusedBorderColor = colors.accent,
    unfocusedBorderColor = colors.separator,
    cursorColor = colors.accent,
    focusedTextColor = colors.text,
    unfocusedTextColor = colors.text,
    focusedPlaceholderColor = colors.secondaryText,
    unfocusedPlaceholderColor = colors.secondaryText,
)

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
        color = LocalAppleColors.current.secondaryText,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = LocalAppleColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = if (enabled) colors.text else colors.secondaryText, fontSize = 15.sp)
            Text(subtitle, color = colors.secondaryText, fontSize = 11.sp)
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.switchTrack,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = colors.tertiaryText,
            ),
        )
    }
}

private const val DATE_STRIP_RADIUS = 365

private fun buildDateStrip(centerDay: Long): List<Long> {
    val result = ArrayList<Long>(DATE_STRIP_RADIUS * 2 + 1)
    val cal = Calendar.getInstance().apply {
        timeInMillis = centerDay
        add(Calendar.DAY_OF_MONTH, -DATE_STRIP_RADIUS)
    }
    for (i in 0 until DATE_STRIP_RADIUS * 2 + 1) {
        result.add(startOfDay(cal.timeInMillis))
        cal.add(Calendar.DAY_OF_MONTH, 1)
    }
    return result
}

private fun dayOfMonth(millis: Long): Int =
    Calendar.getInstance().apply { timeInMillis = millis }.get(Calendar.DAY_OF_MONTH)

private fun monthDayLabel(millis: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = millis }
    return "${cal.get(Calendar.MONTH) + 1}/${cal.get(Calendar.DAY_OF_MONTH)}"
}

private fun weekdayLabel(millis: Long): String {
    val week = Calendar.getInstance().apply { timeInMillis = millis }.get(Calendar.DAY_OF_WEEK)
    return arrayOf("周日", "周一", "周二", "周三", "周四", "周五", "周六")[week - 1]
}

private fun timeLabel(millis: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = millis }
    return String.format(
        java.util.Locale.getDefault(),
        "%02d:%02d",
        cal.get(Calendar.HOUR_OF_DAY),
        cal.get(Calendar.MINUTE),
    )
}

private fun setDateKeepingTime(baseMillis: Long, daysFromToday: Int): Long {
    val base = Calendar.getInstance().apply { timeInMillis = baseMillis }
    val target = Calendar.getInstance().apply {
        timeInMillis = System.currentTimeMillis()
        add(Calendar.DAY_OF_MONTH, daysFromToday)
    }
    target.set(Calendar.HOUR_OF_DAY, base.get(Calendar.HOUR_OF_DAY))
    target.set(Calendar.MINUTE, base.get(Calendar.MINUTE))
    target.set(Calendar.SECOND, base.get(Calendar.SECOND))
    target.set(Calendar.MILLISECOND, base.get(Calendar.MILLISECOND))
    return target.timeInMillis
}

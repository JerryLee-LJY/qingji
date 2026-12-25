package com.example.memo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memo.update.UpdateDownloadState
import com.example.memo.update.UpdateInfo

/** 首次启动自动显示、也可从设置里重看的简明使用说明。 */
@Composable
fun QuickGuideDialog(
    isFirstLaunch: Boolean,
    onDismiss: () -> Unit,
) {
    val colors = LocalAppleColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        title = {
            Text(
                "欢迎使用轻记",
                color = colors.text,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GuideItem(
                    title = "快速记录",
                    body = "首页「快速添加」输入一句话，自动识别日期、时间和优先级，例如“明天下午3点交作业 紧急”。",
                )
                GuideItem(
                    title = "每日待办",
                    body = "主页只看今天的事；支持子任务、分类标签、提醒和重复任务，右上角可查看全部。",
                )
                GuideItem(
                    title = "桌面小组件",
                    body = "长按桌面空白处添加「轻记小组件」查看今日待办，或添加「倒计时小组件」记住重要日子。小组件可上下滑动、完成任务，也能从详情直接编辑。",
                )
                GuideItem(
                    title = "隐私与备份",
                    body = "数据保存在本机；私密分组可设密码，设置里可以导入导出备份。",
                )
                Text(
                    "以后可在「设置 → 使用说明」再次查看。",
                    color = colors.secondaryText,
                    fontSize = 12.sp,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    if (isFirstLaunch) "开始使用" else "知道了",
                    color = colors.accent,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
    )
}

@Composable
private fun GuideItem(title: String, body: String) {
    val colors = LocalAppleColors.current
    Column {
        Text(title, color = colors.text, fontWeight = FontWeight.Medium, fontSize = 14.sp)
        Text(body, color = colors.secondaryText, fontSize = 13.sp, lineHeight = 19.sp)
    }
}

/** 发现新版本时的提示页：展示更新说明，并可直接下载、校验和安装更新包。 */
@Composable
fun UpdateDialog(
    info: UpdateInfo,
    currentVersion: String,
    state: UpdateDownloadState,
    onDismiss: () -> Unit,
    onUpdate: () -> Unit,
    onInstall: () -> Unit,
) {
    val colors = LocalAppleColors.current
    val downloading = state is UpdateDownloadState.Downloading
    AlertDialog(
        onDismissRequest = { if (!downloading) onDismiss() },
        containerColor = colors.card,
        title = {
            Column {
                Text(
                    "发现新版本 ${info.versionName}",
                    color = colors.text,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    "当前版本 $currentVersion",
                    color = colors.secondaryText,
                    fontSize = 12.sp,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    "本次更新内容",
                    color = colors.text,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    info.notes,
                    color = colors.secondaryText,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
                Spacer(Modifier.height(14.dp))
                when (state) {
                    UpdateDownloadState.Idle -> {
                        if (info.apkUrl != null) {
                            Text(
                                "点击“立即更新”后会下载安装包，并打开系统安装界面。",
                                color = colors.tertiaryText,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                            )
                        }
                    }
                    is UpdateDownloadState.Downloading -> {
                        val percent = state.percent
                        if (percent != null) {
                            LinearProgressIndicator(
                                progress = { percent / 100f },
                                color = colors.accent,
                                trackColor = colors.separator,
                            )
                        } else {
                            LinearProgressIndicator(
                                color = colors.accent,
                                trackColor = colors.separator,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (percent != null) "正在下载更新包… $percent%" else "正在下载更新包…",
                            color = colors.secondaryText,
                            fontSize = 12.sp,
                        )
                    }
                    is UpdateDownloadState.Ready -> {
                        Text(
                            "更新包已下载，点击“立即安装”完成更新。",
                            color = colors.accent,
                            fontSize = 12.sp,
                        )
                    }
                    is UpdateDownloadState.Failed -> {
                        Text(
                            "更新失败：${state.message}",
                            color = colors.red,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                        )
                    }
                }
            }
        },
        confirmButton = {
            when (state) {
                is UpdateDownloadState.Downloading -> {
                    TextButton(onClick = {}, enabled = false) {
                        Text(
                            state.percent?.let { "下载中 $it%" } ?: "下载中…",
                            color = colors.tertiaryText,
                        )
                    }
                }
                is UpdateDownloadState.Ready -> {
                    TextButton(onClick = onInstall) {
                        Text("立即安装", color = colors.accent, fontWeight = FontWeight.SemiBold)
                    }
                }
                is UpdateDownloadState.Failed -> {
                    TextButton(onClick = onUpdate) {
                        Text("重试", color = colors.accent, fontWeight = FontWeight.SemiBold)
                    }
                }
                UpdateDownloadState.Idle -> {
                    TextButton(onClick = onUpdate) {
                        Text(
                            if (info.apkUrl == null) "前往发布页" else "立即更新",
                            color = colors.accent,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        },
        dismissButton = {
            if (!downloading) {
                TextButton(onClick = onDismiss) {
                    Text("稍后", color = colors.secondaryText)
                }
            }
        },
    )
}

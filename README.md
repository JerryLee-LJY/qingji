# 轻记

**轻记** 是一款简洁、好用、专注日常计划的 Android 备忘录应用，使用 Kotlin + Jetpack Compose 编写。  
它把「记录、计划、提醒、打卡、桌面小组件」放在一起，所有数据只保存在手机本地，不需要登录账号，也不需要联网。

当前版本：**v1.0**（versionCode 12）  
包名：`com.example.memo`（后续版本会保留此包名以保证数据兼容）  
最低系统：Android 7.0（API 24），目标系统：Android 16（API 36）

---

## 功能特性

### 备忘录与计划
- 标题、内容分开编辑，**可以只写标题不写内容**
- 计划时间支持日期 + 时间，也可以设为 **全天**
- 时间选择器为上下滑动滚轮，支持 23 → 00 无限循环，选中项居中高亮并带轻微震动反馈
- 四级优先级：**紧急且重要 / 紧急但不重要 / 不紧急但重要 / 不紧急且不重要**，列表按优先级排序
- 分类：工作 / 学习 / 生活 / 其他；支持标签
- 子任务清单：每条子任务可勾选，显示 `已完成/总数` 进度
- 重复任务：每天 / 每周 / 每月，可设置**重复截止日期**
- 未完成自动顺延：过了计划日期仍未完成，会自动出现在今天
- 完成 / 取消完成；已完成任务显示删除线
- 左滑删除（带确认）
- 长按卡片进入多选：批量完成、批量删除、批量调整日期和优先级
- 搜索、按日期筛选（同时匹配计划日期和完成日期，可查看历史完成的备忘录）
- 日期条左右滑动查看前后一年；主页内嵌月历，带任务/完成记录圆点
- 主页「回到今天」按钮，一键回到当天
- 快速添加 / 智能识别：例如输入「明天下午3点交作业 紧急」可以解析日期、时间和优先级

### 提醒与通知
- 定时提醒：到计划时间推送通知，支持默认通知提示音和振动
- 今日待办常驻通知：可在设置中开关，通知栏/锁屏显示今天要做的事
- 重启手机后自动恢复提醒
- 通知渠道名称：轻记提醒

### 桌面小组件
- **轻记小组件**：显示未完成备忘录标题、子任务进度
  - 左上角「+」新建、刷新按钮
  - 标题前圆圈完成后标记完成；重复任务完成后自动生成下一期
  - 点击标题弹出详情卡片，显示内容、子任务、分类、标签、图片缩略图和音频播放
  - 点击空白处或返回键关闭详情
  - 支持调整大小，最小可缩到 2×2
- **倒计时小组件**：可配置多个倒计时事件（可预设春节/元旦或自定义名称与日期），显示剩余天数，支持编辑
- 小组件按钮颜色会跟随应用当前主题配色变化

### 隐私
- 私密分组：设置 4 位以上数字密码后才能查看私密备忘录
- 加锁备忘录在普通列表中隐藏，桌面小组件也不会显示
- 密码使用加盐 SHA-256 哈希保存，不保存明文

### 统计与打卡
- 完成率、连续打卡天数、今日完成、本周完成
- 完成趋势：支持 **一个月 / 一年 / 全部** 三种时间范围

### 外观与交互
- 默认紫色主题，支持多套主题配色、浅色/深色/跟随系统、字体大小调节
- 底部悬浮菜单栏：主页 / 统计 / 设置 + 新建，当前页面高亮对应图标
- 手势：主页左滑进入统计、统计页左滑进入设置 / 右滑回主页、设置页右滑进入统计
- 页面切换使用轻量淡入淡出/小幅滑动动画
- 点击底部菜单切换页面使用柔和淡入淡出

### 数据备份
- 数据以 JSON 保存在应用私有目录 `files/notes.json`
- 设置中支持 **导出备份（JSON）** 和 **导入备份**（可选择合并或覆盖）
- 不申请网络权限，不上传任何用户数据

### 应用权限说明
- `POST_NOTIFICATIONS`：定时提醒与今日待办通知
- `SCHEDULE_EXACT_ALARM`：准时提醒
- `RECEIVE_BOOT_COMPLETED`：重启后恢复提醒
- `VIBRATE`：通知与滚轮震动反馈
- `RECORD_AUDIO`：录制语音附件（可拒绝，不影响其他功能）
- 应用**不申请网络权限**

---

## 界面截图

<p align="center">
  <img src="docs/screenshots/home.png" width="210" alt="主页" />
  <img src="docs/screenshots/wheel.png" width="210" alt="时间滚轮" />
  <img src="docs/screenshots/stats.png" width="210" alt="统计与打卡" />
  <img src="docs/screenshots/settings.png" width="210" alt="设置" />
  <img src="docs/screenshots/editor.png" width="210" alt="编辑页" />
</p>

---

## 技术栈

| 项目 | 版本 / 说明 |
| --- | --- |
| 语言 | Kotlin 2.3.20 |
| UI | Jetpack Compose（BOM 2026.03.01）、Material 3 |
| 构建 | Android Gradle Plugin 9.0.1、Gradle 9.1.0 |
| JDK | 17 |
| minSdk / targetSdk / compileSdk | 24 / 36 / 36 |
| 第三方依赖 | 仅使用 AndroidX / Compose / Material 3，无第三方 SDK |

## 项目结构

```text
.
├─ app/
│  ├─ build.gradle.kts
│  └─ src/main/
│     ├─ AndroidManifest.xml
│     ├─ java/com/example/memo/
│     │  ├─ MainActivity.kt
│     │  ├─ Note.kt / NotesStore.kt          # 数据模型与本地 JSON 存储
│     │  ├─ AppSettings.kt                   # 外观/通知设置
│     │  ├─ Security.kt                      # 私密密码
│     │  ├─ SmartParser.kt                   # 快速添加智能解析
│     │  ├─ Attachments.kt                   # 图片/音频附件
│     │  ├─ Format.kt                        # 日期时间格式化
│     │  ├─ reminder/                        # 提醒调度、通知、开机恢复
│     │  ├─ ui/
│     │  │  ├─ MemoApp.kt                    # 主页、编辑页、日历、时间滚轮
│     │  │  ├─ ExtraScreens.kt               # 设置、统计页面、私密弹窗
│     │  │  ├─ MemoBottomBar.kt              # 底部悬浮菜单栏
│     │  │  └─ Theme.kt                      # Apple 风格主题配色
│     │  └─ widget/                          # 备忘录小组件、倒计时小组件
│     └─ res/                                # 布局、图标、字符串
├─ docs/
│  ├─ screenshots/                           # README 使用的界面截图
│  └─ 上传到GitHub-详细步骤.md               # 首次上传 GitHub 的详细教程
├─ gradle/wrapper/                           # Gradle Wrapper
├─ release/轻记-v1.0-debug.apk               # 本地调试版 APK（不提交到 Git，用于 Release 附件）
├─ build.gradle.kts / settings.gradle.kts
├─ gradle.properties
├─ local.properties.example
├─ .gitignore
└─ LICENSE
```

> 说明：`release/轻记-v1.0-debug.apk` 被 `.gitignore` 忽略，不会进入 Git 仓库；上传到 GitHub 后，请在仓库的 **Releases** 页面把它作为附件发布。

---

## 本地构建

### 方式一：Android Studio（推荐）
1. 安装 Android Studio，并确保 SDK 中包含 Android SDK Platform 36、Build-Tools、Platform-Tools。
2. 克隆本项目到本地。
3. 复制 `local.properties.example` 为 `local.properties`，把里面的 `sdk.dir` 改成你的 Android SDK 路径。
4. 用 Android Studio 打开项目，点击 **Sync Gradle**，然后运行或 Build APK。

### 方式二：命令行
需要 JDK 17 和 Android SDK（环境变量 `ANDROID_HOME` 或 `local.properties` 指向 SDK）。

```bash
# Windows
gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

生成的 APK 位于：

```text
app/build/outputs/apk/debug/app-debug.apk
```

> 国内网络如果下载 Gradle 较慢，可以把 `gradle/wrapper/gradle-wrapper.properties` 里的  
> `distributionUrl` 换成 `https\://mirrors.cloud.tencent.com/gradle/gradle-9.1.0-bin.zip`（SHA256 校验值保持不变）。

---

## 安装体验

仓库 **Releases** 页面会提供最新 APK 下载。当前本地打包的调试版是 `release/轻记-v1.0-debug.apk`。

- 调试版 APK 适合自己测试体验，包含调试签名；
- 如果要正式发布，请生成自己的签名 APK，并**不要上传 keystore 文件**。

---

## 发布与更新

首次上传 GitHub 的完整步骤请看：[docs/上传到GitHub-详细步骤.md](docs/上传到GitHub-详细步骤.md)。  
后续每次修改代码后，用 GitHub Desktop 或 Git 命令提交并推送到 `main` 分支即可。

---

## 许可证

本项目基于 [MIT License](LICENSE) 开源。  
你可以自由使用、修改和分享，欢迎提 Issue 或 Star ⭐。

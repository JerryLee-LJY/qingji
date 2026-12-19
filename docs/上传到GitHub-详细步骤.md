# 第一次把「轻记」上传到 GitHub — 详细步骤

这份文档是给第一次使用 GitHub 的人写的，按顺序做就能把项目上传成功。  
**推荐使用「方式 A：GitHub Desktop 图形界面」**，不需要敲命令；后面也附了命令行方式。

---

## 0. 先认识这个文件夹里已经准备好的东西

本文件夹 `github-upload` 就是整理好的、可以直接上传的项目目录：

| 文件 / 文件夹 | 作用 | 是否会被 Git 上传 |
| --- | --- | --- |
| `app/` | Android 应用全部源代码、资源、图标 | ✅ 会 |
| `gradle/`、`gradlew`、`gradlew.bat`、`gradle.properties` | Gradle 构建配置和 Wrapper | ✅ 会 |
| `build.gradle.kts`、`settings.gradle.kts` | 项目构建脚本 | ✅ 会 |
| `README.md` | 项目首页说明（别人打开仓库首先看到的内容） | ✅ 会 |
| `LICENSE` | MIT 开源许可证 | ✅ 会 |
| `.gitignore` | 告诉 Git 哪些文件不要上传 | ✅ 会 |
| `local.properties.example` | Android SDK 路径配置模板 | ✅ 会 |
| `docs/screenshots/` | 5 张应用界面截图，README 里会显示 | ✅ 会 |
| `docs/上传到GitHub-详细步骤.md` | 你正在看的这份教程 | ✅ 会 |
| `release/轻记-v1.0-debug.apk` | 本地打包好的调试版 APK | ❌ 不会（被忽略，用于 GitHub Releases 附件） |
| 原工程里的 `.setup/`、`build/`、`.gradle/`、`local.properties` | 本机工具、下载缓存、构建产物、SDK 路径 | ❌ 已经**没有复制**进来 |

> 重要：**不要**把原工作区里的 `.setup` 文件夹上传（里面有 Android Studio/下载包/截图等，很大且有本机信息）。  
> 这个 `github-upload` 文件夹已经清理过，直接用它是安全的。

---

## 1. 上传前准备

### 1.1 GitHub 账号
1. 打开 <https://github.com>，点击右上角 **Sign up** 注册。
2. 按提示填写用户名、邮箱、密码，并到邮箱里点击验证链接。
3. 记住你的用户名（后面仓库地址会用到），例如 `zhangsan`。

### 1.2 安装 GitHub Desktop（推荐）
- 下载地址：<https://desktop.github.com/>
- 下载后双击安装，然后用 GitHub 账号登录（File → Options → Accounts → Sign in to GitHub.com）。
- 它不需要你学命令，可以完成「提交 Commit」和「推送 Push」。

### 1.3 可选：安装 Git 命令行
- 下载地址：<https://git-scm.com/download/win>
- 安装时一路默认 Next 即可。装完后需要重新打开终端窗口。
- 如果你使用 GitHub Desktop，可以不装 Git 命令行。

### 1.4 上传前检查
把 `github-upload` 文件夹复制到一个你容易找到的位置（比如桌面上），并确认：
- 文件夹里有 `README.md`、`LICENSE`、`.gitignore`、`app/`、`docs/`；
- `local.properties` **不存在**（只有 `local.properties.example`，这是正常的）；
- `release/轻记-v1.0-debug.apk` 存在，但它不会被 Git 提交。

---

## 2. 方式 A：使用 GitHub Desktop 上传（第一次推荐）

### 第 1 步：在 GitHub Desktop 新建本地仓库
1. 打开 GitHub Desktop，点击左上角 **File → New Repository...**。
2. 填写：
   - **Name**：`qingji`（推荐英文小写；也可以用 `light-note`，不要有空格）
   - **Description**：`轻记 - 一款简洁的 Android 备忘录应用`
   - **Local Path**：点击 Choose，选择存放项目的上级文件夹，例如 `D:\Users\35254\Documents` 或桌面。
   - 下面的 **Initialize with a README**、**Git ignore**、**License** 都**不要勾选**（我们已经有这些文件了）。
3. 点击 **Create Repository**。GitHub Desktop 会创建空文件夹 `qingji` 并初始化 Git。

### 第 2 步：把准备好的文件复制进新仓库
1. 打开 `github-upload` 文件夹，按 `Ctrl+A` 全选里面的**所有内容**，复制。
2. 打开刚刚创建的 `qingji` 文件夹，粘贴。
3. 注意：是复制 `github-upload` **里面的内容**，不要复制成 `qingji\github-upload\...` 多套一层。

### 第 3 步：确认要提交的文件
1. 回到 GitHub Desktop，左侧应该出现很多文件变更（New File）。
2. 检查列表里**不应该出现**：
   - `.setup/`、`.gradle/`、`build/`、`app/build/`
   - `local.properties`
   - `release/轻记-v1.0-debug.apk`
3. 在左下角 **Summary** 输入：`初始提交：轻记 v1.0`
4. 点击 **Commit to main**。

### 第 4 步：发布到 GitHub
1. 提交完成后，点击右上方的 **Publish repository**。
2. 确认：
   - **Name**：`qingji`
   - **Description**：`轻记 - 一款简洁的 Android 备忘录应用`
   - **Keep this code private**：
     - 不勾选 = 公开仓库（所有人都能看到代码）
     - 勾选 = 私有仓库（只有自己能看到）
3. 点击 **Publish repository**。等待进度完成。
4. 点击 **View on GitHub** 或浏览器打开 `https://github.com/你的用户名/qingji` 查看。

### 第 5 步：检查网页
- 首页应该显示你写的 `README.md` 内容（自动渲染成漂亮页面）。
- 截图应该能显示出来（`docs/screenshots` 已上传）。
- 点开文件列表，确认没有 `local.properties`、`.setup` 等敏感/本机文件。

> 如果网页没有显示 README，确认仓库根目录下有 `README.md`，而不是在子文件夹里。

---

## 3. 方式 B：使用 Git 命令行上传（备选）

如果你已经安装 Git for Windows，也可以这样做。  
在 `github-upload` 文件夹空白处右键 → **Open Git Bash here**（Win11 可选择「在终端中打开」并切换到 Git Bash）。

### 第 1 步：初始化仓库并提交
```bash
# 注意：Git Bash 中 Windows 路径写法示例 /d/Users/35254/Documents/github-upload
cd /d/Users/35254/Documents/github-upload

git init -b main

# 设置提交者信息（只需设置一次，换成你自己的用户名和邮箱）
git config --global user.name "你的GitHub用户名"
git config --global user.email "你注册GitHub的邮箱"

# 把当前文件夹所有被 .gitignore 规则允许的文件加入暂存区
git add .

# 检查：确认列表中没有 .setup / build / local.properties / release 里的大 APK
git status

git commit -m "初始提交：轻记 v1.0"
```

### 第 2 步：在 GitHub 网页创建空仓库
1. 登录 GitHub，点击右上角 **+ → New repository**。
2. 填：
   - Repository name：`qingji`
   - Description：`轻记 - 一款简洁的 Android 备忘录应用`
   - 可见性：Public（公开）或 Private（私有）
   - **不要勾选** Add a README file、Add .gitignore、Choose a license——保持空仓库，否则推送会冲突。
3. 点击 **Create repository**。
4. 复制页面上类似 `https://github.com/你的用户名/qingji.git` 的地址。

### 第 3 步：关联远程仓库并推送
```bash
git remote add origin https://github.com/你的用户名/qingji.git
git push -u origin main
```

### 第 4 步：解决登录/认证弹窗
推送时会要求登录 GitHub：
- **最简单的方法**：安装 GitHub Desktop 后使用它登录，或者安装 Git Credential Manager 后按浏览器提示登录；
- **或者使用 Personal Access Token（PAT）**：
  1. GitHub 网页右上角头像 → **Settings**
  2. 左侧最下方 **Developer settings**
  3. **Personal access tokens → Tokens (classic) → Generate new token (classic)**
  4. Note 随便写（如 `upload qingji`），Expiration 选 90 天，勾选 **repo**
  5. Generate token，复制生成的 `ghp_...` 字符串（只显示这一次）
  6. 终端提示输入 Password 时，粘贴这个 token（不是 GitHub 登录密码）

### 第 5 步：检查
刷新 `https://github.com/你的用户名/qingji`，能看到文件即成功。

---

## 4. 把 APK 发布到 GitHub Releases（让别人方便下载）

APK 体积较大，而且 `.gitignore` 有意忽略了它，所以**不要把它提交进仓库**，而是放在 Releases 页面：

1. 打开仓库网页，右侧栏找到 **Releases** → **Create a new release / Draft a new release**。
2. **Choose a tag**：输入 `v1.0`，点击 **Create new tag: v1.0 on publish**。
3. **Release title**：`轻记 v1.0`
4. **Description**：可以写：
   ```text
   轻记 v1.0 调试版 APK
   主要功能：备忘录、计划提醒、重复任务、桌面小组件、倒计时、统计打卡、私密分组、主题配色等。
   ```
5. 找到 **Attach binaries** 区域，把 `github-upload\release\轻记-v1.0-debug.apk`（或仓库文件夹里的 `release\轻记-v1.0-debug.apk`）拖进去，等待上传完成。
6. 勾选 **Set as the latest release**，点击 **Publish release**。
7. 以后别人在仓库右侧 Releases 或 README 里就能看到并下载 APK。

> 说明：这是调试版 APK，使用调试签名；如果要正式上架或长期分享，建议以后在 Android Studio 生成自己的签名 release APK，但**签名密钥文件（.jks / .keystore）和密码绝对不能上传 GitHub**。

---

## 5. 以后修改代码怎么更新仓库？

### 用 GitHub Desktop（简单）
1. 修改项目文件。
2. 打开 GitHub Desktop，确认仓库是 `qingji`。
3. 左侧会列出修改过的文件。
4. 在 Summary 写这次修改内容，例如：`修复通知问题`。
5. 点击 **Commit to main**，再点击上方 **Push origin**。

### 用命令行
```bash
git add .
git commit -m "这次修改的说明"
git push
```

---

## 6. 哪些东西绝对不能上传？

`.gitignore` 已经帮你排除了大部分，但请始终注意：

- `local.properties`：里面有本机 Android SDK 路径，通常不需要也不建议上传
- `.setup/`：本机下载的 Android Studio、JDK、构建缓存、个人截图等，可能几百 MB 甚至几 GB
- `.gradle/`、`build/`、`app/build/`、`.kotlin/`：构建缓存和产物
- `.idea/`、`*.iml`：Android Studio 本机配置
- `*.jks`、`*.keystore`、`keystore.properties`、密码文件：签名密钥一旦泄露很危险
- 你手机里的 `notes.json`、个人照片、录音、截图等个人数据
- 测试用的临时 APK/日志

> 如果不小心把密钥或密码提交并推送了：立刻更换密钥/密码，并考虑重新创建仓库或清理 Git 历史。只是删除文件再提交并不能让已推送的历史消失。

---

## 7. 常见问题

**Q1：为什么 `git status` / GitHub Desktop 里没有 `release/轻记-v1.0-debug.apk`？**  
A：这是故意的。`.gitignore` 忽略了 `release/*.apk`，APK 通过第 4 步的 Releases 页面发布。

**Q2：为什么没有 `local.properties`？别人能编译吗？**  
A：正常。别人（或你换电脑）按 README 说明，复制 `local.properties.example` 为 `local.properties`，再把 `sdk.dir` 改成自己电脑的 Android SDK 路径即可。

**Q3：提示 `'git' 不是内部或外部命令`？**  
A：没有安装 Git 或没有重新打开终端。安装 Git for Windows 后关闭并重新打开 Git Bash / PowerShell。

**Q4：提示 `Authentication failed` 或 `Support for password authentication was removed`？**  
A：GitHub 不再支持用登录密码推送，请改用 GitHub Desktop 登录，或按第 3 步第 4 节生成 Personal Access Token 当密码。

**Q5：推送被拒绝（rejected / non-fast-forward）？**  
A：通常是因为在网页创建仓库时勾选了 README/许可证，仓库不是空的。可以执行：
```bash
git pull --rebase origin main --allow-unrelated-histories
git push -u origin main
```
更简单的做法是重新在网页创建一个**空仓库**再推送。

**Q6：提示 `remote origin already exists`？**  
A：执行 `git remote set-url origin https://github.com/你的用户名/qingji.git` 重新设置地址。

**Q7：上传后截图不显示？**  
A：检查 `docs/screenshots/` 是否在仓库中，且 README 里路径是 `docs/screenshots/home.png` 等相对路径（本文件夹已配置好）。

**Q8：GitHub Desktop 推送很慢或失败？**  
A：检查网络；稍后重试；可以先用私有仓库测试，或使用 Git 命令行查看具体报错信息。国内访问 GitHub 可能不稳定，必要时开启网络代理或换时间段重试。

**Q9：我想改仓库名或公开/私有状态？**  
A：仓库页面 **Settings → General** 可以修改 Repository name；同页面底部 Danger Zone 可以 Change visibility。

**Q10：README 里的 `LICENSE` 版权人可以改吗？**  
A：可以。打开 `LICENSE`，把 `Copyright (c) 2026 轻记 contributors` 改成你的名字或 GitHub 用户名。

---

## 8. 上传前最后检查清单

- [ ] 已注册 GitHub 并验证邮箱
- [ ] 已安装 GitHub Desktop 并登录（或已安装 Git 并配置用户名/邮箱）
- [ ] 使用 `github-upload` 整理好的文件夹作为项目内容
- [ ] 文件夹中有 `README.md`、`LICENSE`、`.gitignore`、`app/`、`docs/`
- [ ] 没有 `local.properties`（只有 `local.properties.example`）
- [ ] 没有 `.setup/`、`build/`、`.gradle/`、`*.jks` 文件
- [ ] GitHub Desktop 或 `git status` 里没有 `release/轻记-v1.0-debug.apk`
- [ ] 完成第一次 Commit 并 Push / Publish
- [ ] 浏览器打开仓库，README 和截图正常显示
- [ ] 在 Releases 页面发布了 `v1.0` 并上传 `轻记-v1.0-debug.apk`
- [ ] （可选）在仓库 About 中填写简介和 topics，如 `android`、`kotlin`、`jetpack-compose`、`memo`、`widget`

完成以上步骤，你的「轻记」就正式出现在 GitHub 上了。

# Git 开发实战教程

> 本教程基于 `合金弹头开发完整方案` 项目整理，覆盖从 Git 安装、账号配置、SSH 验证到实际开发中分支管理、远程仓库操作、常见问题排查的完整流程。

---

## 目录

1. [Git Bash 下载与安装](#一-git-bash-下载与安装)
2. [基础配置：账号与邮箱](#二-基础配置账号与邮箱)
3. [SSH 配置与验证](#三-ssh-配置与验证)
4. [仓库的基本操作](#四-仓库的基本操作)
5. [日常开发流程](#五-日常开发流程)
6. [分支管理详解](#六-分支管理详解)
7. [远程仓库管理](#七-远程仓库管理)
8. [常见问题与解决](#八-常见问题与解决)
9. [命令速查表](#九-命令速查表)

---

## 一、Git Bash 下载与安装

### 1.1 下载 Git

访问官网下载对应系统的 Git：

- 官网：https://git-scm.com/downloads
- Windows 下载地址：https://git-scm.com/download/win

### 1.2 安装注意事项

安装过程中注意以下选项：

- **选择编辑器**：默认 Vim 即可，或选择 VS Code / Notepad++
- **调整 PATH 环境变量**：选择 **"Git from the command line and also from 3rd-party software"**
- **HTTPS 后端传输**：建议选择 **"Use the OpenSSL library"**（如果后续遇到 SSL 证书错误，可改为 `schannel`）
- **行尾转换**：Windows 用户建议选择 **"Checkout Windows-style, commit Unix-style line endings"**

### 1.3 验证安装

安装完成后，打开 **Git Bash**，输入：

```bash
git --version
```

如果显示版本号，例如：

```
git version 2.45.0
```

说明安装成功。

---

## 二、基础配置：账号与邮箱

### 2.1 为什么需要配置

Git 每次提交都会记录提交者信息。如果没有配置 `user.name` 和 `user.email`，执行 `git commit` 时会报错：

```
Author identity unknown
fatal: no email was given and auto-detection is disabled
```

### 2.2 配置方式

#### 方式 A：仅配置当前仓库（推荐）

只在当前项目生效，不影响其他仓库：

```bash
cd /d/合金弹头开发完整方案
git config user.name "xu123hu"
git config user.email "1993181506@qq.com"
```

#### 方式 B：全局配置（所有仓库通用）

```bash
git config --global user.name "xu123hu"
git config --global user.email "1993181506@qq.com"
```

### 2.3 验证配置

```bash
git config --list
```

或单独查看：

```bash
git config user.name
git config user.email
```

### 2.4 配置行尾换行符（Windows 用户建议）

```bash
git config --global core.autocrlf true
```

这会自动把 Windows 的 `CRLF` 转成 Git 仓库里的 `LF`，避免提交时出现大量换行符变更。

---

## 三、SSH 配置与验证

### 3.1 为什么要用 SSH

使用 HTTPS 地址推送时，每次都要输入用户名和密码（或 Token）。配置 SSH 后，可以通过密钥自动验证身份，更加方便。

### 3.2 生成 SSH 密钥

在 Git Bash 中执行：

```bash
ssh-keygen -t ed25519 -C "1993181506@qq.com"
```

如果系统不支持 `ed25519`，可以使用 RSA：

```bash
ssh-keygen -t rsa -b 4096 -C "1993181506@qq.com"
```

执行后一路按回车（使用默认路径），会在 `C:\Users\你的用户名\.ssh\` 目录下生成：

- `id_ed25519`：私钥，**绝对不能泄露**
- `id_ed25519.pub`：公钥，需要添加到 GitHub

### 3.3 添加公钥到 GitHub

1. 打开 GitHub，点击右上角头像 → **Settings**
2. 左侧选择 **SSH and GPG keys**
3. 点击 **New SSH key**
4. Title 随便写，例如：`我的电脑`
5. Key 中粘贴 `id_ed25519.pub` 文件的内容

查看公钥内容：

```bash
cat ~/.ssh/id_ed25519.pub
```

### 3.4 验证 SSH 是否配置成功

```bash
ssh -T git@github.com
```

如果成功，会显示：

```
Hi xu123hu! You've successfully authenticated, but GitHub does not provide shell access.
```

### 3.5 将远程地址从 HTTPS 改为 SSH

```bash
# 查看当前远程地址
git remote -v

# 把 origin 改成 SSH 地址
git remote set-url origin git@github.com:xu123hu/metal-slug-game-scnu.git
```

---

## 四、仓库的基本操作

### 4.1 本地仓库是什么

只要一个文件夹里有 `.git` 隐藏目录，它就是一个本地 Git 仓库。

例如：

```
d:\合金弹头开发完整方案
├── .git/           ← 仓库的核心，记录版本历史
├── MVC游戏开发框架/
├── 合金弹头图片素材/
└── ...
```

### 4.2 初始化新仓库

如果项目还没有 Git 仓库：

```bash
cd /d/你的项目文件夹
git init
```

### 4.3 克隆远程仓库

```bash
git clone https://github.com/xu123hu/metal-slug-game-scnu.git
```

或使用 SSH：

```bash
git clone git@github.com:xu123hu/metal-slug-game-scnu.git
```

---

## 五、日常开发流程

### 5.1 标准开发流程

```bash
# 1. 进入项目目录
cd /d/合金弹头开发完整方案

# 2. 查看当前状态
git status

# 3. 把修改的文件加入暂存区
git add .

# 4. 提交到本地仓库
git commit -m "本次修改说明"

# 5. 推送到远程仓库
git push origin main
```

### 5.2 各步骤含义

| 命令 | 作用 |
|------|------|
| `git status` | 查看哪些文件被修改、哪些已暂存 |
| `git add .` | 把当前所有修改加入暂存区 |
| `git add 文件名` | 只添加指定文件 |
| `git commit -m "说明"` | 把暂存区的内容提交到本地仓库 |
| `git push origin main` | 把本地 main 分支推送到远程 origin |
| `git pull origin main` | 从远程拉取最新代码并合并 |

### 5.3 查看提交历史

```bash
git log --oneline
```

查看更详细的信息：

```bash
git log
```

---

## 六、分支管理详解

### 6.1 为什么要用分支

分支让你在不影响 `main` 的情况下独立开发新功能。等开发完成并测试没问题后，再合并回 `main`。

### 6.2 常用分支命令

```bash
# 查看所有分支
git branch

# 创建新分支
git branch feature/player-attack

# 切换到新分支
git checkout feature/player-attack

# 创建并切换（常用）
git checkout -b feature/player-attack

# 删除已合并的分支
git branch -d feature/player-attack

# 强制删除分支
git branch -D feature/player-attack
```

### 6.3 分支开发完整示例

```bash
# 1. 从 main 创建并切换到新分支
git checkout -b feature/player-attack

# 2. 写代码、修改文件...

# 3. 提交到新分支
git add .
git commit -m "实现玩家攻击逻辑"

# 4. 推送到远程的同名分支
git push origin feature/player-attack
```

### 6.4 合并分支

#### 方法一：本地合并

```bash
# 1. 切换回 main
git checkout main

# 2. 拉取最新代码
git pull origin main

# 3. 把功能分支合并到 main
git merge feature/player-attack

# 4. 推送合并后的 main
git push origin main
```

#### 方法二：GitHub Pull Request（推荐团队使用）

1. 把分支推送到 GitHub：`git push origin feature/player-attack`
2. 在 GitHub 仓库页面点击 **Compare & pull request**
3. 填写标题和说明，点击 **Create pull request**
4. 审核通过后点击 **Merge pull request**
5. 本地切换回 main 并拉取最新代码：

```bash
git checkout main
git pull origin main
```

### 6.5 分支合并后会怎样？

合并后，`main` 会包含分支上的新提交。分支的历史使命完成，可以删除：

```bash
git branch -d feature/player-attack
```

**注意**：合并不是白建分支，分支让你安全开发，合并让成果进入正式版本。

---

## 七、远程仓库管理

### 7.1 远程仓库是什么

远程仓库是放在 GitHub 等服务器上的仓库副本。本地仓库通过 `remote` 与远程仓库关联。

### 7.2 远程仓库名是自定义别名

```bash
# 查看所有远程仓库
git remote -v
```

输出示例：

```
origin  https://github.com/xu123hu/metal-slug-game-scnu.git (fetch)
origin  https://github.com/xu123hu/metal-slug-game-scnu.git (push)
```

`origin` 只是远程仓库的别名，你可以叫任何名字，比如 `github`、`metal`、`upstream`。

### 7.3 添加远程仓库

```bash
git remote add origin https://github.com/xu123hu/metal-slug-game-scnu.git
```

### 7.4 修改远程仓库地址

```bash
git remote set-url origin https://github.com/xu123hu/metal-slug-game-scnu.git
```

### 7.5 删除远程仓库

```bash
git remote remove metal_github
```

### 7.6 正确的远程配置示例

对于本项目，建议只保留一个远程 `origin`：

```bash
# 1. 删除重复或错误的远程
git remote remove metal_github
git remote remove metal-slug-game-scnu

# 2. 设置正确的 origin
git remote add origin https://github.com/xu123hu/metal-slug-game-scnu.git

# 或改为 SSH 地址
git remote set-url origin git@github.com:xu123hu/metal-slug-game-scnu.git

# 3. 验证
git remote -v
```

---

## 八、常见问题与解决

### 问题 1：提交时报错 `Author identity unknown`

**原因**：没有配置 `user.name` 和 `user.email`。

**解决**：

```bash
git config user.name "xu123hu"
git config user.email "1993181506@qq.com"
```

### 问题 2：推送时报错 `Repository not found`

**原因**：远程仓库地址错误，或仓库不存在/没有权限。

**解决**：

```bash
# 查看当前远程地址
git remote -v

# 修改为正确的地址
git remote set-url origin https://github.com/xu123hu/metal-slug-game-scnu.git
```

### 问题 3：`git fetch` 或 `git push` 报 SSL 证书错误

**错误信息**：

```
fatal: unable to access 'https://github.com/...':
SSL certificate OpenSSL verify result: unable to get local issuer certificate (20)
```

**原因**：Git 找不到有效的 SSL 证书颁发机构。

**解决方案一（推荐）**：使用 Windows 系统证书

```bash
git config --global http.sslbackend schannel
```

**解决方案二（临时，仅当前仓库）**：

```bash
git config http.sslVerify false
```

> 注意：方案二会跳过 SSL 验证，存在安全隐患，仅在开发环境临时使用。

### 问题 4：分支内容会和 main 重复吗？

**回答**：新分支创建时，会继承 main 当时的全部内容。但在新分支上提交后，内容就会和 main 不同。开发完成后合并回 main，分支的历史使命就完成了。

### 问题 5：如何撤销误操作？

```bash
# 撤销工作区的修改（未 add）
git checkout -- 文件名

# 撤销暂存区的修改（已 add 未 commit）
git reset HEAD 文件名

# 撤销上一次提交（保留修改）
git reset --soft HEAD~1

# 撤销上一次提交（不保留修改）
git reset --hard HEAD~1
```

### 8.3 删除仓库中的文件

当仓库中有一些不需要的文件或文件夹时，可以按以下方法操作。

#### 方法一：从仓库和磁盘同时删除

```bash
# 删除单个文件（从 git 和磁盘同时移除）
git rm 文件名.txt

# 删除文件夹（从 git 和磁盘同时移除）
git rm -r 文件夹名

# 提交删除
git commit -m "移除不需要的文件"

# 推送到 GitHub
git push origin main
```

#### 方法二：只从仓库移除，本地保留

如果只想让文件不出现在 GitHub 上，但本地磁盘还想保留：

```bash
# 只从 git 中移除，不删磁盘文件
git rm -r --cached 文件夹名

# 提交
git commit -m "从仓库移除文件夹"

# 推送到 GitHub
git push origin main
```

#### 方法三：用 .gitignore 防止文件被追踪

如果某些文件以后都不想提交到仓库，可以在项目根目录创建 `.gitignore` 文件：

```bash
# 在项目根目录创建 .gitignore 文件
touch .gitignore
```

然后在 `.gitignore` 文件中写上要忽略的文件或文件夹：

```
# 忽略某个文件夹
不需要的文件夹/

# 忽略某种类型的文件
*.log
*.tmp

# 忽略某个具体文件
config.local
```

> **注意**：`.gitignore` 只对还没有被追踪的文件生效。如果文件已经被 git 追踪了，需要先执行 `git rm -r --cached 文件名` 停止追踪，`.gitignore` 才会对它生效。

```bash
# 让已经被追踪的文件不再被追踪
git rm -r --cached 不需要的文件夹

# 提交
git add .gitignore
git commit -m "添加 .gitignore，忽略不需要的文件"
git push origin main
```

#### 方法四：查看当前忽略规则

```bash
# 查看哪些文件被忽略了
git status --ignored
```

#### 方法五：恢复误删的文件

如果不小心删除了文件，可以通过以下方法恢复：

```bash
# 1. 查看操作历史，找到删除前的提交
git reflog

# 2. 用 cherry-pick 恢复那个提交
ngit cherry-pick <提交哈希>

# 3. 推送恢复的文件
git push origin main
```

---

## 九、命令速查表

### 配置

| 命令 | 作用 |
|------|------|
| `git config user.name "名字"` | 配置当前仓库用户名 |
| `git config user.email "邮箱"` | 配置当前仓库邮箱 |
| `git config --global user.name "名字"` | 配置全局用户名 |
| `git config --global user.email "邮箱"` | 配置全局邮箱 |
| `git config --list` | 查看所有配置 |

### 仓库

| 命令 | 作用 |
|------|------|
| `git init` | 初始化本地仓库 |
| `git clone 地址` | 克隆远程仓库 |
| `git remote -v` | 查看远程仓库 |
| `git remote add 名字 地址` | 添加远程仓库 |
| `git remote set-url 名字 地址` | 修改远程仓库地址 |
| `git remote remove 名字` | 删除远程仓库 |

### 日常提交

| 命令 | 作用 |
|------|------|
| `git status` | 查看状态 |
| `git add .` | 添加所有改动到暂存区 |
| `git commit -m "说明"` | 提交到本地仓库 |
| `git push origin main` | 推送到远程 main |
| `git pull origin main` | 拉取远程 main 并合并 |
| `git log --oneline` | 简洁查看提交历史 |

### 分支

| 命令 | 作用 |
|------|------|
| `git branch` | 查看分支 |
| `git branch 分支名` | 创建分支 |
| `git checkout 分支名` | 切换分支 |
| `git checkout -b 分支名` | 创建并切换分支 |
| `git merge 分支名` | 合并指定分支到当前分支 |
| `git branch -d 分支名` | 删除已合并分支 |
| `git branch -D 分支名` | 强制删除分支 |

### 文件删除

| 命令 | 作用 |
|------|------|
| `git rm 文件名` | 从 git 和磁盘同时删除文件 |
| `git rm -r 文件夹名` | 从 git 和磁盘同时删除文件夹 |
| `git rm -r --cached 文件名` | 只从 git 移除，保留本地文件 |
| `git rm -r --cached 文件夹名` | 只从 git 移除文件夹，保留本地 |
| `.gitignore` | 配置不想追踪的文件/文件夹 |
| `git reflog` | 查看操作历史，用于恢复误删 |
| `git cherry-pick <哈希>` | 恢复指定的提交 |

---

## 附录：推荐开发工作流

以 `合金弹头开发完整方案` 为例，推荐的工作流程：

```bash
# 1. 进入项目
cd /d/合金弹头开发完整方案

# 2. 确认自己在 main 分支，并拉取最新代码
git checkout main
git pull origin main

# 3. 创建功能分支
git checkout -b feature/核心战斗系统

# 4. 写代码、改文件...

# 5. 提交到功能分支
git add .
git commit -m "实现玩家移动和射击"

# 6. 推送到远程功能分支
git push origin feature/核心战斗系统

# 7. 在 GitHub 上发起 Pull Request，合并到 main

# 8. 合并后，本地切回 main 并拉取最新代码
git checkout main
git pull origin main

# 9. 删除已完成的功能分支
git branch -d feature/核心战斗系统
```

---

> 文档创建时间：2026-07-16  
> 适用项目：合金弹头开发完整方案  
> 作者：xu123hu

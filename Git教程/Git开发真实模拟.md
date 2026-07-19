# Git开发真实模拟：从零开始的团队协作

> 本文档用**合金弹头项目**的真实代码，模拟两个人（mem_A和mem_B）如何用Git进行团队开发。
> 重点展示：**他们修改的是同一套代码，而不是独立的文件夹**。

---

## 📁 初始项目结构

假设我们从零开始，项目结构如下：

```
合金弹头/
├── src/
│   └── com/
│       └── tedu/
│           ├── controller/
│           │   ├── GameThread.java      # 游戏主循环
│           │   └── LevelManager.java    # 关卡管理
│           ├── element/
│           │   └── Player.java          # 玩家类
│           └── Main.java                # 主入口
└── README.md
```

---

## 第一阶段：初始化仓库

### 1.1 创建项目并初始化Git

```bash
# 创建项目文件夹
mkdir metal-slug-game
cd metal-slug-game

# 初始化Git仓库
git init
# 输出：Initialized empty Git repository in D:/metal-slug-game/.git/
```

### 1.2 创建基础代码

#### `src/com/tedu/Main.java`
```java
package com.tedu;

import com.tedu.controller.GameThread;

public class Main {
    public static void main(String[] args) {
        System.out.println("合金弹头游戏启动！");
        GameThread game = new GameThread();
        game.start();
    }
}
```

#### `src/com/tedu/controller/GameThread.java`
```java
package com.tedu.controller;

public class GameThread {
    private boolean running = true;
    
    public void start() {
        System.out.println("游戏线程启动");
        while (running) {
            // 游戏主循环
            update();
            render();
        }
    }
    
    private void update() {
        // 更新游戏状态
    }
    
    private void render() {
        // 渲染画面
    }
}
```

#### `src/com/tedu/controller/LevelManager.java`
```java
package com.tedu.controller;

public class LevelManager {
    private int currentLevel = 1;
    
    public void loadLevel(int level) {
        this.currentLevel = level;
        System.out.println("加载第 " + level + " 关");
    }
    
    public int getCurrentLevel() {
        return currentLevel;
    }
}
```

#### `src/com/tedu/element/Player.java`
```java
package com.tedu.element;

public class Player {
    private int x = 100;
    private int y = 300;
    private int health = 100;
    
    public void move(int dx, int dy) {
        x += dx;
        y += dy;
        System.out.println("玩家移动到: (" + x + ", " + y + ")");
    }
    
    public void takeDamage(int damage) {
        health -= damage;
        System.out.println("玩家受伤，剩余血量: " + health);
    }
}
```

### 1.3 第一次提交并推送到远程仓库

```bash
# 添加所有文件到暂存区
git add .

# 第一次提交
git commit -m "初始化项目：基础游戏框架"

# 查看提交历史
git log --oneline
# 输出：
# a1b2c3d (HEAD -> main) 初始化项目：基础游戏框架

# 推送到远程仓库（假设已添加远程仓库）
git remote add origin https://github.com/your-username/metal-slug-game.git
git push -u origin main
# 输出：
# Enumerating objects: 10, done.
# Counting objects: 100% (10/10), done.
# Delta compression using up to 8 threads
# Compressing objects: 100% (6/6), done.
# Writing objects: 100% (10/10), 1.23 KiB | 1.23 MiB/s, done.
# Total 10 (delta 0), reused 0 (delta 0), pack-reused 0
# To https://github.com/your-username/metal-slug-game.git
#  * [new branch]      main -> main
# branch 'main' set up to track 'origin/main'.
```

**此时GitHub仓库状态：**
```
main分支（远程仓库）：
├── src/com/tedu/Main.java
├── src/com/tedu/controller/GameThread.java
├── src/com/tedu/controller/LevelManager.java
├── src/com/tedu/element/Player.java
└── README.md

提交历史：
* a1b2c3d (HEAD -> main, origin/main) 初始化项目：基础游戏框架
```

**为什么需要推送？**
1. **其他人可以看到**：推送到GitHub后，其他人才能拉取你的代码
2. **备份作用**：代码安全存储在云端
3. **协作基础**：其他人可以基于这个版本创建自己的分支

---

## 第二阶段：mem_A开发玩家攻击系统

### 2.1 mem_A创建功能分支

```bash
# mem_A的操作
git checkout main                    # 确保在main分支
git pull origin main                 # 拉取最新代码
git checkout -b feature/player-attack  # 创建并切换到新分支

# 查看当前分支
git branch
# 输出：
#   main
# * feature/player-attack
```

**此时Git状态：**
```
分支结构：
main ─── a1b2c3d 初始化项目
           ↑
feature/player-attack（当前在这个分支）
```

### 2.2 mem_A修改代码

#### 修改 `src/com/tedu/element/Player.java`（添加攻击方法）
```java
package com.tedu.element;

public class Player {
    private int x = 100;
    private int y = 300;
    private int health = 100;
    private int ammo = 30;          // 新增：弹药数量
    
    public void move(int dx, int dy) {
        x += dx;
        y += dy;
        System.out.println("玩家移动到: (" + x + ", " + y + ")");
    }
    
    // 新增：射击方法
    public void shoot() {
        if (ammo > 0) {
            ammo--;
            System.out.println("射击！剩余弹药: " + ammo);
        } else {
            System.out.println("弹药不足！");
        }
    }
    
    // 新增：装弹方法
    public void reload() {
        ammo = 30;
        System.out.println("装弹完成，弹药: " + ammo);
    }
    
    public void takeDamage(int damage) {
        health -= damage;
        System.out.println("玩家受伤，剩余血量: " + health);
    }
    
    // 新增：获取弹药数量
    public int getAmmo() {
        return ammo;
    }
}
```

#### 修改 `src/com/tedu/controller/GameThread.java`（添加射击处理）
```java
package com.tedu.controller;

import com.tedu.element.Player;

public class GameThread {
    private boolean running = true;
    private Player player;          // 新增：玩家对象
    
    public void start() {
        System.out.println("游戏线程启动");
        player = new Player();      // 初始化玩家
        
        while (running) {
            update();
            render();
        }
    }
    
    private void update() {
        // 新增：处理玩家输入
        handleInput();
    }
    
    // 新增：处理输入方法
    private void handleInput() {
        // 模拟：按下空格键射击
        if (isSpacePressed()) {
            player.shoot();
        }
    }
    
    // 模拟：检查空格键是否按下
    private boolean isSpacePressed() {
        return Math.random() > 0.7; // 30%概率射击
    }
    
    private void render() {
        // 渲染画面
    }
}
```

### 2.3 mem_A提交代码并推送到远程分支

```bash
# 查看修改的文件
git status
# 输出：
# On branch feature/player-attack
# Changes not staged for commit:
#   modified:   src/com/tedu/controller/GameThread.java
#   modified:   src/com/tedu/element/Player.java

# 添加修改的文件
git add src/com/tedu/element/Player.java
git add src/com/tedu/controller/GameThread.java

# 提交
git commit -m "feat: 实现玩家攻击系统

- Player类添加shoot()和reload()方法
- GameThread类添加射击输入处理
- 添加弹药管理功能"

# 查看提交历史
git log --oneline
# 输出：
# e4f5g6h (HEAD -> feature/player-attack) feat: 实现玩家攻击系统
# a1b2c3d 初始化项目：基础游戏框架

# 推送到远程分支
git push origin feature/player-attack
# 输出：
# Enumerating objects: 7, done.
# Counting objects: 100% (7/7), done.
# Delta compression using up to 8 threads
# Compressing objects: 100% (4/4), done.
# Writing objects: 100% (4/4), 1.02 KiB | 1.02 MiB/s, done.
# Total 4 (delta 2), reused 0 (delta 0), pack-reused 0
# remote: Resolving deltas: 100% (2/2), completed with 2 local objects.
# remote:
# remote: Create a pull request for 'feature/player-attack' on GitHub by visiting:
# remote:      https://github.com/your-username/metal-slug-game/pull/new/feature/player-attack
# remote:
# To https://github.com/your-username/metal-slug-game.git
#  * [new branch]      feature/player-attack -> feature/player-attack
```

**此时GitHub仓库状态：**
```
分支结构：
main ─── a1b2c3d 初始化项目
           ↑
feature/player-attack ─── e4f5g6h 实现玩家攻击系统

feature/player-attack分支的文件：
├── src/com/tedu/Main.java（未修改）
├── src/com/tedu/controller/GameThread.java（已修改）
├── src/com/tedu/controller/LevelManager.java（未修改）
├── src/com/tedu/element/Player.java（已修改）
└── README.md（未修改）
```

**为什么mem_A要推送到远程分支？**
1. **备份代码**：防止本地代码丢失
2. **团队可见**：其他人可以看到mem_A的进度
3. **准备合并**：后续可以通过Pull Request合并到main
```

---

## 第三阶段：mem_B开发关卡系统

### 3.1 mem_B创建功能分支

```bash
# mem_B的操作（从main分支创建）
git checkout main                    # 切换到main分支
git pull origin main                 # 拉取最新代码
git checkout -b feature/level-design # 创建并切换到新分支

# 查看当前分支
git branch
# 输出：
#   feature/player-attack
#   main
# * feature/level-design
```

**此时Git状态：**
```
分支结构：
main ─── a1b2c3d 初始化项目
           ↑
           ├── feature/player-attack ─── e4f5g6h
           ↑
           └── feature/level-design（当前分支）
```

### 3.2 mem_B修改代码

#### 修改 `src/com/tedu/controller/LevelManager.java`（添加关卡内容）
```java
package com.tedu.controller;

public class LevelManager {
    private int currentLevel = 1;
    private String[] levelNames = {
        "第一关：沙漠基地",
        "第二关：丛林战场", 
        "第三关：雪山要塞",
        "第四关：海上堡垒"
    };
    
    public void loadLevel(int level) {
        this.currentLevel = level;
        System.out.println("加载关卡: " + levelNames[level - 1]);
        loadLevelResources(level);
    }
    
    // 新增：加载关卡资源
    private void loadLevelResources(int level) {
        System.out.println("正在加载第 " + level + " 关的资源...");
        System.out.println("加载地图数据...");
        System.out.println("加载敌人配置...");
        System.out.println("加载背景音乐...");
        System.out.println("关卡加载完成！");
    }
    
    // 新增：检查是否最后一关
    public boolean isLastLevel() {
        return currentLevel >= levelNames.length;
    }
    
    // 新增：进入下一关
    public void nextLevel() {
        if (!isLastLevel()) {
            loadLevel(currentLevel + 1);
        } else {
            System.out.println("恭喜通关！");
        }
    }
    
    public int getCurrentLevel() {
        return currentLevel;
    }
    
    // 新增：获取关卡名称
    public String getLevelName() {
        return levelNames[currentLevel - 1];
    }
}
```

#### 修改 `src/com/tedu/controller/GameThread.java`（添加关卡切换）
```java
package com.tedu.controller;

import com.tedu.element.Player;

public class GameThread {
    private boolean running = true;
    private Player player;
    private LevelManager levelManager;  // 新增：关卡管理器
    
    public void start() {
        System.out.println("游戏线程启动");
        player = new Player();
        levelManager = new LevelManager();  // 初始化关卡管理器
        
        // 加载第一关
        levelManager.loadLevel(1);
        
        while (running) {
            update();
            render();
        }
    }
    
    private void update() {
        handleInput();
        
        // 新增：检查是否通关
        if (isLevelCompleted()) {
            levelManager.nextLevel();
        }
    }
    
    // 新增：检查关卡是否完成
    private boolean isLevelCompleted() {
        // 模拟：30%概率通关
        return Math.random() > 0.7;
    }
    
    private void handleInput() {
        if (isSpacePressed()) {
            player.shoot();
        }
    }
    
    private boolean isSpacePressed() {
        return Math.random() > 0.7;
    }
    
    private void render() {
        // 渲染画面
    }
}
```

### 3.3 mem_B提交代码并推送到远程分支

```bash
# 查看修改的文件
git status
# 输出：
# On branch feature/level-design
# Changes not staged for commit:
#   modified:   src/com/tedu/controller/GameThread.java
#   modified:   src/com/tedu/controller/LevelManager.java

# 添加修改的文件
git add src/com/tedu/controller/GameThread.java
git add src/com/tedu/controller/LevelManager.java

# 提交
git commit -m "feat: 实现关卡系统

- LevelManager类添加关卡资源加载
- 添加关卡名称和进度管理
- GameThread类添加关卡切换逻辑
- 添加通关检查功能"

# 查看提交历史
git log --oneline
# 输出：
# i7j8k9l (HEAD -> feature/level-design) feat: 实现关卡系统
# a1b2c3d 初始化项目：基础游戏框架

# 推送到远程分支
git push origin feature/level-design
# 输出：
# Enumerating objects: 7, done.
# Counting objects: 100% (7/7), done.
# Delta compression using up to 8 threads
# Compressing objects: 100% (4/4), done.
# Writing objects: 100% (4/4), 1.02 KiB | 1.02 MiB/s, done.
# Total 4 (delta 2), reused 0 (delta 0), pack-reused 0
# remote: Resolving deltas: 100% (2/2), completed with 2 local objects.
# remote:
# remote: Create a pull request for 'feature/level-design' on GitHub by visiting:
# remote:      https://github.com/your-username/metal-slug-game/pull/new/feature/level-design
# remote:
# To https://github.com/your-username/metal-slug-game.git
#  * [new branch]      feature/level-design -> feature/level-design
```

**此时GitHub仓库状态：**
```
分支结构：
main ─── a1b2c3d 初始化项目
           ↑
           ├── feature/player-attack ─── e4f5g6h 实现玩家攻击系统
           ↑
           └── feature/level-design ─── i7j8k9l 实现关卡系统

feature/level-design分支的文件：
├── src/com/tedu/Main.java（未修改）
├── src/com/tedu/controller/GameThread.java（已修改）
├── src/com/tedu/controller/LevelManager.java（已修改）
├── src/com/tedu/element/Player.java（未修改）
└── README.md（未修改）
```

**为什么mem_B要推送到远程分支？**
1. **备份代码**：防止本地代码丢失
2. **团队可见**：其他人可以看到mem_B的进度
3. **准备合并**：后续可以通过Pull Request合并到main
```

---

## 第四阶段：合并分支到main

### 4.1 合并feature/player-attack分支

```bash
# 切换到main分支
git checkout main
git pull origin main

# 合并feature/player-attack分支
git merge feature/player-attack
# 输出：
# Updating a1b2c3d..e4f5g6h
# Fast-forward
#  src/com/tedu/controller/GameThread.java | 15 +++++++++++++++
#  src/com/tedu/element/Player.java        | 20 ++++++++++++++++++++
#  2 files changed, 35 insertions(+)

# 查看合并后的提交历史
git log --oneline
# 输出：
# e4f5g6h (HEAD -> main, feature/player-attack) feat: 实现玩家攻击系统
# a1b2c3d 初始化项目：基础游戏框架
```

**此时GitHub仓库状态：**
```
main分支已包含feature/player-attack的修改：
├── src/com/tedu/Main.java（未修改）
├── src/com/tedu/controller/GameThread.java（已包含射击功能）
├── src/com/tedu/controller/LevelManager.java（未修改）
├── src/com/tedu/element/Player.java（已包含攻击功能）
└── README.md（未修改）
```

### 4.2 合并feature/level-design分支（有冲突）

```bash
# 尝试合并feature/level-design分支
git merge feature/level-design
# 输出：
# Auto-merging src/com/tedu/controller/GameThread.java
# CONFLICT (content): Merge conflict in src/com/tedu/controller/GameThread.java
# Automatic merge failed; fix conflicts and then commit the result.
```

**冲突原因**：两个分支都修改了`GameThread.java`！

### 4.3 查看冲突内容

打开`src/com/tedu/controller/GameThread.java`，会看到：

```java
package com.tedu.controller;

import com.tedu.element.Player;

public class GameThread {
    private boolean running = true;
    private Player player;
<<<<<<< HEAD
    // 来自feature/player-attack分支的修改
    public void start() {
        System.out.println("游戏线程启动");
        player = new Player();
        
        while (running) {
            update();
            render();
        }
    }
    
    private void update() {
        handleInput();
    }
    
    private void handleInput() {
        if (isSpacePressed()) {
            player.shoot();
        }
    }
    
    private boolean isSpacePressed() {
        return Math.random() > 0.7;
    }
=======
    // 来自feature/level-design分支的修改
    private LevelManager levelManager;
    
    public void start() {
        System.out.println("游戏线程启动");
        player = new Player();
        levelManager = new LevelManager();
        
        // 加载第一关
        levelManager.loadLevel(1);
        
        while (running) {
            update();
            render();
        }
    }
    
    private void update() {
        handleInput();
        
        if (isLevelCompleted()) {
            levelManager.nextLevel();
        }
    }
    
    private boolean isLevelCompleted() {
        return Math.random() > 0.7;
    }
    
    private void handleInput() {
        if (isSpacePressed()) {
            player.shoot();
        }
    }
    
    private boolean isSpacePressed() {
        return Math.random() > 0.7;
    }
>>>>>>> feature/level-design
    
    private void render() {
        // 渲染画面
    }
}
```

### 4.4 手动解决冲突

我们需要**合并两个分支的功能**，而不是选择其中一个：

```java
package com.tedu.controller;

import com.tedu.element.Player;

public class GameThread {
    private boolean running = true;
    private Player player;
    private LevelManager levelManager;  // 来自level-design分支
    
    public void start() {
        System.out.println("游戏线程启动");
        player = new Player();
        levelManager = new LevelManager();  // 来自level-design分支
        
        // 加载第一关（来自level-design分支）
        levelManager.loadLevel(1);
        
        while (running) {
            update();
            render();
        }
    }
    
    private void update() {
        handleInput();  // 来自player-attack分支
        
        // 检查关卡完成（来自level-design分支）
        if (isLevelCompleted()) {
            levelManager.nextLevel();
        }
    }
    
    // 来自player-attack分支
    private void handleInput() {
        if (isSpacePressed()) {
            player.shoot();
        }
    }
    
    // 来自level-design分支
    private boolean isLevelCompleted() {
        return Math.random() > 0.7;
    }
    
    // 来自player-attack分支
    private boolean isSpacePressed() {
        return Math.random() > 0.7;
    }
    
    private void render() {
        // 渲染画面
    }
}
```

### 4.5 完成合并

```bash
# 添加解决冲突后的文件
git add src/com/tedu/controller/GameThread.java

# 提交合并结果
git commit -m "merge: 合并feature/level-design分支

解决GameThread.java冲突，合并两个功能：
- 玩家攻击系统（来自feature/player-attack）
- 关卡系统（来自feature/level-design）"

# 查看最终提交历史
git log --oneline --graph
# 输出：
# *   m1n2o3p (HEAD -> main) merge: 合并feature/level-design分支
# |\
# | * i7j8k9l (feature/level-design) feat: 实现关卡系统
# * | e4f5g6h (feature/player-attack) feat: 实现玩家攻击系统
# |/
# * a1b2c3d 初始化项目：基础游戏框架
```

---

## 第五阶段：最终结果

### 5.1 合并后的项目结构

```
合金弹头/
├── src/
│   └── com/
│       └── tedu/
│           ├── controller/
│           │   ├── GameThread.java      # 包含两个功能
│           │   └── LevelManager.java    # 包含关卡系统
│           ├── element/
│           │   └── Player.java          # 包含攻击系统
│           └── Main.java                # 未修改
└── README.md
```

### 5.2 合并后的代码功能

#### `Player.java`（来自feature/player-attack）
```java
public class Player {
    private int x = 100;
    private int y = 300;
    private int health = 100;
    private int ammo = 30;          // 新增：弹药
    
    // 新增方法
    public void shoot() { ... }     // 射击
    public void reload() { ... }    // 装弹
    public int getAmmo() { ... }    // 获取弹药
    
    // 原有方法
    public void move(int dx, int dy) { ... }
    public void takeDamage(int damage) { ... }
}
```

#### `LevelManager.java`（来自feature/level-design）
```java
public class LevelManager {
    private int currentLevel = 1;
    private String[] levelNames = { "第一关：沙漠基地", ... };
    
    // 新增方法
    public void loadLevelResources(int level) { ... }  // 加载资源
    public boolean isLastLevel() { ... }                // 检查最后一关
    public void nextLevel() { ... }                     // 下一关
    public String getLevelName() { ... }                // 获取关卡名
    
    // 原有方法
    public void loadLevel(int level) { ... }
    public int getCurrentLevel() { ... }
}
```

#### `GameThread.java`（合并两个分支）
```java
public class GameThread {
    private boolean running = true;
    private Player player;
    private LevelManager levelManager;  // 新增：关卡管理器
    
    public void start() {
        player = new Player();
        levelManager = new LevelManager();
        levelManager.loadLevel(1);      // 加载第一关
        
        while (running) {
            update();
            render();
        }
    }
    
    private void update() {
        handleInput();                  // 处理射击输入
        
        if (isLevelCompleted()) {       // 检查通关
            levelManager.nextLevel();   // 进入下一关
        }
    }
    
    private void handleInput() {
        if (isSpacePressed()) {
            player.shoot();             // 玩家射击
        }
    }
    
    private boolean isLevelCompleted() {
        return Math.random() > 0.7;
    }
    
    private boolean isSpacePressed() {
        return Math.random() > 0.7;
    }
    
    private void render() { ... }
}
```

### 5.3 GitHub仓库最终状态

```
main分支（最新版本）：
├── src/com/tedu/Main.java
├── src/com/tedu/controller/GameThread.java      # 包含两个功能
├── src/com/tedu/controller/LevelManager.java    # 包含关卡系统
├── src/com/tedu/element/Player.java             # 包含攻击系统
└── README.md

提交历史：
*   m1n2o3p merge: 合并feature/level-design分支
|\
| * i7j8k9l feat: 实现关卡系统
* | e4f5g6h feat: 实现玩家攻击系统
|/
* a1b2c3d 初始化项目：基础游戏框架
```

---

## 🔑 关键理解

### 1. 不是独立文件夹，而是同一套代码

```
❌ 错误理解：
项目/
├── mem_A的代码/    # 独立文件夹
├── mem_B的代码/    # 独立文件夹
└── 合金弹头/       # 主项目

✅ 正确理解：
项目/
├── src/            # 所有人修改这里的文件
│   └── com/tedu/
│       ├── controller/
│       │   ├── GameThread.java      # mem_A和mem_B都修改这个文件
│       │   └── LevelManager.java    # 只有mem_B修改
│       ├── element/
│       │   └── Player.java          # 只有mem_A修改
│       └── Main.java                # 无人修改
└── ...
```

### 2. 分支是独立的开发线，不是文件夹

```
main分支：基础版本
├── feature/player-attack分支：mem_A的修改
└── feature/level-design分支：mem_B的修改

合并后：main分支包含所有修改
```

### 3. 冲突发生在同一文件被修改时

```
feature/player-attack修改了GameThread.java
feature/level-design也修改了GameThread.java
→ 合并时需要手动解决冲突
```

### 4. 合并后是完整的功能版本

```
合并前：
- Player.java：只有移动功能
- LevelManager.java：只有基础加载
- GameThread.java：只有基础循环

合并后：
- Player.java：移动 + 射击 + 装弹
- LevelManager.java：加载 + 关卡管理 + 通关检查
- GameThread.java：游戏循环 + 射击处理 + 关卡切换
```

---

## 📊 对比总结

| 对比项 | 独立文件夹方式 | Git分支方式 |
|--------|---------------|-------------|
| **代码位置** | mem_A/、mem_B/ | 同一套src/目录 |
| **修改对象** | 各自的文件夹 | 同一个文件 |
| **合并方式** | 手动复制文件 | Git自动合并 |
| **冲突处理** | 无法处理 | Git检测并提示 |
| **最终结果** | 多个独立文件夹 | 一个完整项目 |

---

## 🎯 实际开发建议

### 对于你们的合金弹头项目：

```bash
# 1. 把mem_A和mem_B的代码合并到主项目
# 2. 以后在主项目上创建分支开发
git checkout -b feature/player-attack
# 修改 合金弹头/src/ 下的文件
git commit -m "实现玩家攻击"
git push origin feature/player-attack

# 3. 通过Pull Request合并到main
```

### 学习路径：

1. **当前阶段**：继续用独立文件夹，但理解Git分支的概念
2. **下一步**：尝试在同一个项目上创建分支开发
3. **最终目标**：使用Git分支进行真正的团队协作

---

> 文档创建时间：2026-07-19  
> 基于合金弹头项目结构  
> 用于理解Git分支开发的真实流程
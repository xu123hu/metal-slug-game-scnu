# 🎮 合金弹头 - Metal Slug

> 基于 Java Swing 的经典合金弹头横版射击游戏，采用 MVC 架构开发。

---

## 📖 项目简介

本项目是华南师范大学软件学院的课程设计项目，使用 **Java Swing** 复刻经典街机游戏《合金弹头》。游戏包含完整的玩家操作、敌人AI、子弹系统、爆炸特效、关卡流程等核心功能。

### 🎯 核心特性

- ✅ **MVC 架构**：模型-视图-控制器三层分离，代码清晰易维护
- ✅ **玩家系统**：移动、跳跃、蹲下、射击、刀攻击、胜利/死亡动画
- ✅ **敌人系统**：普通敌人、持刀敌人、BOSS，具有独立 AI
- ✅ **子弹系统**：玩家子弹、敌人子弹、碰撞检测
- ✅ **爆炸特效**：子弹爆炸、炸弹爆炸动画
- ✅ **关卡系统**：多关卡切换、滚动背景、难度递增
- ✅ **飞机轰炸**：空中飞机投弹、炸弹下落动画
- ✅ **人质系统**：被绑人质、解救机制
- ✅ **HUD 界面**：血量显示、关卡信息、BOSS 血条
- ✅ **音效系统**：背景音乐、射击/爆炸音效

---

## 🏗️ 项目结构

```
合金弹头开发完整方案/
├── README.md                          # 本文件
├── Git开发实战教程.md                   # Git 使用教程
├── 成员A-核心战斗开发指南.md            # 核心战斗开发文档
├── 成员B-关卡环境UI开发指南.md          # 关卡环境开发文档
│
├── MVC游戏开发框架/                     # 基础 MVC 框架
│   ├── src/com/tedu/                  # 源代码
│   │   ├── controller/                # 控制层
│   │   ├── element/                   # 元素层（Model）
│   │   ├── game/                      # 程序入口
│   │   ├── manager/                   # 管理层
│   │   ├── show/                      # 视图层（View）
│   │   └── text/                      # 配置文件
│   └── image/                         # 图片资源
│
├── mem_A/                             # 成员A - 核心战斗模块
│   ├── src/com/tedu/                  # 战斗相关源码
│   │   ├── element/                   # Player, Enemy, Bullet, Explosion
│   │   └── manager/                   # AnimationLoader, ElementManager
│   └── image/                         # 战斗素材
│
├── mem_B/                             # 成员B - 关卡环境UI模块
│   ├── src/com/tedu/                  # 关卡相关源码
│   │   ├── element/                   # Background, Plane, Bomb, Boss, Hostage
│   │   ├── controller/                # LevelManager, GameListener
│   │   └── show/                      # HUD
│   └── image/                         # 关卡素材
│
├── 开发素材/                           # 共享游戏图片素材
│   ├── player/                        # 玩家动作帧
│   ├── enemy/                         # 敌人素材
│   ├── bullet/                        # 子弹图片
│   ├── explosion/                     # 爆炸动画
│   ├── boss/                          # BOSS 素材
│   ├── plane/                         # 飞机素材
│   ├── hostage/                       # 人质素材
│   └── background/                    # 背景图片
│
├── Metal-Slug-master/                 # 参考项目
│
└── 合金弹头图片素材/                   # 原始素材（备份）
```

---

## 🚀 快速开始

### 环境要求

- **JDK 8+**（推荐 JDK 17）
- **IDE**：Eclipse / IntelliJ IDEA / VS Code

### 编译运行

#### 方式一：命令行

```powershell
# 1. 进入项目目录
cd d:\合金弹头开发完整方案\MVC游戏开发框架

# 2. 生成源文件列表
Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName } | Out-File -FilePath sources.txt -Encoding UTF8

# 3. 编译
javac -encoding UTF-8 -d bin (Get-Content sources.txt)

# 4. 运行
java -cp bin com.tedu.game.GameStart
```

#### 方式二：IDE

1. 导入项目到 IDE
2. 设置 JDK 版本
3. 运行 `com.tedu.game.GameStart.main()`

---

## 🎮 操作说明

### 玩家操作

| 按键 | 功能 |
|------|------|
| `W` / `↑` | 向上射击 |
| `A` / `←` | 向左移动 |
| `S` / `↓` | 蹲下 |
| `D` / `→` | 向右移动 |
| `空格` | 跳跃 |
| `J` | 刀攻击（近战） |
| `K` | 射击（远程） |
| `L` | 手雷（未实现） |
| `P` | 暂停 |
| `O` | 继续 |

---

## 🧩 MVC 架构说明

### Model（模型层）

| 类名 | 职责 |
|------|------|
| `ElementObj` | 游戏元素抽象基类，定义坐标、大小、图片、状态等 |
| `ElementManager` | 元素管理器（单例），统一管理所有游戏元素 |
| `GameElement` | 元素类型枚举：PLAY, ENEMY, BOSS, MAPS, DIE |
| `GameLoad` | 资源加载器：图片、对象映射、地图 |

### View（视图层）

| 类名 | 职责 |
|------|------|
| `GameJFrame` | 游戏窗体：设置窗口属性、注入组件 |
| `GameMainJPanel` | 主面板：多线程绘制、相机偏移 |

### Controller（控制层）

| 类名 | 职责 |
|------|------|
| `GameListener` | 键盘监听：捕获玩家输入 |
| `GameThread` | 游戏主线程：加载→运行→回收循环 |
| `LevelManager` | 关卡管理：关卡切换、相机控制 |

---

## 👥 团队分工

### 成员 A - 核心战斗与元素动画

**负责模块：**
- 玩家（Player）：移动、跳跃、蹲下、射击、刀攻击
- 敌人（Enemy）：普通敌人、持刀敌人 AI
- 子弹系统：玩家子弹、敌人子弹
- 爆炸特效：命中/轰炸爆炸动画
- 动画加载器：多帧动画序列加载

**关键文件：**
- `element/Player.java`
- `element/Enemy.java`
- `element/KnifeEnemy.java`
- `element/Bullet.java`
- `element/Explosion.java`
- `manager/AnimationLoader.java`

### 成员 B - 关卡、环境、UI 与流程

**负责模块：**
- 关卡系统：多关卡切换、难度递增
- 滚动背景：根据相机偏移绘制
- 飞机轰炸：空中飞机投弹
- BOSS 系统：BOSS AI、技能、血条
- 人质系统：被绑人质、解救机制
- HUD 界面：血量、关卡信息显示
- 音效系统：背景音乐、音效播放

**关键文件：**
- `element/Background.java`
- `element/Plane.java`
- `element/Bomb.java`
- `element/Boss.java`
- `element/Hostage.java`
- `controller/LevelManager.java`
- `show/HUD.java`
- `manager/SoundManager.java`

---

## 📁 配置文件说明

| 文件 | 说明 |
|------|------|
| `GameData.pro` | 单张静态图片资源配置 |
| `animation.pro` | 多帧动画序列配置 |
| `obj.pro` | 元素类反射映射配置 |
| `5.map` | 地图配置文件 |
| `level1.pro` ~ `level6.pro` | 各关卡配置 |

---

## 🎨 素材说明

### 玩家素材（`开发素材/player/`）

| 动作 | 帧数 | 说明 |
|------|------|------|
| stand | 11 帧 | 站立待机 |
| run | 23 帧 | 跑步移动 |
| shoot | 8 帧 | 普通射击 |
| shoot_up | 8 帧 | 向上射击 |
| jump | 6 帧 | 跳跃动作 |
| crouch | - | 蹲下站立 |
| crouch_shoot | 8 帧 | 蹲下射击 |
| knife | 8 帧 | 刀攻击 |
| die | - | 死亡动画 |
| victory | - | 胜利动画 |

### 敌人素材（`开发素材/enemy/`）

| 类型 | 说明 |
|------|------|
| scientist | 普通敌人（科学家） |
| zombie | 持刀敌人（僵尸） |

---

## 🔧 开发指南

### 添加新元素

1. 继承 `ElementObj` 基类
2. 实现 `showImage()`、`move()`、`attack()` 等方法
3. 在 `obj.pro` 中注册类名
4. 在 `GameData.pro` 或 `animation.pro` 中配置资源

### 添加新关卡

1. 创建 `levelN.pro` 配置文件
2. 在 `LevelManager` 中添加关卡逻辑
3. 配置敌人生成点、背景、BOSS 等

---

## 📚 相关文档

- [Git 开发实战教程](Git开发实战教程.md)
- [成员A - 核心战斗开发指南](成员A-核心战斗开发指南.md)
- [成员B - 关卡环境UI开发指南](成员B-关卡环境UI开发指南.md)
- [MVC 框架使用说明](MVC游戏开发框架/README.md)
- [素材清单](开发素材/清单.md)

---

## 📝 更新日志

### 2026-07-19
- 完成 MVC 框架搭建
- 实现玩家核心战斗系统
- 实现敌人 AI 系统
- 实现子弹与爆炸系统
- 实现关卡流程系统
- 添加 Git 开发教程

---

## 📄 许可证

本项目为华南师范大学软件学院课程设计项目，仅供学习交流使用。

---

## 🙏 致谢

- 参考项目：[Metal-Slug](https://github.com/amidos96/Metal-Slug)
- 图片素材来源：合金弹头系列游戏
- 开发框架：基于老师提供的 MVC 游戏开发框架

---

> 项目地址：https://github.com/xu123hu/metal-slug-game-scnu

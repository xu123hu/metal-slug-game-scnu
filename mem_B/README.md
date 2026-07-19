# 成员 B — 关卡、环境、UI 与流程

> 负责关卡管理、滚动背景、BOSS、人质、飞机、HUD、暂停菜单、游戏流程控制。

---

## 文件清单（18 个 Java 文件）

| 包 | 文件 | 说明 |
|---|---|---|
| `controller/` | `LevelManager.java` | 关卡管理器：关卡配置、相机偏移、敌人生成、关卡切换 |
| `controller/` | `GameListener.java` | 输入监听：键盘（WASD/空格/Shift/E/ESC/R）+ 鼠标射击 |
| `controller/` | `GameThread.java` | 游戏主线程：游戏循环、碰撞检测、胜负判定、暂停 |
| `element/` | `ElementObj.java` | 游戏元素基类（共享，来自 A） |
| `element/` | `Background.java` | 滚动背景（根据相机偏移绘制） |
| `element/` | `Boss.java` | BOSS：移动、攻击、血量 |
| `element/` | `Hostage.java` | 人质：被绑→获救→逃跑 |
| `element/` | `Plane.java` | 飞机（直升机）：飞行并投弹 |
| `element/` | `Bomb.java` | 炸弹：下落、碰撞、触发爆炸 |
| `manager/` | `ElementManager.java` | 元素管理器（共享，来自 A） |
| `manager/` | `GameElement.java` | 共享枚举（共享，来自 A） |
| `manager/` | `GameLoad.java` | 资源加载器：加载对象、动画、图片、关卡 |
| `manager/` | `SoundManager.java` | 音效管理器（可选） |
| `game/` | `GameStart.java` | 程序入口（共享框架骨架） |
| `show/` | `GameJFrame.java` | 主窗口（共享框架骨架） |
| `show/` | `GameMainJPanel.java` | 游戏主面板（共享框架骨架） |
| `show/` | `UIManager.java` | **UI 管理器**：主菜单、关卡选择、暂停菜单、Game Over 界面 |
| `show/` | `HUD.java` | HUD：血量条、关卡提示、BOSS 血条 |

## 资源文件

```
image/
├── background/      ← 滚动背景（backimage.jpg / backimage1.gif）
├── boss/            ← BOSS 动画帧
├── hostage/         ← 人质动画帧
├── plane/           ← 飞机素材
├── bomb/            ← 炸弹素材
├── bullet/          ← 子弹图片
├── enemy/           ← 敌人素材
├── explosion/       ← 爆炸动画帧
└── player/          ← 玩家素材

src/com/tedu/text/
├── level1.pro ~ level6.pro  ← 关卡配置（B 负责）
├── animation.pro    ← 动画序列配置
├── GameData.pro     ← 单张静态图片注册
├── obj.pro          ← 元素类反射映射
└── 5.map            ← 地图配置
```

## 编译运行

```powershell
cd d:\合金弹头开发完整方案\合金弹头B成员
Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName } | Out-File -FilePath sources.txt -Encoding UTF8
javac -encoding UTF-8 -d bin (Get-Content sources.txt)
java -cp bin com.tedu.game.GameStart
```

## 与成员 A 的接口

| B 使用 | A 提供 |
|---|---|
| `ElementObj` 基类 | Background/Boss/Hostage/Plane/Bomb 继承此类 |
| `ElementManager` | LevelManager/HUD 通过此类获取游戏元素 |
| `GameElement` 枚举 | 扩展新枚举值（BOSS/HOSTAGE/PLANE 等） |
| `AnimationLoader` | 加载 BOSS/飞机/人质动画 |
| `Player` | GameThread/HUD 读取玩家状态（hp、方向等） |
| `Enemy` / `KnifeEnemy` | LevelManager 生成敌人 |

## UI 功能说明

| 界面 | 快捷键 | 功能 |
|---|---|---|
| 主菜单 | W/S 选择, Enter 确认, ESC 退出 | 开始游戏 / 选关 / 退出 |
| 关卡选择 | 方向键/WASD 选择, Enter 进入, ESC 返回 | 6 个关卡可选 |
| 游戏中 | ESC 暂停 | 暂停/继续 |
| 暂停菜单 | W/S 选择, Enter 确认, ESC 继续 | 继续游戏 / 返回主菜单 |
| Game Over | R 重新开始, ESC 返回菜单, W/S+Enter 选择 | 重新开始 / 返回主菜单 |

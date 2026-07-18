# 成员 A — 核心战斗与元素动画

> 负责玩家、敌人、子弹、爆炸等核心战斗元素的开发。

---

## 文件清单（14 个 Java 文件）

| 包 | 文件 | 说明 |
|---|---|---|
| `element/` | `ElementObj.java` | 游戏元素基类（模板方法） |
| `element/` | `Player.java` | 玩家：移动、跳跃、蹲下、射击、刀、动画状态机 |
| `element/` | `Enemy.java` | 普通敌人（Scientist 素材）：巡逻、射击、死亡 |
| `element/` | `KnifeEnemy.java` | 持刀敌人（Zombie 素材）：近战挥击 |
| `element/` | `Bullet.java` | 子弹基类 |
| `element/` | `PlayerBullet.java` | 玩家子弹 |
| `element/` | `EnemyBullet.java` | 敌人子弹 |
| `element/` | `Explosion.java` | 爆炸特效动画 |
| `manager/` | `AnimationLoader.java` | 多帧动画加载器（缓存、自然排序） |
| `manager/` | `ElementManager.java` | 元素管理器（单例，按类型存储） |
| `manager/` | `GameElement.java` | 共享枚举（元素类型定义） |
| `game/` | `GameStart.java` | 程序入口（共享框架骨架） |
| `show/` | `GameJFrame.java` | 主窗口（共享框架骨架） |
| `show/` | `GameMainJPanel.java` | 游戏主面板（绘制+相机偏移） |

## 资源文件

```
image/
├── player/          ← 玩家所有动作帧（stand/run/shoot/jump/crouch/knife/die/victory）
├── enemy/           ← 敌人素材（scientist/zombie）
├── bullet/          ← 子弹图片
└── explosion/       ← 爆炸动画帧

src/com/tedu/text/
├── animation.pro    ← 动画序列配置（玩家/敌人/子弹）
├── GameData.pro     ← 单张静态图片注册
├── obj.pro          ← 元素类反射映射
└── 5.map            ← 地图配置
```

## 编译运行

```powershell
cd d:\合金弹头开发完整方案\mem_A
Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName } | Out-File -FilePath sources.txt -Encoding UTF8
javac -encoding UTF-8 -d bin (Get-Content sources.txt)
java -cp bin com.tedu.game.GameStart
```

## 与成员 B 的接口

| A 提供 | B 使用 |
|---|---|
| `ElementObj` 基类 | B 的 Background/Boss/Hostage/Plane/Bomb 继承此类 |
| `ElementManager` | B 的 LevelManager/HUD 通过此类获取游戏元素 |
| `GameElement` 枚举 | B 扩展新枚举值（BOSS/HOSTAGE/PLANE 等） |
| `AnimationLoader` | B 加载 BOSS/飞机/人质动画 |
| `Player` | B 的 GameThread/HUD 读取玩家状态 |
| `Enemy` / `KnifeEnemy` | B 的 LevelManager 生成敌人 |

# 合金弹头游戏开发方案（MVC 架构）

> 基于 `D:\ScnuGame\合金弹头开发完整方案\MVC游戏开发框架` 进行二次开发，2 人团队协作，使用 Git 托管。

---

## 一、项目目标与范围

### 1.1 目标
开发一款 2D 横版射击游戏，玩法参考《合金弹头》系列：
- 玩家操控角色在地面区域移动、跳跃、蹲下、射击。
- 敌人自动移动并随机射击。
- 飞机空中随机轰炸。
- 6 个关卡（2 张背景图 × 每图 3 关），第 3 关和第 6 关为 BOSS 关并解救人质。
- 完整的 HUD（血量、关卡、BOSS 血量、设置/退出按钮）。

### 1.2 核心玩法摘要
- **操作**：WASD 移动、空格跳跃、Shift 蹲下、鼠标左键射击。
- **移动范围**：窗口底部约 1/4 区域为地面，玩家可在此区域内上下左右移动（伪 3D）。
- **关卡**：窗口宽度为单张背景图的 1/3，6 关对应两张背景图。每关至少 5 名随机敌人。
- **过关条件**：消灭本关全部敌人后，玩家移动到右边界触发闪烁切换下一关。
- **BOSS 关**：第 3、6 关出现 BOSS，BOSS 追击玩家并释放技能；BOSS 死亡后解救人质（1 秒），人质向右跑出窗口即成功。
- **飞机轰炸**：随关卡提升，炸弹下落速度和数量增加。

---

## 二、资源现状分析

### 2.1 图片资源
已存放于 `D:\ScnuGame\合金弹头开发完整方案\合金弹头图片素材\合金弹头\images\`，共约 683 张：

| 目录 | 内容 | 数量/备注 |
|---|---|---|
| `plays/` | 玩家动作：stand、run、attack、jump_body、jump_leg、squat_stand、squat_run、knife | 多方向、多帧 |
| `plays/play/left/up/` `plays/play/right/up/` | 玩家朝上射击（左/右朝向） | 各 3 帧 |
| `Enemy/R/` `Enemy/L/` | 敌人右/左朝向：run、attack、stand、die | 含不同武器编号（000/100/200） |
| `Enemy/R/Enemy_bom/` `Enemy/R/sca/` | 敌人炮弹/投掷物、挥刀敌人 | 子目录 |
| `Enemy/boss_lv/` | BOSS 动作帧（打00~打120 等） | 大量帧 |
| `boss/D_boss (1~16).png` | BOSS 待机/移动帧 | 16 帧 |
| `子弹/` | 各类子弹：bullet00~bullet51、bomb、boss_bomb、plane_bomb、feitingBomb | 多种武器/炸弹 |
| `爆炸/` | 爆炸特效：bomb_bang、fire、feitingExp | 多帧 |
| `飞机/` | 飞机飞行帧、plane_fly | 多帧 |
| `人质/` | 人质被绑/解救动作：oder0~oder37 | 多帧 |
| `背景/` | backimage.jpg（4234×560）、backimage1.gif | 2 张长背景 |

### 2.2 关键尺寸
- 背景图 `backimage.jpg`：4234 × 560 像素。
- 单关窗口宽度建议为 **1411 像素**（背景图 1/3），窗口高度建议 **560 像素**（与背景同高），或按比例缩放。
- 地面区域：窗口底部约 1/4，即 y ≈ 420 ~ 560 范围。

### 2.3 音乐资源
`music/` 目录含 MP3/WAV，可用于射击、爆炸、死亡、BOSS 战、背景音乐。

---

## 三、MVC 架构设计

### 3.1 包结构
```
src/com/tedu/
├── controller/          # 控制层
│   ├── GameListener.java       # 键盘+鼠标监听（扩展）
│   ├── GameThread.java         # 游戏主循环、关卡流程
│   └── LevelManager.java       # 关卡切换、相机滚动（新增）
├── element/             # 模型层：元素基类与具体元素
│   ├── ElementObj.java         # 框架基类（保留）
│   ├── Player.java             # 玩家（新增）
│   ├── Enemy.java              # 普通敌人（新增）
│   ├── KnifeEnemy.java         # 持刀敌人（新增）
│   ├── Boss.java               # BOSS（新增）
│   ├── Bullet.java             # 子弹基类（新增）
│   ├── PlayerBullet.java       # 玩家子弹（新增）
│   ├── EnemyBullet.java        # 敌人子弹（新增）
│   ├── Plane.java              # 飞机（新增）
│   ├── Bomb.java               # 炸弹（新增）
│   ├── Explosion.java          # 爆炸特效（新增）
│   ├── Hostage.java            # 人质（新增）
│   └── Background.java         # 滚动背景（新增）
├── manager/             # 模型层：管理器
│   ├── ElementManager.java     # 元素管理器（保留）
│   ├── GameElement.java        # 元素枚举（扩展）
│   ├── GameLoad.java           # 资源加载器（扩展）
│   └── AnimationLoader.java    # 动画序列加载器（新增）
├── show/                # 视图层
│   ├── GameJFrame.java         # 窗体（保留，改尺寸/标题）
│   ├── GameMainJPanel.java     # 主面板（扩展 HUD 绘制）
│   └── HUD.java                # 血量/关卡/Boss 血条（新增）
├── game/
│   └── GameStart.java          # 程序入口（保留）
└── text/                # 配置文件
    ├── GameData.pro            # 图片资源键值对
    ├── obj.pro                 # 元素类反射映射
    ├── animation.pro           # 动画序列配置（新增）
    └── level*.pro              # 关卡敌人/人质配置（新增）
```

### 3.2 核心类职责

#### Model
| 类 | 职责 |
|---|---|
| `ElementObj` | 所有元素的抽象基类，定义坐标、大小、图片、生命状态、碰撞、动画帧索引。 |
| `ElementManager` | 单例，存储所有元素。 |
| `GameElement` | 枚举：`BACKGROUND, PLAYER, ENEMY, KNIFE_ENEMY, BOSS, PLAYER_BULLET, ENEMY_BULLET, PLANE, BOMB, EXPLOSION, HOSTAGE, UI_HUD`。 |
| `GameLoad` | 加载图片、对象映射、关卡配置、动画配置。 |
| `AnimationLoader` | 根据配置加载一组图片，返回 `List<ImageIcon>` 或 `Map<State, List<ImageIcon>>`。 |
| `LevelManager` | 管理当前关卡、相机偏移、关卡切换逻辑。 |

#### View
| 类 | 职责 |
|---|---|
| `GameJFrame` | 设置窗口尺寸 1411×560（或等比例缩放），绑定面板、监听、线程。 |
| `GameMainJPanel` | 绘制所有元素，绘制 HUD，按 GameElement 顺序分层绘制。 |
| `HUD` | 绘制血量条、关卡号、BOSS 血条、设置按钮。 |

#### Controller
| 类 | 职责 |
|---|---|
| `GameListener` | 监听 WASD、空格、Shift、鼠标左键，将输入同步到 Player 状态。 |
| `GameThread` | 主循环：加载 → 运行（元素自动化、碰撞检测、相机更新、关卡判定）→ 回收。 |

---

## 四、动画系统设计

### 4.1 设计原则
- 每个元素拥有多个**状态**（State），每个状态对应一组**动画帧**（List<ImageIcon>）。
- 每帧根据 `gameTime` 或内部计时器切换图片，实现连贯动作。
- 方向（LEFT/RIGHT/UP/DOWN）也作为状态的一部分。

### 4.2 推荐状态定义
以玩家为例：
```java
public enum PlayerState {
    STAND_RIGHT, STAND_LEFT,
    RUN_RIGHT, RUN_LEFT,
    ATTACK_RIGHT, ATTACK_LEFT,
    ATTACK_UP_RIGHT, ATTACK_UP_LEFT,
    JUMP_RIGHT, JUMP_LEFT,
    SQUAT_RIGHT, SQUAT_LEFT,
    SQUAT_RUN_RIGHT, SQUAT_RUN_LEFT,
    KNIFE_RIGHT, KNIFE_LEFT,
    DIE
}
```

### 4.3 动画配置示例（animation.pro）
```properties
# 键名规范：元素_动作_方向=图片前缀,起始,结束
player_stand_R=plays/stand,0,1
player_run_R=plays/run,0,8
player_attack_R=plays/attack,0,4
player_jump_R=plays/jump_body,0,7
player_squat_R=plays/squat_stand,0,1
player_knife_R=plays/knife,0,3

enemy_run_R=Enemy/R/enemy_run,0,4
enemy_attack_R=Enemy/R/enemy_attack,0,4
enemy_stand_R=Enemy/R/enemy_stand,0,2
enemy_die_R=Enemy/R/enemy_die,0,4

boss_idle=boss/D_boss,1,16
plane_fly=飞机/plane_fly,0,3
bomb_fall=子弹/plane_bomb,0,3
explosion=爆炸/bomb_bang,0,16
hostage_tied=人质/oder,0,10
hostage_run=人质/oder,20,30
```

> 注：具体帧数需根据实际图片重新核对；文件名带空格的建议先重命名。

### 4.4 AnimationLoader 伪代码
```java
public class AnimationLoader {
    // 缓存：key -> List<ImageIcon>
    private static Map<String, List<ImageIcon>> cache = new HashMap<>();

    public static List<ImageIcon> load(String prefix, int start, int end) {
        String key = prefix + "_" + start + "_" + end;
        if (cache.containsKey(key)) return cache.get(key);
        List<ImageIcon> list = new ArrayList<>();
        for (int i = start; i <= end; i++) {
            list.add(new ImageIcon(prefix + i + ".png"));
        }
        cache.put(key, list);
        return list;
    }
}
```

---

## 五、关卡与相机系统设计

### 5.1 关卡数据
- 每张背景图 4234×560，分为 3 关，每关宽度 1411。
- 第 1~3 关使用 `backimage.jpg`；第 4~6 关使用 `backimage1.gif`。
- 关卡配置 `level1.pro` ~ `level6.pro`：
  ```properties
  enemyCount=5
  enemyTypes=Enemy/R/enemy_run,Enemy/R/enemy_attack
  hasBoss=false
  hasHostage=false
  planeInterval=200
  planeBombSpeed=2
  ```

### 5.2 相机/滚动逻辑
- 游戏开始时相机位于关卡最左端（offsetX = 0），画面闪烁后人质出现在右侧。
- 镜头缓慢向左滚动（offsetX 增加），将玩家生成在窗口左侧。
- 玩家可自由移动，但受地面区域和窗口边界限制。
- 消灭全部敌人后，玩家移动到右边界（offsetX 接近关卡宽度）触发下一关。

### 5.3 关卡切换流程
1. 触发切换 → 屏幕闪烁（白屏/黑屏 300ms）。
2. 清空当前敌人、子弹、飞机、炸弹。
3. 加载下一关背景、敌人配置。
4. 若当前关卡为 3 或 6，生成 BOSS 和人质。
5. 重置相机 offsetX = 0，玩家回到左侧出生点。

---

## 六、元素类设计要点

### 6.1 Player
- 属性：hp、maxHp、state、direction、onGround、isSquat、isAttacking、attackCooldown、jumpVelocity。
- 键盘映射：
  - W/S：在地面区域内上下移动。
  - A/D：左右移动。
  - 空格：跳跃（离地期间不能二段跳）。
  - Shift：蹲下（移动速度降低，可蹲下射击/移动）。
  - 鼠标左键：射击，子弹方向根据鼠标位置计算（水平、斜上、斜下）。
- 动画切换：根据 state + direction 切换帧序列。

### 6.2 Enemy
- 属性：hp、weaponType、state、direction、moveSpeed、attackRange、fireCooldown、burstCount。
- AI：
  1. 随机选择目标点移动。
  2. 停止后举枪进入攻击状态。
  3. 连发 1~5 发子弹。
  4. 继续移动。
- 不同 weaponType 射出不同 Bullet 子类，伤害不同。

### 6.3 KnifeEnemy
- 继承 Enemy 或单独实现。
- 不断挥刀，碰撞玩家即扣血。

### 6.4 Boss
- 属性：hp、maxHp、state、direction、skillCooldown。
- AI：
  - 追踪玩家，根据玩家位置转身。
  - 随机释放技能（近战/远程）。
  - 头顶显示血条。

### 6.5 Bullet
- 属性：damage、speed、direction、owner（PLAYER/ENEMY）。
- 移动：直线飞行，出界或碰撞后销毁。

### 6.6 Plane
- 属性：speed、direction、dropInterval。
- 行为：从屏幕一侧飞入，定时投下 Bomb。

### 6.7 Bomb
- 属性：speed、damage。
- 行为：垂直下落，落地/碰撞后生成 Explosion 并销毁。

### 6.8 Explosion
- 行为：播放一次爆炸动画后销毁。

### 6.9 Hostage
- 状态：被绑（播放被绑动画）、解救中（1 秒进度条）、逃跑（向右跑出窗口）。
- 触发：玩家靠近 BOSS 死亡后的人质，停留 1 秒完成解救。

### 6.10 Background
- 属性：level、offsetX、image。
- 行为：根据 LevelManager 的 offsetX 绘制对应背景区域。

---

## 七、碰撞与伤害系统

### 7.1 碰撞分组
| A | B | 结果 |
|---|---|---|
| PlayerBullet | Enemy | 敌人扣血，子弹销毁；敌人 hp=0 时死亡。 |
| PlayerBullet | Boss | BOSS 扣血，更新 BOSS 血条。 |
| EnemyBullet | Player | 玩家扣血（根据武器类型），子弹销毁。 |
| Bomb | Player/Ground | 生成 Explosion，范围伤害玩家。 |
| KnifeEnemy | Player | 玩家扣血。 |
| BossSkill | Player | 玩家扣血。 |
| Player | Hostage | 开始解救倒计时。 |

### 7.2 伤害值建议
| 伤害源 | 伤害 |
|---|---|
| 玩家手枪 | 20 |
| 玩家特殊武器 | 40 |
| 普通敌人子弹 | 10 |
| 炮弹类子弹 | 30 |
| 飞机炸弹 | 25 |
| 刀敌人挥击 | 15 |
| BOSS 技能 | 20~40 |

### 7.3 血量设置
- 玩家：100 HP。
- 普通敌人：100 HP（被击中 5 次死亡，玩家手枪 20 伤害）。
- BOSS：500~1000 HP。

---

## 八、2 人任务分配

### 8.1 分工原则
- **按功能模块拆分**，接口清晰，减少合并冲突。
- **共享文件**由两人先协商定义，再各自实现。
- 每人负责一个可独立编译测试的模块。

### 8.2 任务划分

#### 成员 A：核心战斗与元素动画
负责所有**可战斗元素**及其动画、碰撞、伤害逻辑。

| 任务 | 说明 |
|---|---|
| 搭建动画系统 | `AnimationLoader.java` + `animation.pro` 设计。 |
| 玩家 Player | 移动、跳跃、蹲下、射击、近战、状态机、动画。 |
| 敌人 Enemy | 普通敌人 AI、随机武器、连发射击、死亡。 |
| 持刀敌人 KnifeEnemy | 挥刀、碰撞伤害。 |
| 子弹系统 | `Bullet`、`PlayerBullet`、`EnemyBullet`、不同武器伤害。 |
| 爆炸 Explosion | 爆炸动画、范围伤害。 |
| 碰撞检测扩展 | 与成员 B 协商后在 `GameThread` 中接入。 |

#### 成员 B：关卡、环境、UI 与流程
负责**关卡流程、相机、环境元素、HUD、音效接入**。

| 任务 | 说明 |
|---|---|
| 关卡管理 LevelManager | 关卡切换、相机滚动、背景切片、关卡配置。 |
| 背景 Background | 根据 offsetX 绘制长背景。 |
| 飞机 Plane + 炸弹 Bomb | 飞行、投弹、炸弹下落、爆炸触发。 |
| BOSS Boss | BOSS AI、技能、血条、转身。 |
| 人质 Hostage | 被绑/解救/逃跑动画与逻辑。 |
| HUD | 玩家血量、关卡号、BOSS 血条、设置按钮。 |
| 输入扩展 | `GameListener` 增加鼠标监听、WASD/Shift/Space。 |
| 音效 | 背景音乐、射击、爆炸、死亡音效接入。 |

### 8.3 共享文件与接口
以下文件需要两人共同遵守，**修改前必须沟通**：
1. `GameElement.java`：元素枚举。
2. `ElementObj.java`：基类方法签名（如增加 `getCurrentImage()`、`setState()` 等）。
3. `GameLoad.java`：资源加载方法扩展。
4. `GameThread.java`：主循环结构、碰撞调用顺序。
5. `GameListener.java`：输入事件分发。
6. `GameMainJPanel.java`：绘制顺序。
7. `obj.pro` / `GameData.pro`：键名规范。
8. `animation.pro`：动画配置格式。

---

## 九、Git 协作规范

### 9.1 仓库初始化
1. 在 `D:\ScnuGame\合金弹头开发完整方案\MVC游戏开发框架` 目录初始化 Git：
   ```bash
   git init
   git add .
   git commit -m "init: MVC framework base"
   ```
2. 两人在各自本地克隆/同步仓库。

### 9.2 分支策略
- `main`：稳定可运行版本，只有里程碑合并时才推送。
- `dev`：日常开发分支，两人从 `dev` 切出功能分支。
- 功能分支命名：
  - 成员 A：`feature/A-player-enemy`
  - 成员 B：`feature/B-level-ui`

### 9.3 提交规范
```
<type>: <简短描述>

<body>

type 类型：
- feat: 新功能
- fix: 修复
- docs: 文档
- refactor: 重构
- asset: 图片/音效资源
```

### 9.4 合并流程
1. 个人完成功能后，先本地编译运行通过。
2. 切换 `dev` 并拉取最新代码：
   ```bash
   git checkout dev
   git pull
   ```
3. 合并个人分支到 `dev`：
   ```bash
   git merge feature/A-player-enemy
   ```
4. 解决冲突（重点在共享文件）。
5. 编译运行，确认无问题后 push `dev`。
6. 里程碑（如完成一关可玩 Demo）由 `dev` 合并到 `main`。

### 9.5 防冲突约定
- **不直接修改对方负责的类**；如需修改，先沟通。
- 共享文件修改时，在群里/文档中提前声明。
- 图片资源命名统一使用英文/拼音，避免空格和特殊字符。
- 配置文件的键名统一为小写 + 下划线。

---

## 十、开发里程碑

| 阶段 | 目标 | 负责 |
|---|---|---|
| M1 | 搭建动画系统，玩家可移动、跳跃、射击，能显示基本动画。 | A |
| M2 | 敌人随机移动、射击，玩家子弹可击杀敌人。 | A |
| M3 | 关卡背景滚动、相机跟随、关卡切换。 | B |
| M4 | 飞机轰炸、爆炸特效、玩家受伤扣血。 | B |
| M5 | BOSS 关、人质解救、HUD 完整。 | A+B |
| M6 | 整合测试、音效、bug 修复、最终合并到 main。 | A+B |

---

## 十一、成员 A 详细开发指南

### 11.1 负责模块
- `AnimationLoader.java`
- `Player.java`
- `Enemy.java`
- `KnifeEnemy.java`
- `Bullet.java` / `PlayerBullet.java` / `EnemyBullet.java`
- `Explosion.java`
- 协助 `GameThread` 碰撞检测

### 11.2 开发顺序

#### 第 1 步：动画加载器
1. 创建 `src/com/tedu/manager/AnimationLoader.java`。
2. 实现 `loadSequence(String prefix, int start, int end)`，返回 `List<ImageIcon>`。
3. 支持缓存，避免重复加载。
4. 处理文件不存在时返回占位图或打印错误。

#### 第 2 步：整理玩家图片
1. 将 `plays/` 下图片按动作分组，确认每个动作的方向和帧数。
2. 在 `animation.pro` 中定义玩家动画键，例如：
   ```properties
   player_stand_R=plays/stand,0,1
   player_run_R=plays/run,0,8
   player_attack_R=plays/attack,0,4
   player_jump_R=plays/jump_body,0,7
   player_squat_R=plays/squat_stand,0,1
   player_knife_R=plays/knife,0,3
   ```
3. 注意：`stand0.png` `stand1.png` 是 2 帧；`run01.png` 等需确认实际帧数后修改配置。

#### 第 3 步：Player 类
1. 创建 `src/com/tedu/element/Player.java`，继承 `ElementObj`。
2. 定义状态枚举 `PlayerState` 和方向 `Direction`。
3. `createElement(String str)` 解析初始坐标，例如 `"100,450"`。
4. `keyClick(boolean bl, int key)`：
   - W/S/A/D：设置移动状态。
   - 空格：触发跳跃（若不在空中）。
   - Shift：设置蹲下状态。
5. `move()`：根据方向键和蹲下状态更新坐标，限制在地面区域。
6. `updateImage()`：根据当前 state + direction 从 `AnimationLoader` 取对应帧，并按计时切换。
7. `add(long gameTime)`：处理射击冷却，生成 `PlayerBullet`。
8. `showElement(Graphics g)`：绘制当前帧图片。

#### 第 4 步：子弹类
1. `Bullet` 基类：damage、speed、owner、direction。
2. `PlayerBullet`：水平/斜向飞行，碰撞敌人后销毁。
3. `EnemyBullet`：水平飞行，碰撞玩家后销毁。
4. 子弹图片从 `子弹/` 目录加载。

#### 第 5 步：Enemy 类
1. 创建 `Enemy.java` 继承 `ElementObj`。
2. 属性：hp、state、direction、moveSpeed、attackTimer、burstCount。
3. AI 状态机：
   - `MOVE`：随机移动。
   - `ATTACK`：停止并播放攻击动画，连发子弹。
4. `createElement(String str)` 解析位置、武器类型。
5. 动画：run、attack、stand、die。

#### 第 6 步：KnifeEnemy
1. 可继承 `Enemy` 或单独实现。
2. 只有 run/stand/attack/die，攻击为近战挥刀。
3. 碰撞玩家时造成伤害。

#### 第 7 步：Explosion
1. 创建 `Explosion.java`。
2. 播放 `爆炸/` 下的帧序列，结束后 `setLive(false)`。

#### 第 8 步：碰撞接入
1. 与成员 B 协商后，在 `GameThread` 中添加：
   - `playerBullets` vs `enemies`
   - `playerBullets` vs `boss`
   - `enemyBullets` vs `player`
   - `bombs` vs `player`
   - `knifeEnemies` vs `player`

### 11.3 自检清单
- [ ] 玩家 WASD、空格、Shift、鼠标左键都能响应。
- [ ] 玩家站立、跑动、攻击、跳跃、蹲下、刀动作动画连续。
- [ ] 子弹能飞出，击中敌人后敌人扣血、死亡。
- [ ] 敌人能随机移动、停下射击、死亡。
- [ ] 爆炸动画播放后自动消失。

---

## 十二、成员 B 详细开发指南

### 12.1 负责模块
- `LevelManager.java`
- `Background.java`
- `Plane.java`
- `Bomb.java`
- `Boss.java`
- `Hostage.java`
- `HUD.java`
- `GameListener` 鼠标/键盘扩展
- 音效接入

### 12.2 开发顺序

#### 第 1 步：窗口与关卡管理
1. 修改 `GameJFrame`：设置窗口大小为 **1411×560**（或按背景比例缩放）。
2. 创建 `LevelManager.java`：
   - 属性：`currentLevel`（1~6）、`cameraOffsetX`、`levelWidth`（1411）。
   - 方法：`nextLevel()`、`updateCamera()`、`getLevelBackground()`。
3. 创建 `Background.java`：
   - 根据 `cameraOffsetX` 绘制背景图的一部分。
   - 第 1~3 关使用 `backimage.jpg`，第 4~6 关使用 `backimage1.gif`。

#### 第 2 步：相机滚动
1. 游戏开始时 `cameraOffsetX = 0`。
2. 镜头缓慢向左滚动（增加 offsetX），直到玩家出现。
3. 玩家移动时，相机跟随玩家位置但不超过关卡边界。

#### 第 3 步：关卡配置与加载
1. 创建 `text/level1.pro` ~ `level6.pro`：
   ```properties
   background=images/背景/backimage.jpg
   enemyCount=5
   enemyTypes=enemy_run_R,enemy_attack_R
   hasBoss=false
   hasHostage=false
   planeInterval=200
   planeBombSpeed=2
   ```
2. 在 `GameLoad` 中扩展 `loadLevelConfig(int levelId)`。
3. `GameThread.gameLoad()` 中根据当前关卡加载配置并生成敌人。

#### 第 4 步：飞机与炸弹
1. `Plane.java`：
   - 从屏幕右侧或左侧进入，水平飞行。
   - 按 `dropInterval` 定时生成 `Bomb`。
2. `Bomb.java`：
   - 垂直下落，使用 `plane_bomb` 图片。
   - 落地或碰撞玩家后生成 `Explosion` 并销毁。
3. 随关卡提升，增加飞机出现频率和炸弹速度。

#### 第 5 步：BOSS
1. `Boss.java` 继承 `ElementObj`。
2. 使用 `boss/D_boss (1~16).png` 或 `Enemy/boss_lv/` 图片。
3. AI：
   - 根据玩家 x 坐标决定朝向（LEFT/RIGHT）。
   - 追击玩家，保持一定距离。
   - 技能冷却结束后释放技能（近战或远程子弹）。
4. BOSS 血条显示：在 `HUD` 中绘制。

#### 第 6 步：人质
1. `Hostage.java`：
   - 状态：TIED（被绑）、RESCUING（解救中）、RUNNING（逃跑）。
   - 出现在关卡最右侧。
   - BOSS 死亡后，玩家靠近 1 秒完成解救，人质向右跑出窗口。
2. 动画：被绑时播放 `oder0~oder10`，逃跑时播放 `oder20~oder30`。

#### 第 7 步：HUD
1. 创建 `HUD.java`。
2. 绘制：
   - 玩家血条（左上角）。
   - 关卡号（顶部中央）。
   - BOSS 血条（BOSS 头顶或顶部）。
   - 设置/退出按钮（右上角，可用 JButton 或绘制按钮区域）。

#### 第 8 步：输入扩展
1. 修改 `GameListener`：
   - 增加 `KeyEvent.VK_W/A/S/D/SHIFT/SPACE` 处理。
   - 实现 `MouseListener`，鼠标左键按下时通知 Player 射击。
   - 记录鼠标坐标，用于计算子弹方向。

#### 第 9 步：关卡切换
1. 在 `GameThread` 中检测：
   - 当前关卡敌人全部死亡。
   - 玩家到达右边界。
2. 触发闪烁效果（`GameMainJPanel` 中绘制白屏/黑屏）。
3. 调用 `LevelManager.nextLevel()` 加载下一关。

#### 第 10 步：音效
1. 使用 `javax.sound.sampled.Clip` 播放 WAV，使用第三方库或 JavaFX 播放 MP3。
2. 音效触发点：射击、爆炸、死亡、跳跃、BOSS 出现、背景音乐切换。

### 12.3 自检清单
- [ ] 窗口尺寸正确，背景按关卡正确显示。
- [ ] 相机会滚动，玩家不超出关卡边界。
- [ ] 飞机按关卡频率出现并投弹。
- [ ] BOSS 会追击玩家并释放技能，血条显示正常。
- [ ] 人质在 BOSS 死亡后可被解救并跑出窗口。
- [ ] 关卡切换有闪烁效果，敌人和子弹正确清空。
- [ ] HUD 显示血量、关卡、BOSS 血条。

---

## 十三、接口与规范总结

### 13.1 动画帧访问约定
所有需要动画的元素在 `updateImage()` 中按以下方式获取当前图片：
```java
List<ImageIcon> frames = AnimationLoader.load(animationKey);
this.setIcon(frames.get(frameIndex));
```

### 13.2 元素创建字符串约定
| 元素 | createElement 字符串格式 | 示例 |
|---|---|---|
| Player | `"x,y"` | `"100,450"` |
| Enemy | `"x,y,weaponType,direction"` | `"800,450,rifle,R"` |
| Bullet | `"x,y,direction,damage,speed"` | `"100,450,R,20,8"` |
| Plane | `"x,y,direction,dropInterval"` | `"900,50,L,150"` |
| Bomb | `"x,y,speed,damage"` | `"200,50,3,25"` |
| Hostage | `"x,y,bindType"` | `"1200,480,ground"` |

### 13.3 图片路径约定
- 图片统一放到项目根目录 `image/` 下。
- 避免空格，例如 `D_boss (1).png` 建议重命名为 `D_boss_1.png`。
- `GameData.pro` 中只注册单张图片；动画序列通过 `animation.pro` 管理。

---

## 十四、风险与应对

| 风险 | 应对 |
|---|---|
| 图片命名混乱导致动画加载失败 | 开发前先统一重命名并建立 `animation.pro`。 |
| 两人修改共享文件冲突 | 修改前声明，合并时优先保留接口定义。 |
| 动画帧率不一致 | 统一使用 `gameTime` 取模控制切换速度。 |
| 碰撞检测性能差 | 元素数量少时直接遍历；后期可按空间划分优化。 |
| 关卡切换状态残留 | 切换时清空 `ElementManager` 中除 BACKGROUND/PLAYER 外的所有元素。 |

---

## 十五、推荐下一步行动

1. 两人共同确认本方案， especially 共享文件和接口约定。
2. 初始化 Git 仓库并建立 `main` / `dev` 分支。
3. 成员 A 先实现 `AnimationLoader` 和 `Player` 基础移动动画。
4. 成员 B 先实现 `LevelManager` 和 `Background` 滚动。
5. 第一次合并目标：玩家能在第一关背景下移动、跳跃。

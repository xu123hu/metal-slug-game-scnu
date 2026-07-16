# 成员 A：核心战斗与元素动画开发指南

> 本指南面向智能体/开发者，按步骤实现合金弹头的玩家、敌人、子弹、爆炸等核心战斗元素。必须严格遵循 MVC 框架结构。

---

## 一、负责范围

| 模块 | 文件路径 | 说明 |
|---|---|---|
| 动画加载器 | `src/com/tedu/manager/AnimationLoader.java` | 加载并缓存多帧动画序列 |
| 玩家 | `src/com/tedu/element/Player.java` | 移动、跳跃、蹲下、射击、刀、动画 |
| 普通敌人 | `src/com/tedu/element/Enemy.java` | 随机移动、举枪射击、死亡 |
| 持刀敌人 | `src/com/tedu/element/KnifeEnemy.java` | 挥刀近战 |
| 子弹基类 | `src/com/tedu/element/Bullet.java` | 子弹通用属性与行为 |
| 玩家子弹 | `src/com/tedu/element/PlayerBullet.java` | 玩家发射的子弹 |
| 敌人子弹 | `src/com/tedu/element/EnemyBullet.java` | 敌人发射的子弹 |
| 爆炸特效 | `src/com/tedu/element/Explosion.java` | 命中/轰炸后的爆炸动画 |
| 共享枚举 | `src/com/tedu/manager/GameElement.java` | 与成员 B 协商后扩展 |
| 共享加载器 | `src/com/tedu/manager/GameLoad.java` | 扩展动画/对象加载 |
| 配置文件 | `src/com/tedu/text/animation.pro` | 动画序列配置 |
| 配置文件 | `src/com/tedu/text/GameData.pro` | 单张图片资源注册 |
| 配置文件 | `src/com/tedu/text/obj.pro` | 元素类反射映射 |

---

## 二、图片资源准备

### 2.1 图片复制路径

将素材目录：
```
D:\ScnuGame\合金弹头开发完整方案\合金弹头图片素材\合金弹头\images\
```

完整复制到项目目录：
```
D:\ScnuGame\合金弹头开发完整方案\MVC游戏开发框架\image\
```

最终项目图片路径示例：
```
image/plays/stand0.png
image/Enemy/R/enemy_run000.png
image/子弹/bullet00.png
```

### 2.2 文件命名规范化（重要）

部分原始文件名含空格、中文或编号不统一，开发前必须重命名。建议按以下规则处理：

| 原始文件名 | 建议重命名 | 原因 |
|---|---|---|
| `boss/D_boss (1).png` ~ `D_boss (16).png` | `boss/D_boss_1.png` ~ `D_boss_16.png` | 去除空格和括号 |
| `Enemy/boss_lv/打00.png` ~ `打120.png` | `Enemy/boss_lv/boss_attack_000.png` ~ `boss_attack_120.png` | 统一 3 位编号，去除中文 |
| `子弹/feitingBomb1.gif` | `子弹/plane_bomb_1.gif` | 使用英文命名 |
| `子弹/bomb.gif` | `子弹/bomb_0.gif` | 统一编号 |
| `爆炸/fire.gif` | `爆炸/fire_0.gif` | 统一编号 |
| `爆炸/feitingExp.gif` | `爆炸/plane_exp_0.gif` | 使用英文命名 |

> 命名规范：`目录/前缀_编号.扩展名`，编号统一 3 位（如 `001`）。

---

## 三、图片动作帧归类

### 3.1 玩家动作帧（plays/）

| 动作 | 原始文件 | 帧数 | 方向 | 编号含义 |
|---|---|---|---|---|
| 站立 | `stand0.png` `stand1.png` | 2 | 右（默认） | 单数字帧号 |
| 跑步 | `run01.png` `run10.png` `run11.png` ... `run81.png` | 17 | 多朝向混合 | `run[pose][frame]`，pose 0~8，frame 0~1；pose 0 只有 1 帧 |
| 普通射击 | `attack000.png` ~ `attack141.png` | 20 | 右/左 | `attack[direction][pose][frame]`，direction 0/1，pose 0~4，frame 0/1 |
| 朝上射击 | `play/right/up/1.png` `2.png` `3.png` | 3 | 右朝上 | 右朝向 + 枪指向上方 |
| 朝上射击 | `play/left/up/1.png` `2.png` `3.png` | 3 | 左朝上 | 左朝向 + 枪指向上方 |
| 跳跃 | `jump_body000.png` ~ `jump_body161.png` | 28 | 右/左 | `jump_body[direction][pose][frame]`，direction 0/1，pose 0~6，frame 0/1 |
| 蹲下站立 | `squat_stand0.png` `squat_stand1.png` | 2 | 右 | 蹲下静止 |
| 蹲下移动 | `squat_run00.png` ~ `squat_run41.png` | 10 | 右 | `squat_run[pose][frame]`，pose 0~4，frame 0/1 |
| 刀攻击 | `knife00.png` ~ `knife41.png` | 10 | 右 | `knife[pose][frame]`，pose 0~4，frame 0/1 |

#### 玩家动画分组建议

将上述文件按动作+方向分组，在 `animation.pro` 中注册如下：

```properties
# 玩家右朝向
player_stand_R=plays/stand,0,1
player_run_R=plays/run,0,8
player_attack_R=plays/attack,0,4
player_attack_up_R=plays/play/right/up,1,3
player_jump_R=plays/jump_body,0,6
player_squat_R=plays/squat_stand,0,1
player_squat_run_R=plays/squat_run,0,4
player_knife_R=plays/knife,0,4

# 玩家左朝向（通过对称翻转或单独图片实现）
# 当前素材无独立左朝向动作，建议在代码中使用 scaleX(-1) 翻转右朝向图片
player_stand_L=plays/stand,0,1
player_run_L=plays/run,0,8
player_attack_L=plays/attack,0,4
player_attack_up_L=plays/play/left/up,1,3
player_jump_L=plays/jump_body,0,6
player_squat_L=plays/squat_stand,0,1
player_squat_run_L=plays/squat_run,0,4
player_knife_L=plays/knife,0,4
```

> 说明：左朝向图片可通过对 `Graphics2D` 进行水平翻转绘制，避免复制一套图片。若后续有独立左朝向素材，再替换。

---

### 3.2 敌人动作帧（Enemy/R/ 和 Enemy/L/）

普通敌人位于 `Enemy/R/`（右朝向）和 `Enemy/L/`（左朝向）。每个朝向包含：

| 动作 | 文件示例 | 帧数 | 编号含义 |
|---|---|---|---|
| 跑步 | `enemy_run000.png` ~ `enemy_run241.png` | 30 | `enemy_run[weapon][pose][frame]`，weapon 0/1/2，pose 0~4，frame 0/1 |
| 射击 | `enemy_attack000.png` ~ `enemy_attack241.png` | 30 | 同上 |
| 站立 | `enemy_stand000.png` ~ `enemy_stand211.png` | 12 | weapon 0/1/2，pose 0~1，frame 0/1 |
| 死亡 | `enemy_die000.png` ~ `enemy_die241.png` | 30 | weapon 0/1/2，pose 0~4，frame 0/1 |

#### weapon 编号含义建议

| weapon | 武器类型 | 射出子弹 |
|---|---|---|
| 0 | 普通步枪 | 普通子弹（伤害 10） |
| 1 | 机枪 | 快速子弹（伤害 10） |
| 2 | 火箭筒/炮弹 | 炮弹（伤害 30） |

#### 敌人动画分组建议

```properties
# 右朝向，weapon 0
enemy_run_R_0=Enemy/R/enemy_run,0,4
enemy_attack_R_0=Enemy/R/enemy_attack,0,4
enemy_stand_R_0=Enemy/R/enemy_stand,0,1
enemy_die_R_0=Enemy/R/enemy_die,0,4

# 右朝向，weapon 1
enemy_run_R_1=Enemy/R/enemy_run,100,104
enemy_attack_R_1=Enemy/R/enemy_attack,100,104
enemy_stand_R_1=Enemy/R/enemy_stand,100,101
enemy_die_R_1=Enemy/R/enemy_die,100,104

# 右朝向，weapon 2
enemy_run_R_2=Enemy/R/enemy_run,200,204
enemy_attack_R_2=Enemy/R/enemy_attack,200,204
enemy_stand_R_2=Enemy/R/enemy_stand,200,201
enemy_die_R_2=Enemy/R/enemy_die,200,204

# 左朝向同理，前缀改为 Enemy/L/
```

### 3.3 持刀敌人帧（Enemy/R/sca/）

| 动作 | 文件 | 帧数 | 说明 |
|---|---|---|---|
| 挥刀 | `enemy_sca0.png` ~ `enemy_sca19.png` | 20 | 连续挥刀动作 |

```properties
enemy_sca_R=Enemy/R/sca/enemy_sca,0,19
```

### 3.4 子弹帧（子弹/）

| 子弹类型 | 文件 | 说明 |
|---|---|---|
| 玩家普通子弹 | `bullet00.png` `bullet01.png` | 2 帧，水平飞行 |
| 玩家炮弹 | `bullet10.png` `bullet11.png` | 2 帧，高伤害 |
| 敌人普通子弹 | `bullet20.png` `bullet21.png` | 2 帧 |
| 敌人炮弹 | `bullet30.png` `bullet31.png` | 2 帧 |
| 飞机炸弹 | `plane_bomb0.png` ~ `plane_bomb3.png` | 4 帧，下落旋转 |
| BOSS 炸弹 | `boss_bomb.png` | 1 帧 |
| 敌人投掷炸弹 | `bomb1.png` `bomb2.png` | 2 帧 |

```properties
bullet_player_normal=子弹/bullet,0,1
bullet_player_heavy=子弹/bullet,10,11
bullet_enemy_normal=子弹/bullet,20,21
bullet_enemy_heavy=子弹/bullet,30,31
bomb_plane=子弹/plane_bomb,0,3
bomb_boss=子弹/boss_bomb
bomb_enemy=子弹/bomb,1,2
```

### 3.5 爆炸帧（爆炸/）

| 爆炸类型 | 文件 | 帧数 |
|---|---|---|
| 普通爆炸 | `bomb_bang0.png` ~ `bomb_bang16.png` | 17 |
| 火焰 | `fire0.png` ~ `fire8.png` | 9 |
| 飞机爆炸 | `feitingExp.gif`（重命名后） | GIF 动画 |
| 火焰特效 | `fire.gif`（重命名后） | GIF 动画 |

```properties
explosion_normal=爆炸/bomb_bang,0,16
explosion_fire=爆炸/fire,0,8
explosion_plane=爆炸/plane_exp_0
explosion_fire_gif=爆炸/fire_0
```

---

## 四、开发步骤

### 步骤 1：创建动画加载器 AnimationLoader

**文件**：`src/com/tedu/manager/AnimationLoader.java`

**功能要求**：
- 根据前缀和起止编号加载连续图片序列。
- 支持缓存，避免重复加载。
- 文件名格式：`prefix + number + ".png"`。
- number 统一使用 3 位或 2 位编号，不足补零。

**参考实现**：

```java
package com.tedu.manager;

import java.awt.Image;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.ImageIcon;

public class AnimationLoader {
    private static final Map<String, List<ImageIcon>> CACHE = new HashMap<>();
    private static final Map<String, ImageIcon> SINGLE_CACHE = new HashMap<>();

    /**
     * 加载连续编号的图片序列
     * @param prefix 路径前缀，例如 "image/plays/stand"
     * @param start 起始编号
     * @param end 结束编号（包含）
     * @param digit 编号位数（2 或 3）
     */
    public static List<ImageIcon> loadSequence(String prefix, int start, int end, int digit) {
        String key = prefix + "_" + start + "_" + end + "_" + digit;
        if (CACHE.containsKey(key)) {
            return CACHE.get(key);
        }
        List<ImageIcon> list = new ArrayList<>();
        for (int i = start; i <= end; i++) {
            String num = String.format("%0" + digit + "d", i);
            String path = prefix + num + ".png";
            ImageIcon icon = new ImageIcon(path);
            if (icon.getIconWidth() <= 0 || icon.getIconHeight() <= 0) {
                System.err.println("图片加载失败：" + path);
            }
            list.add(icon);
        }
        CACHE.put(key, list);
        return list;
    }

    public static List<ImageIcon> loadSequence(String prefix, int start, int end) {
        return loadSequence(prefix, start, end, 2);
    }

    public static ImageIcon loadSingle(String path) {
        if (SINGLE_CACHE.containsKey(path)) {
            return SINGLE_CACHE.get(path);
        }
        ImageIcon icon = new ImageIcon(path);
        SINGLE_CACHE.put(path, icon);
        return icon;
    }

    public static void clearCache() {
        CACHE.clear();
        SINGLE_CACHE.clear();
    }
}
```

> 注意：所有路径都是相对于项目根目录，例如 `"image/plays/stand00.png"`。

---

### 步骤 2：扩展 GameElement 枚举

**文件**：`src/com/tedu/manager/GameElement.java`

**修改后内容**：

```java
package com.tedu.manager;

public enum GameElement {
    BACKGROUND,   // 背景
    PLAYER,       // 玩家
    ENEMY,        // 普通敌人
    KNIFE_ENEMY,  // 持刀敌人
    BOSS,         // BOSS（成员 B 实现）
    PLAYER_BULLET,// 玩家子弹
    ENEMY_BULLET, // 敌人子弹
    PLANE,        // 飞机（成员 B 实现）
    BOMB,         // 炸弹（成员 B 实现）
    EXPLOSION,    // 爆炸特效
    HOSTAGE,      // 人质（成员 B 实现）
    UI_HUD        // HUD（成员 B 实现）
}
```

> 必须与成员 B 协商一致后再提交。

---

### 步骤 3：扩展 GameLoad

**文件**：`src/com/tedu/manager/GameLoad.java`

**新增方法**：

```java
/**
 * 加载动画配置 animation.pro
 * 格式：key=prefix,start,end,digit
 */
public static Map<String, List<ImageIcon>> animationMap = new HashMap<>();

public static void loadAnimationConfig() {
    String url = "com/tedu/text/animation.pro";
    ClassLoader loader = GameLoad.class.getClassLoader();
    InputStream is = loader.getResourceAsStream(url);
    if (is == null) {
        System.out.println("animation.pro 不存在");
        return;
    }
    try {
        pro.clear();
        pro.load(is);
        for (Object keyObj : pro.keySet()) {
            String key = keyObj.toString();
            String value = pro.getProperty(key);
            String[] parts = value.split(",");
            // value 格式：prefix,start,end,digit
            String prefix = parts[0];
            int start = Integer.parseInt(parts[1]);
            int end = Integer.parseInt(parts[2]);
            int digit = parts.length >= 4 ? Integer.parseInt(parts[3]) : 2;
            // 注意：prefix 不包含 "image/" 前缀，需要补全
            String fullPrefix = "image/" + prefix;
            animationMap.put(key, AnimationLoader.loadSequence(fullPrefix, start, end, digit));
        }
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```

**修改 loadPlay()**：

```java
public static void loadPlay() {
    loadObj();
    loadAnimationConfig();
    loadImg(); // 加载单张图片
    String playStr = "100,480";
    ElementObj obj = getObj("play");
    ElementObj play = obj.createElement(playStr);
    em.addElement(play, GameElement.PLAYER);
}
```

---

### 步骤 4：编写 animation.pro

**文件**：`src/com/tedu/text/animation.pro`

```properties
# ============== 玩家动画 ==============
# 右朝向
player_stand_R=plays/stand,0,1,1
player_run_R=plays/run,0,8,2
player_attack_R=plays/attack,0,4,3
player_attack_up_R=plays/play/right/up,1,3,1
player_jump_R=plays/jump_body,0,6,3
player_squat_R=plays/squat_stand,0,1,1
player_squat_run_R=plays/squat_run,0,4,2
player_knife_R=plays/knife,0,4,2

# 左朝向（先复用右朝向资源，代码中翻转）
player_stand_L=plays/stand,0,1,1
player_run_L=plays/run,0,8,2
player_attack_L=plays/attack,0,4,3
player_attack_up_L=plays/play/left/up,1,3,1
player_jump_L=plays/jump_body,0,6,3
player_squat_L=plays/squat_stand,0,1,1
player_squat_run_L=plays/squat_run,0,4,2
player_knife_L=plays/knife,0,4,2

# ============== 敌人动画（右朝向，weapon 0/1/2） ==============
enemy_run_R_0=Enemy/R/enemy_run,0,4,3
enemy_attack_R_0=Enemy/R/enemy_attack,0,4,3
enemy_stand_R_0=Enemy/R/enemy_stand,0,1,3
enemy_die_R_0=Enemy/R/enemy_die,0,4,3

enemy_run_R_1=Enemy/R/enemy_run,100,104,3
enemy_attack_R_1=Enemy/R/enemy_attack,100,104,3
enemy_stand_R_1=Enemy/R/enemy_stand,100,101,3
enemy_die_R_1=Enemy/R/enemy_die,100,104,3

enemy_run_R_2=Enemy/R/enemy_run,200,204,3
enemy_attack_R_2=Enemy/R/enemy_attack,200,204,3
enemy_stand_R_2=Enemy/R/enemy_stand,200,201,3
enemy_die_R_2=Enemy/R/enemy_die,200,204,3

# 左朝向
enemy_run_L_0=Enemy/L/enemy_run,0,4,3
enemy_attack_L_0=Enemy/L/enemy_attack,0,4,3
enemy_stand_L_0=Enemy/L/enemy_stand,0,1,3
enemy_die_L_0=Enemy/L/enemy_die,0,4,3

enemy_run_L_1=Enemy/L/enemy_run,100,104,3
enemy_attack_L_1=Enemy/L/enemy_attack,100,104,3
enemy_stand_L_1=Enemy/L/enemy_stand,100,101,3
enemy_die_L_1=Enemy/L/enemy_die,100,104,3

enemy_run_L_2=Enemy/L/enemy_run,200,204,3
enemy_attack_L_2=Enemy/L/enemy_attack,200,204,3
enemy_stand_L_2=Enemy/L/enemy_stand,200,201,3
enemy_die_L_2=Enemy/L/enemy_die,200,204,3

# ============== 持刀敌人 ==============
enemy_sca_R=Enemy/R/sca/enemy_sca,0,19,1
enemy_sca_L=Enemy/R/sca/enemy_sca,0,19,1

# ============== 子弹 ==============
bullet_player_normal=子弹/bullet,0,1,2
bullet_player_heavy=子弹/bullet,10,11,2
bullet_enemy_normal=子弹/bullet,20,21,2
bullet_enemy_heavy=子弹/bullet,30,31,2
bomb_plane=子弹/plane_bomb,0,3,1

# ============== 爆炸 ==============
explosion_normal=爆炸/bomb_bang,0,16,1
explosion_fire=爆炸/fire,0,8,1
```

---

### 步骤 5：实现 Player 类

**文件**：`src/com/tedu/element/Player.java`

**类定义**：

```java
package com.tedu.element;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;

import javax.swing.ImageIcon;

import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;
import com.tedu.manager.GameLoad;

public class Player extends ElementObj {

    // ========== 状态枚举 ==========
    public enum State {
        STAND, RUN, ATTACK, ATTACK_UP, JUMP, SQUAT, SQUAT_RUN, KNIFE, DIE
    }

    public enum Dir {
        LEFT, RIGHT
    }

    // ========== 属性 ==========
    private State state = State.STAND;
    private Dir dir = Dir.RIGHT;
    private int hp = 100;
    private int maxHp = 100;

    private boolean left = false;
    private boolean right = false;
    private boolean up = false;
    private boolean down = false;
    private boolean jump = false;
    private boolean squat = false;
    private boolean attack = false;
    private boolean knife = false;

    private boolean onGround = true;
    private int jumpVel = 0;
    private final int JUMP_POWER = 12;
    private final int GRAVITY = 1;

    private int moveSpeed = 3;
    private int squatSpeed = 1;

    private long lastAttackTime = 0;
    private final long ATTACK_COOLDOWN = 200; // 毫秒

    private int groundY; // 地面基准 Y 坐标
    private int groundTop; // 地面上边界

    // 动画
    private List<ImageIcon> currentFrames;
    private int frameIndex = 0;
    private long lastFrameTime = 0;
    private final long FRAME_INTERVAL = 80; // 每帧 80ms

    public Player() {}

    @Override
    public ElementObj createElement(String str) {
        // 格式："x,y"
        String[] parts = str.split(",");
        this.setX(Integer.parseInt(parts[0]));
        this.setY(Integer.parseInt(parts[1]));
        this.groundY = this.getY();
        this.groundTop = this.getY() - 100; // 地面上边界，约 100 像素范围
        this.setW(50);
        this.setH(50);
        updateAnimation();
        return this;
    }

    // ========== 输入处理 ==========
    @Override
    public void keyClick(boolean bl, int key) {
        switch (key) {
            case KeyEvent.VK_A: left = bl; break;
            case KeyEvent.VK_D: right = bl; break;
            case KeyEvent.VK_W: up = bl; break;
            case KeyEvent.VK_S: down = bl; break;
            case KeyEvent.VK_SPACE:
                if (bl && onGround) {
                    jump = true;
                    onGround = false;
                    jumpVel = -JUMP_POWER;
                }
                break;
            case KeyEvent.VK_SHIFT: squat = bl; break;
        }
        updateDir();
    }

    public void setMouseAttack(boolean attack) {
        this.attack = attack;
    }

    private void updateDir() {
        if (left && !right) dir = Dir.LEFT;
        else if (right && !left) dir = Dir.RIGHT;
    }

    // ========== 移动与物理 ==========
    @Override
    public void move() {
        if (state == State.DIE) return;

        int speed = squat ? squatSpeed : moveSpeed;

        // 左右移动
        if (left) this.setX(this.getX() - speed);
        if (right) this.setX(this.getX() + speed);

        // 上下移动（在地面区域内）
        if (up) this.setY(this.getY() - speed);
        if (down) this.setY(this.getY() + speed);

        // 限制在地面区域：y ∈ [groundTop, groundY]
        if (this.getY() < groundTop) this.setY(groundTop);
        if (this.getY() > groundY) this.setY(groundY);

        // 跳跃物理
        if (!onGround) {
            this.setY(this.getY() + jumpVel);
            jumpVel += GRAVITY;
            if (this.getY() >= groundY) {
                this.setY(groundY);
                onGround = true;
                jumpVel = 0;
            }
        }

        // 窗口边界限制（左边界不能小于相机偏移，右边界不超过窗口宽度）
        // 具体边界值由成员 B 提供，可通过 LevelManager 获取
        if (this.getX() < 0) this.setX(0);
        if (this.getX() > 1300) this.setX(1300);
    }

    // ========== 射击 ==========
    @Override
    public void add(long gameTime) {
        if (state == State.DIE) return;

        long now = System.currentTimeMillis();
        if (attack && now - lastAttackTime > ATTACK_COOLDOWN) {
            lastAttackTime = now;
            fireBullet();
        }
    }

    private void fireBullet() {
        ElementObj bulletObj = GameLoad.getObj("player_bullet");
        if (bulletObj == null) return;

        int bx = this.getX() + (dir == Dir.RIGHT ? this.getW() : 0);
        int by = this.getY() + this.getH() / 2 - 5;
        String dirStr = dir == Dir.RIGHT ? "R" : "L";

        // 如果同时按上，则斜上射击
        if (up) {
            by -= 10;
            dirStr += "_UP";
        }

        ElementObj bullet = bulletObj.createElement(bx + "," + by + "," + dirStr + ",20,10");
        ElementManager.getManager().addElement(bullet, GameElement.PLAYER_BULLET);
    }

    // ========== 动画切换 ==========
    @Override
    protected void updateImage() {
        updateState();
        updateAnimation();
        updateFrameIndex();
    }

    private void updateState() {
        if (hp <= 0) {
            state = State.DIE;
            return;
        }

        if (!onGround) {
            state = State.JUMP;
        } else if (squat) {
            if (left || right) state = State.SQUAT_RUN;
            else state = State.SQUAT;
        } else if (attack) {
            if (up) state = State.ATTACK_UP;
            else state = State.ATTACK;
        } else if (knife) {
            state = State.KNIFE;
        } else if (left || right || up || down) {
            state = State.RUN;
        } else {
            state = State.STAND;
        }
    }

    private void updateAnimation() {
        String key = "player_" + state.name().toLowerCase() + "_" + (dir == Dir.RIGHT ? "R" : "L");
        // 注意：ATTACK_UP 的 key 需要特殊处理
        if (state == State.ATTACK_UP) key = "player_attack_up_" + (dir == Dir.RIGHT ? "R" : "L");
        if (state == State.SQUAT_RUN) key = "player_squat_run_" + (dir == Dir.RIGHT ? "R" : "L");

        List<ImageIcon> newFrames = GameLoad.animationMap.get(key);
        if (newFrames != null && newFrames != currentFrames) {
            currentFrames = newFrames;
            frameIndex = 0;
        }
        if (currentFrames != null && !currentFrames.isEmpty()) {
            this.setIcon(currentFrames.get(frameIndex % currentFrames.size()));
        }
    }

    private void updateFrameIndex() {
        long now = System.currentTimeMillis();
        if (now - lastFrameTime > FRAME_INTERVAL) {
            frameIndex++;
            lastFrameTime = now;
        }
    }

    // ========== 绘制 ==========
    @Override
    public void showElement(Graphics g) {
        if (this.getIcon() == null) return;
        Graphics2D g2d = (Graphics2D) g.create();
        int x = this.getX();
        int w = this.getIcon().getIconWidth();
        if (dir == Dir.LEFT) {
            // 水平翻转绘制
            g2d.scale(-1, 1);
            x = -x - w;
        }
        g2d.drawImage(this.getIcon().getImage(), x, this.getY(), null);
        g2d.dispose();
    }

    // ========== 受伤与死亡 ==========
    public void takeDamage(int damage) {
        if (state == State.DIE) return;
        this.hp -= damage;
        if (this.hp <= 0) {
            this.hp = 0;
            this.setLive(false);
        }
    }

    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public Dir getDir() { return dir; }

    @Override
    public void die() {
        // 死亡后可播放死亡动画或生成爆炸
        System.out.println("玩家死亡");
    }
}
```

> 注意：
> - 左朝向通过 `Graphics2D.scale(-1, 1)` 翻转绘制。
> - `groundY` 和 `groundTop` 限制玩家在地面区域移动。
> - 攻击方向目前为水平，若按上则为斜上。
> - 需要成员 B 提供 `LevelManager.getCameraOffsetX()` 来精确限制边界。

---

### 步骤 6：实现 Bullet 基类

**文件**：`src/com/tedu/element/Bullet.java`

```java
package com.tedu.element;

import java.awt.Graphics;

import javax.swing.ImageIcon;

public abstract class Bullet extends ElementObj {
    protected int damage;
    protected int speed;
    protected String dir; // "R", "L", "R_UP", "L_UP"
    protected boolean fromPlayer;

    public Bullet() {}

    @Override
    public ElementObj createElement(String str) {
        // 格式："x,y,dir,damage,speed"
        String[] parts = str.split(",");
        this.setX(Integer.parseInt(parts[0]));
        this.setY(Integer.parseInt(parts[1]));
        this.dir = parts[2];
        this.damage = Integer.parseInt(parts[3]);
        this.speed = Integer.parseInt(parts[4]);
        this.setW(20);
        this.setH(10);
        return this;
    }

    @Override
    public void showElement(Graphics g) {
        if (this.getIcon() == null) return;
        g.drawImage(this.getIcon().getImage(), this.getX(), this.getY(), this.getW(), this.getH(), null);
    }

    @Override
    protected void move() {
        if (dir.startsWith("R")) this.setX(this.getX() + speed);
        else if (dir.startsWith("L")) this.setX(this.getX() - speed);

        if (dir.contains("UP")) this.setY(this.getY() - speed / 2);

        // 出界销毁
        if (this.getX() < -50 || this.getX() > 1500 || this.getY() < -50 || this.getY() > 700) {
            this.setLive(false);
        }
    }

    public int getDamage() { return damage; }
    public boolean isFromPlayer() { return fromPlayer; }
}
```

---

### 步骤 7：实现 PlayerBullet

**文件**：`src/com/tedu/element/PlayerBullet.java`

```java
package com.tedu.element;

import java.util.List;

import javax.swing.ImageIcon;

import com.tedu.manager.GameLoad;

public class PlayerBullet extends Bullet {

    public PlayerBullet() {
        this.fromPlayer = true;
    }

    @Override
    public ElementObj createElement(String str) {
        super.createElement(str);
        List<ImageIcon> frames = GameLoad.animationMap.get("bullet_player_normal");
        if (frames != null && !frames.isEmpty()) {
            this.setIcon(frames.get(0));
            this.setW(this.getIcon().getIconWidth());
            this.setH(this.getIcon().getIconHeight());
        }
        return this;
    }

    @Override
    protected void updateImage() {
        // 子弹单帧或切换 2 帧动画
        List<ImageIcon> frames = GameLoad.animationMap.get("bullet_player_normal");
        if (frames != null && frames.size() > 1) {
            int idx = (int) (System.currentTimeMillis() / 100) % frames.size();
            this.setIcon(frames.get(idx));
        }
    }
}
```

> 若玩家拾取重武器，可新增 `PlayerHeavyBullet` 类，使用 `bullet_player_heavy`。

---

### 步骤 8：实现 EnemyBullet

**文件**：`src/com/tedu/element/EnemyBullet.java`

```java
package com.tedu.element;

import java.util.List;

import javax.swing.ImageIcon;

import com.tedu.manager.GameLoad;

public class EnemyBullet extends Bullet {

    public EnemyBullet() {
        this.fromPlayer = false;
    }

    @Override
    public ElementObj createElement(String str) {
        super.createElement(str);
        // 根据 damage 判断使用普通弹还是炮弹
        String key = damage >= 20 ? "bullet_enemy_heavy" : "bullet_enemy_normal";
        List<ImageIcon> frames = GameLoad.animationMap.get(key);
        if (frames != null && !frames.isEmpty()) {
            this.setIcon(frames.get(0));
            this.setW(this.getIcon().getIconWidth());
            this.setH(this.getIcon().getIconHeight());
        }
        return this;
    }
}
```

---

### 步骤 9：实现 Enemy 类

**文件**：`src/com/tedu/element/Enemy.java`

```java
package com.tedu.element;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;
import java.util.Random;

import javax.swing.ImageIcon;

import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;
import com.tedu.manager.GameLoad;

public class Enemy extends ElementObj {

    public enum State { STAND, RUN, ATTACK, DIE }
    public enum Dir { LEFT, RIGHT }

    protected int hp = 100;
    protected int maxHp = 100;
    protected int weaponType = 0; // 0 步枪，1 机枪，2 火箭筒
    protected State state = State.STAND;
    protected Dir dir = Dir.LEFT;

    protected int speed = 1;
    protected int moveSpeed = 1;
    protected int attackRange = 400;

    protected int targetX;
    protected int targetY;
    protected long lastActionTime = 0;
    protected long actionInterval = 2000;
    protected long lastAttackTime = 0;
    protected long attackCooldown = 800;
    protected int burstCount = 0;
    protected int burstMax = 3;

    protected boolean isAttacking = false;

    protected List<ImageIcon> currentFrames;
    protected int frameIndex = 0;
    protected long lastFrameTime = 0;
    protected final long FRAME_INTERVAL = 100;

    protected Random random = new Random();

    public Enemy() {}

    @Override
    public ElementObj createElement(String str) {
        // 格式："x,y,weaponType,dir"
        String[] parts = str.split(",");
        this.setX(Integer.parseInt(parts[0]));
        this.setY(Integer.parseInt(parts[1]));
        this.weaponType = Integer.parseInt(parts[2]);
        this.dir = parts[3].equals("R") ? Dir.RIGHT : Dir.LEFT;
        this.setW(50);
        this.setH(70);
        pickNewTarget();
        updateAnimation();
        return this;
    }

    protected void pickNewTarget() {
        targetX = this.getX() + random.nextInt(400) - 200;
        targetY = this.getY() + random.nextInt(60) - 30;
        if (targetX < 200) targetX = 200;
        if (targetX > 1200) targetX = 1200;
    }

    @Override
    protected void move() {
        if (state == State.DIE) return;

        if (state == State.RUN) {
            int dx = Integer.compare(targetX, this.getX());
            int dy = Integer.compare(targetY, this.getY());
            this.setX(this.getX() + dx * moveSpeed);
            this.setY(this.getY() + dy * moveSpeed);

            dir = dx >= 0 ? Dir.RIGHT : Dir.LEFT;

            if (Math.abs(this.getX() - targetX) < 5 && Math.abs(this.getY() - targetY) < 5) {
                state = State.STAND;
                lastActionTime = System.currentTimeMillis();
            }
        }
    }

    @Override
    public void add(long gameTime) {
        if (state == State.DIE) return;

        long now = System.currentTimeMillis();

        // AI 状态切换
        if (state == State.STAND && now - lastActionTime > actionInterval) {
            if (random.nextBoolean()) {
                state = State.RUN;
                pickNewTarget();
            } else {
                state = State.ATTACK;
                isAttacking = true;
                burstCount = 0;
            }
        }

        // 攻击
        if (state == State.ATTACK) {
            if (now - lastAttackTime > attackCooldown) {
                lastAttackTime = now;
                fire();
                burstCount++;
                if (burstCount >= burstMax) {
                    state = State.STAND;
                    isAttacking = false;
                    lastActionTime = now;
                }
            }
        }
    }

    protected void fire() {
        ElementObj bulletObj = GameLoad.getObj("enemy_bullet");
        if (bulletObj == null) return;

        int bx = this.getX() + (dir == Dir.RIGHT ? this.getW() : 0);
        int by = this.getY() + this.getH() / 2;
        String dirStr = dir == Dir.RIGHT ? "L" : "R"; // 敌人朝玩家方向射击（假设玩家在左侧）

        int damage = weaponType == 2 ? 30 : 10;
        int bulletSpeed = weaponType == 1 ? 12 : 6;

        ElementObj bullet = bulletObj.createElement(bx + "," + by + "," + dirStr + "," + damage + "," + bulletSpeed);
        ElementManager.getManager().addElement(bullet, GameElement.ENEMY_BULLET);
    }

    @Override
    protected void updateImage() {
        if (hp <= 0 && state != State.DIE) {
            state = State.DIE;
            frameIndex = 0;
        }
        updateAnimation();
        updateFrameIndex();
    }

    protected void updateAnimation() {
        String animKey;
        switch (state) {
            case RUN: animKey = "enemy_run"; break;
            case ATTACK: animKey = "enemy_attack"; break;
            case DIE: animKey = "enemy_die"; break;
            case STAND:
            default: animKey = "enemy_stand"; break;
        }
        String key = animKey + "_" + (dir == Dir.RIGHT ? "R" : "L") + "_" + weaponType;
        List<ImageIcon> newFrames = GameLoad.animationMap.get(key);
        if (newFrames != null && newFrames != currentFrames) {
            currentFrames = newFrames;
            frameIndex = 0;
        }
        if (currentFrames != null && !currentFrames.isEmpty()) {
            this.setIcon(currentFrames.get(frameIndex % currentFrames.size()));
        }
    }

    protected void updateFrameIndex() {
        long now = System.currentTimeMillis();
        if (now - lastFrameTime > FRAME_INTERVAL) {
            frameIndex++;
            lastFrameTime = now;
        }
    }

    @Override
    public void showElement(Graphics g) {
        if (this.getIcon() == null) return;
        Graphics2D g2d = (Graphics2D) g.create();
        int x = this.getX();
        int w = this.getIcon().getIconWidth();
        if (dir == Dir.LEFT) {
            g2d.scale(-1, 1);
            x = -x - w;
        }
        g2d.drawImage(this.getIcon().getImage(), x, this.getY(), null);
        g2d.dispose();
    }

    public void takeDamage(int damage) {
        if (state == State.DIE) return;
        this.hp -= damage;
        if (this.hp <= 0) {
            this.hp = 0;
            this.setLive(false);
        }
    }

    @Override
    public void die() {
        // 死亡时可生成爆炸
        ElementObj explosion = GameLoad.getObj("explosion");
        if (explosion != null) {
            ElementObj exp = explosion.createElement(this.getX() + "," + this.getY());
            ElementManager.getManager().addElement(exp, GameElement.EXPLOSION);
        }
    }

    public boolean isDead() { return state == State.DIE; }
}
```

> 注意：敌人 AI 中射击方向应根据玩家位置动态判断，简化版可先固定朝左。

---

### 步骤 10：实现 KnifeEnemy

**文件**：`src/com/tedu/element/KnifeEnemy.java`

```java
package com.tedu.element;

import java.util.List;

import javax.swing.ImageIcon;

import com.tedu.manager.GameLoad;

public class KnifeEnemy extends Enemy {

    @Override
    public ElementObj createElement(String str) {
        super.createElement(str);
        this.weaponType = 0;
        this.speed = 2;
        this.moveSpeed = 2;
        return this;
    }

    @Override
    protected void updateAnimation() {
        String key = "enemy_sca_" + (dir == Dir.RIGHT ? "R" : "L");
        List<ImageIcon> newFrames = GameLoad.animationMap.get(key);
        if (newFrames != null && newFrames != currentFrames) {
            currentFrames = newFrames;
            frameIndex = 0;
        }
        if (currentFrames != null && !currentFrames.isEmpty()) {
            this.setIcon(currentFrames.get(frameIndex % currentFrames.size()));
        }
    }

    @Override
    protected void fire() {
        // 持刀敌人不发射子弹，依靠碰撞伤害
    }
}
```

---

### 步骤 11：实现 Explosion

**文件**：`src/com/tedu/element/Explosion.java`

```java
package com.tedu.element;

import java.awt.Graphics;
import java.util.List;

import javax.swing.ImageIcon;

import com.tedu.manager.GameLoad;

public class Explosion extends ElementObj {

    private List<ImageIcon> frames;
    private int frameIndex = 0;
    private long startTime = 0;
    private final long FRAME_INTERVAL = 60;

    public Explosion() {}

    @Override
    public ElementObj createElement(String str) {
        // 格式："x,y"
        String[] parts = str.split(",");
        this.setX(Integer.parseInt(parts[0]));
        this.setY(Integer.parseInt(parts[1]));
        this.frames = GameLoad.animationMap.get("explosion_normal");
        if (frames != null && !frames.isEmpty()) {
            this.setIcon(frames.get(0));
            this.setW(this.getIcon().getIconWidth());
            this.setH(this.getIcon().getIconHeight());
        }
        this.startTime = System.currentTimeMillis();
        return this;
    }

    @Override
    protected void updateImage() {
        if (frames == null || frames.isEmpty()) return;
        int idx = (int) ((System.currentTimeMillis() - startTime) / FRAME_INTERVAL);
        if (idx >= frames.size()) {
            this.setLive(false);
            return;
        }
        this.setIcon(frames.get(idx));
    }

    @Override
    public void showElement(Graphics g) {
        if (this.getIcon() == null) return;
        g.drawImage(this.getIcon().getImage(), this.getX(), this.getY(), null);
    }
}
```

---

### 步骤 12：配置 obj.pro

**文件**：`src/com/tedu/text/obj.pro`

```properties
play=com.tedu.element.Player
enemy=com.tedu.element.Enemy
knife_enemy=com.tedu.element.KnifeEnemy
player_bullet=com.tedu.element.PlayerBullet
enemy_bullet=com.tedu.element.EnemyBullet
explosion=com.tedu.element.Explosion
```

> 成员 B 负责的类（Boss、Plane、Bomb、Hostage、Background）由成员 B 添加。

---

### 步骤 13：在 GameThread 中接入碰撞检测

**文件**：`src/com/tedu/controller/GameThread.java`

**新增碰撞方法**：

```java
private void checkCollisions() {
    List<ElementObj> playerBullets = em.getElementsByKey(GameElement.PLAYER_BULLET);
    List<ElementObj> enemyBullets = em.getElementsByKey(GameElement.ENEMY_BULLET);
    List<ElementObj> enemies = em.getElementsByKey(GameElement.ENEMY);
    List<ElementObj> knifeEnemies = em.getElementsByKey(GameElement.KNIFE_ENEMY);
    List<ElementObj> bosses = em.getElementsByKey(GameElement.BOSS);
    List<ElementObj> players = em.getElementsByKey(GameElement.PLAYER);
    List<ElementObj> bombs = em.getElementsByKey(GameElement.BOMB);

    // 玩家子弹 vs 普通敌人
    for (ElementObj bullet : playerBullets) {
        for (ElementObj enemy : enemies) {
            if (bullet.pk(enemy)) {
                ((Enemy) enemy).takeDamage(((PlayerBullet) bullet).getDamage());
                bullet.setLive(false);
                break;
            }
        }
    }

    // 玩家子弹 vs BOSS
    for (ElementObj bullet : playerBullets) {
        for (ElementObj boss : bosses) {
            if (bullet.pk(boss)) {
                // 调用 Boss.takeDamage()
                // bullet.setLive(false);
                break;
            }
        }
    }

    // 敌人子弹 vs 玩家
    Player player = players.isEmpty() ? null : (Player) players.get(0);
    if (player != null) {
        for (ElementObj bullet : enemyBullets) {
            if (bullet.pk(player)) {
                player.takeDamage(((EnemyBullet) bullet).getDamage());
                bullet.setLive(false);
            }
        }
        for (ElementObj enemy : knifeEnemies) {
            if (enemy.pk(player)) {
                player.takeDamage(15);
            }
        }
        for (ElementObj bomb : bombs) {
            if (bomb.pk(player)) {
                player.takeDamage(25);
                bomb.setLive(false);
            }
        }
    }
}
```

**修改 gameRun()**：

```java
private void gameRun() {
    long gameTime = 0L;
    while (true) {
        Map<GameElement, List<ElementObj>> all = em.getGameElements();
        moveAndUpdate(all, gameTime);
        checkCollisions();
        gameTime++;
        try {
            sleep(10);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
```

---

## 四、与成员 B 的接口约定

| 约定项 | 说明 |
|---|---|
| `GameElement` 枚举 | 新增 BACKGROUND, PLAYER, ENEMY, KNIFE_ENEMY, BOSS, PLAYER_BULLET, ENEMY_BULLET, PLANE, BOMB, EXPLOSION, HOSTAGE, UI_HUD |
| `Player.groundY` | 成员 B 在创建关卡时传递地面 Y 坐标给 Player.createElement |
| 边界限制 | 成员 B 提供 `LevelManager.getCameraOffsetX()`，Player 移动时不能小于该值 |
| BOSS 受伤 | Boss 类需提供 `takeDamage(int)` 方法，供成员 A 的碰撞检测调用 |
| 炸弹伤害 | Bomb 碰撞玩家时由成员 A 的碰撞检测处理，也可由 Bomb 自身处理 |

---

## 五、测试清单

- [ ] `AnimationLoader` 能正确加载 `plays/run01.png` 等序列。
- [ ] `GameLoad.loadAnimationConfig()` 正确解析 `animation.pro`。
- [ ] 玩家按 A/D 左右移动，W/S 上下移动，空格跳跃，Shift 蹲下。
- [ ] 玩家鼠标左键射击，子弹水平飞出。
- [ ] 玩家左朝向时图片正确翻转。
- [ ] 玩家跑动、射击、跳跃、蹲下、刀攻击动画连续播放。
- [ ] 敌人随机移动、停下、射击，死亡后消失并可生成爆炸。
- [ ] 敌人子弹命中玩家，玩家扣血。
- [ ] 玩家子弹命中敌人，敌人扣血；敌人血量归零后死亡。
- [ ] 持刀敌人靠近玩家时玩家持续扣血。
- [ ] 爆炸动画播放结束后自动销毁。

---

## 六、常见错误排查

| 现象 | 原因 | 解决 |
|---|---|---|
| 图片不显示 | 路径错误 | 确认路径前缀包含 `image/`，且文件存在 |
| 动画只显示第一帧 | 未切换 frameIndex | 检查 `updateFrameIndex()` 是否每帧调用 |
| 左朝向图片方向错误 | 翻转坐标计算错误 | 使用 `g2d.scale(-1, 1)` 并调整 x 坐标 |
| 子弹不出界不销毁 | 边界判断错误 | 扩大出界判定范围 |
| 敌人不移动 | state 未切换到 RUN | 检查 AI 状态机逻辑 |

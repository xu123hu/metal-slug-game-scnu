# 成员 B：关卡、环境、UI 与流程开发指南

> 本指南面向智能体/开发者，按步骤实现合金弹头的关卡管理、滚动背景、飞机轰炸、BOSS、人质、HUD、音效与整体流程。必须严格遵循 MVC 框架结构。

---

## 一、负责范围

| 模块 | 文件路径 | 说明 |
|---|---|---|
| 关卡管理器 | `src/com/tedu/controller/LevelManager.java` | 当前关卡、相机偏移、关卡切换 |
| 滚动背景 | `src/com/tedu/element/Background.java` | 根据相机偏移绘制背景 |
| 飞机 | `src/com/tedu/element/Plane.java` | 空中飞行、定时投弹 |
| 炸弹 | `src/com/tedu/element/Bomb.java` | 下落、碰撞、触发爆炸 |
| BOSS | `src/com/tedu/element/Boss.java` | BOSS AI、技能、血条 |
| 人质 | `src/com/tedu/element/Hostage.java` | 被绑、解救、逃跑 |
| HUD | `src/com/tedu/show/HUD.java` | 血量、关卡、BOSS 血条、按钮 |
| 输入监听 | `src/com/tedu/controller/GameListener.java` | 扩展鼠标、WASD、空格、Shift |
| 主面板 | `src/com/tedu/show/GameMainJPanel.java` | 扩展 HUD 绘制、闪烁效果 |
| 游戏线程 | `src/com/tedu/controller/GameThread.java` | 关卡流程、胜负判定 |
| 音效 | `src/com/tedu/manager/SoundManager.java` | 背景音乐与音效播放 |
| 配置文件 | `src/com/tedu/text/level1.pro` ~ `level6.pro` | 每关配置 |
| 配置文件 | `src/com/tedu/text/animation.pro` | BOSS、飞机、炸弹、人质动画 |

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

### 2.2 文件命名规范化（重要）

| 原始文件名 | 建议重命名 | 原因 |
|---|---|---|
| `boss/D_boss (1).png` ~ `D_boss (16).png` | `boss/D_boss_1.png` ~ `D_boss_16.png` | 去除空格和括号 |
| `Enemy/boss_lv/打00.png` ~ `打120.png` | `Enemy/boss_lv/boss_attack_000.png` ~ `boss_attack_120.png` | 统一 3 位编号 |
| `子弹/feitingBomb1.gif` | `子弹/plane_bomb_1.gif` | 英文命名 |
| `子弹/bomb.gif` | `子弹/bomb_0.gif` | 统一编号 |
| `爆炸/fire.gif` | `爆炸/fire_0.gif` | 统一编号 |
| `爆炸/feitingExp.gif` | `爆炸/plane_exp_0.gif` | 英文命名 |

---

## 三、图片动作帧归类

### 3.1 背景图片

| 文件 | 尺寸 | 用途 |
|---|---|---|
| `背景/backimage.jpg` | 4234 × 560 | 第 1~3 关背景 |
| `背景/backimage1.gif` | 1480 × 224 | 第 4~6 关背景（需缩放） |

**重要说明**：两张背景尺寸不同。`backimage1.gif` 原始高度 224，需缩放至窗口高度 560。缩放后宽度 = 1480 × (560 / 224) = 3700，每关宽度 ≈ 1233。

为统一体验，建议窗口尺寸固定为 **1411 × 560**：
- 第 1~3 关：从 `backimage.jpg` 截取 1411×560 区域。
- 第 4~6 关：将 `backimage1.gif` 缩放后，截取对应区域。

### 3.2 飞机动作帧

| 动作 | 文件 | 帧数 | 说明 |
|---|---|---|---|
| 飞机左飞 | `飞机/plane0.png` `plane1.png` `plane2.png` | 3 | 朝左飞行 |
| 飞机右飞 | `飞机/plane_fly0.png` ~ `plane_fly3.png` | 4 | 朝右飞行 |

```properties
plane_left=飞机/plane,0,2,1
plane_right=飞机/plane_fly,0,3,1
```

### 3.3 炸弹动作帧

| 类型 | 文件 | 帧数 | 说明 |
|---|---|---|---|
| 飞机炸弹 | `子弹/plane_bomb0.png` ~ `plane_bomb3.png` | 4 | 下落时旋转 |
| 敌人投掷炸弹 | `子弹/bomb1.png` `bomb2.png` | 2 | 抛物线投掷 |
| BOSS 炸弹 | `子弹/boss_bomb.png` | 1 | BOSS 技能用 |

```properties
bomb_plane=子弹/plane_bomb,0,3,1
bomb_enemy=子弹/bomb,1,2,1
bomb_boss=子弹/boss_bomb
```

### 3.4 BOSS 动作帧

| 动作 | 文件 | 帧数 | 说明 |
|---|---|---|---|
| 待机/移动 | `boss/D_boss_1.png` ~ `D_boss_16.png` | 16 | BOSS 基础循环动画 |
| 攻击 | `Enemy/boss_lv/boss_attack_000.png` ~ `boss_attack_120.png` | 121 | BOSS 攻击/技能动画 |

```properties
boss_idle=boss/D_boss,1,16,1
boss_attack=Enemy/boss_lv/boss_attack,0,120,3
```

> 注意：`boss_attack` 帧数较多，实际使用时可分为多段技能动画。

### 3.5 人质动作帧

| 动作 | 文件 | 帧数 | 说明 |
|---|---|---|---|
| 被绑在木桩 | `人质/oder0.png` ~ `oder9.png` | 10 | 被绑动画 |
| 被绑在树上 | `人质/oder10.png` ~ `oder19.png` | 10 | 被绑动画 |
| 逃跑 | `人质/oder20.png` ~ `oder37.png` | 18 | 解救后向右跑 |

```properties
hostage_tied_ground=人质/oder,0,9,1
hostage_tied_tree=人质/oder,10,19,1
hostage_run=人质/oder,20,37,1
```

---

## 四、开发步骤

### 步骤 1：修改窗口尺寸

**文件**：`src/com/tedu/show/GameJFrame.java`

将窗口尺寸改为：

```java
public static int GameX = 1411;
public static int GameY = 560;

this.setTitle("合金弹头 - MVC 版");
```

---

### 步骤 2：实现 LevelManager

**文件**：`src/com/tedu/controller/LevelManager.java`

```java
package com.tedu.controller;

import javax.swing.ImageIcon;

import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;
import com.tedu.manager.GameLoad;

public class LevelManager {

    public static final int LEVEL_WIDTH = 1411;  // 每关宽度
    public static final int WINDOW_HEIGHT = 560; // 窗口高度
    public static final int GROUND_TOP = 420;    // 地面上边界
    public static final int GROUND_BOTTOM = 560; // 地面下边界

    private int currentLevel = 1; // 1~6
    private int cameraOffsetX = 0; // 相机偏移
    private int levelWidth = LEVEL_WIDTH;

    private boolean transitioning = false; // 是否正在切换关卡
    private long transitionStartTime = 0;
    private final long TRANSITION_DURATION = 500; // 闪烁 500ms

    private static LevelManager instance;

    public static LevelManager getInstance() {
        if (instance == null) instance = new LevelManager();
        return instance;
    }

    private LevelManager() {}

    public int getCurrentLevel() { return currentLevel; }
    public int getCameraOffsetX() { return cameraOffsetX; }
    public int getLevelWidth() { return levelWidth; }

    public void updateCamera(int playerX) {
        if (transitioning) return;
        // 相机跟随玩家，但不超过关卡边界
        cameraOffsetX = playerX - 300;
        if (cameraOffsetX < 0) cameraOffsetX = 0;
        if (cameraOffsetX > levelWidth - GameJFrame.GameX) {
            cameraOffsetX = levelWidth - GameJFrame.GameX;
        }
    }

    public void scrollCameraAuto(int speed) {
        if (transitioning) return;
        cameraOffsetX += speed;
        if (cameraOffsetX > levelWidth - GameJFrame.GameX) {
            cameraOffsetX = levelWidth - GameJFrame.GameX;
        }
    }

    public boolean canGoNextLevel() {
        return cameraOffsetX >= levelWidth - GameJFrame.GameX - 50;
    }

    public void startTransition() {
        transitioning = true;
        transitionStartTime = System.currentTimeMillis();
    }

    public boolean isTransitioning() {
        if (!transitioning) return false;
        if (System.currentTimeMillis() - transitionStartTime > TRANSITION_DURATION) {
            transitioning = false;
            return false;
        }
        return true;
    }

    public boolean isInTransitionEffect() {
        return transitioning;
    }

    public void nextLevel() {
        currentLevel++;
        if (currentLevel > 6) {
            // 游戏通关
            currentLevel = 1;
        }
        cameraOffsetX = 0;
        loadLevel(currentLevel);
    }

    public void loadLevel(int level) {
        this.currentLevel = level;
        ElementManager em = ElementManager.getManager();
        // 清空上一关元素（保留 PLAYER 和 BACKGROUND 由 Background 重新加载）
        em.getElementsByKey(GameElement.ENEMY).clear();
        em.getElementsByKey(GameElement.KNIFE_ENEMY).clear();
        em.getElementsByKey(GameElement.ENEMY_BULLET).clear();
        em.getElementsByKey(GameElement.PLAYER_BULLET).clear();
        em.getElementsByKey(GameElement.PLANE).clear();
        em.getElementsByKey(GameElement.BOMB).clear();
        em.getElementsByKey(GameElement.EXPLOSION).clear();
        em.getElementsByKey(GameElement.BOSS).clear();
        em.getElementsByKey(GameElement.HOSTAGE).clear();

        // 加载关卡配置
        GameLoad.loadLevelConfig(level);

        // 生成背景
        ElementObj bg = GameLoad.getObj("background");
        if (bg != null) {
            ElementObj bgObj = bg.createElement(String.valueOf(level));
            em.addElement(bgObj, GameElement.BACKGROUND);
        }

        // 生成敌人
        int enemyCount = GameLoad.getLevelInt("enemyCount", 5);
        String[] enemyTypes = GameLoad.getLevelString("enemyTypes", "enemy").split(",");
        for (int i = 0; i < enemyCount; i++) {
            ElementObj enemyObj = GameLoad.getObj(enemyTypes[i % enemyTypes.length]);
            if (enemyObj == null) continue;
            int ex = 600 + (int)(Math.random() * 600);
            int ey = GROUND_TOP + (int)(Math.random() * (GROUND_BOTTOM - GROUND_TOP - 60));
            int weapon = (int)(Math.random() * 3);
            String dir = Math.random() > 0.5 ? "R" : "L";
            ElementObj enemy = enemyObj.createElement(ex + "," + ey + "," + weapon + "," + dir);
            em.addElement(enemy, GameElement.ENEMY);
        }

        // BOSS 关（第 3、6 关）
        if (level == 3 || level == 6) {
            ElementObj bossObj = GameLoad.getObj("boss");
            if (bossObj != null) {
                ElementObj boss = bossObj.createElement("1100," + (GROUND_TOP + 50));
                em.addElement(boss, GameElement.BOSS);
            }
            // 人质
            ElementObj hostageObj = GameLoad.getObj("hostage");
            if (hostageObj != null) {
                String bindType = Math.random() > 0.5 ? "ground" : "tree";
                ElementObj hostage = hostageObj.createElement(
                    (levelWidth - 150) + "," + (GROUND_TOP + 80) + "," + bindType);
                em.addElement(hostage, GameElement.HOSTAGE);
            }
        }
    }
}
```

---

### 步骤 3：扩展 GameLoad 加载关卡配置

**文件**：`src/com/tedu/manager/GameLoad.java`

**新增属性与方法**：

```java
private static Properties levelPro = new Properties();

public static void loadLevelConfig(int levelId) {
    String url = "com/tedu/text/level" + levelId + ".pro";
    ClassLoader loader = GameLoad.class.getClassLoader();
    InputStream is = loader.getResourceAsStream(url);
    levelPro.clear();
    if (is == null) {
        System.out.println("关卡配置不存在：" + url);
        return;
    }
    try {
        levelPro.load(is);
    } catch (IOException e) {
        e.printStackTrace();
    }
}

public static String getLevelString(String key, String defaultValue) {
    return levelPro.getProperty(key, defaultValue);
}

public static int getLevelInt(String key, int defaultValue) {
    try {
        return Integer.parseInt(levelPro.getProperty(key, String.valueOf(defaultValue)));
    } catch (NumberFormatException e) {
        return defaultValue;
    }
}
```

---

### 步骤 4：编写关卡配置文件

**文件**：`src/com/tedu/text/level1.pro` ~ `level6.pro`

以 `level1.pro` 为例：

```properties
background=背景/backimage.jpg
enemyCount=5
enemyTypes=enemy
planeInterval=250
planeBombSpeed=2
planeBombCount=1
hasBoss=false
hasHostage=false
```

`level3.pro`（BOSS 关）：

```properties
background=背景/backimage.jpg
enemyCount=5
enemyTypes=enemy
planeInterval=180
planeBombSpeed=3
planeBombCount=2
hasBoss=true
hasHostage=true
```

`level4.pro`（第二背景）：

```properties
background=背景/backimage1.gif
enemyCount=6
enemyTypes=enemy,knife_enemy
planeInterval=160
planeBombSpeed=3
planeBombCount=2
hasBoss=false
hasHostage=false
```

`level6.pro`（最终 BOSS 关）：

```properties
background=背景/backimage1.gif
enemyCount=7
enemyTypes=enemy,knife_enemy
planeInterval=120
planeBombSpeed=4
planeBombCount=3
hasBoss=true
hasHostage=true
```

---

### 步骤 5：实现 Background

**文件**：`src/com/tedu/element/Background.java`

```java
package com.tedu.element;

import java.awt.Graphics;
import java.awt.Image;

import javax.swing.ImageIcon;

import com.tedu.controller.LevelManager;

public class Background extends ElementObj {

    private ImageIcon fullImage;
    private int level;
    private int imageWidth;
    private int imageHeight;
    private int levelWidth;

    public Background() {}

    @Override
    public ElementObj createElement(String str) {
        this.level = Integer.parseInt(str);
        String path;
        if (level <= 3) {
            path = "image/背景/backimage.jpg";
            this.imageWidth = 4234;
            this.imageHeight = 560;
            this.levelWidth = LevelManager.LEVEL_WIDTH;
        } else {
            path = "image/背景/backimage1.gif";
            this.imageWidth = 1480;
            this.imageHeight = 224;
            // 缩放后每关宽度
            this.levelWidth = (int) (imageWidth * (560.0 / imageHeight) / 3.0);
        }
        this.fullImage = new ImageIcon(path);
        this.setX(0);
        this.setY(0);
        this.setW(LevelManager.LEVEL_WIDTH);
        this.setH(LevelManager.WINDOW_HEIGHT);
        return this;
    }

    @Override
    public void showElement(Graphics g) {
        int offsetX = LevelManager.getInstance().getCameraOffsetX();
        Image img = fullImage.getImage();

        if (level <= 3) {
            // 直接截取
            g.drawImage(img,
                0, 0, LevelManager.LEVEL_WIDTH, LevelManager.WINDOW_HEIGHT,
                offsetX, 0, offsetX + LevelManager.LEVEL_WIDTH, imageHeight,
                null);
        } else {
            // 缩放绘制
            int drawWidth = (int) (imageWidth * (560.0 / imageHeight));
            int srcX = (int) (offsetX * (imageWidth / (double) drawWidth));
            int srcW = (int) (LevelManager.LEVEL_WIDTH * (imageWidth / (double) drawWidth));
            g.drawImage(img,
                0, 0, LevelManager.LEVEL_WIDTH, LevelManager.WINDOW_HEIGHT,
                srcX, 0, srcX + srcW, imageHeight,
                null);
        }
    }
}
```

---

### 步骤 6：实现 Plane

**文件**：`src/com/tedu/element/Plane.java`

```java
package com.tedu.element;

import java.awt.Graphics;
import java.util.List;

import javax.swing.ImageIcon;

import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;
import com.tedu.manager.GameLoad;

public class Plane extends ElementObj {

    private int speed = 3;
    private String dir; // "L" 或 "R"
    private long lastDropTime = 0;
    private long dropInterval = 2000; // 投弹间隔
    private int bombSpeed = 2;

    private List<ImageIcon> frames;
    private int frameIndex = 0;
    private long lastFrameTime = 0;

    public Plane() {}

    @Override
    public ElementObj createElement(String str) {
        // 格式："x,y,dir,dropInterval,bombSpeed"
        String[] parts = str.split(",");
        this.setX(Integer.parseInt(parts[0]));
        this.setY(Integer.parseInt(parts[1]));
        this.dir = parts[2];
        this.dropInterval = Long.parseLong(parts[3]);
        this.bombSpeed = Integer.parseInt(parts[4]);
        this.setW(120);
        this.setH(60);

        String key = "plane_" + (dir.equals("R") ? "right" : "left");
        frames = GameLoad.animationMap.get(key);
        if (frames != null && !frames.isEmpty()) {
            this.setIcon(frames.get(0));
        }
        return this;
    }

    @Override
    protected void move() {
        if (dir.equals("R")) this.setX(this.getX() + speed);
        else this.setX(this.getX() - speed);

        if (this.getX() < -200 || this.getX() > 1600) {
            this.setLive(false);
        }
    }

    @Override
    public void add(long gameTime) {
        long now = System.currentTimeMillis();
        if (now - lastDropTime > dropInterval) {
            lastDropTime = now;
            dropBomb();
        }
    }

    private void dropBomb() {
        ElementObj bombObj = GameLoad.getObj("bomb");
        if (bombObj == null) return;
        int bx = this.getX() + this.getW() / 2;
        int by = this.getY() + this.getH();
        ElementObj bomb = bombObj.createElement(bx + "," + by + "," + bombSpeed + ",25,plane");
        ElementManager.getManager().addElement(bomb, GameElement.BOMB);
    }

    @Override
    protected void updateImage() {
        if (frames == null || frames.isEmpty()) return;
        long now = System.currentTimeMillis();
        if (now - lastFrameTime > 100) {
            frameIndex = (frameIndex + 1) % frames.size();
            this.setIcon(frames.get(frameIndex));
            lastFrameTime = now;
        }
    }

    @Override
    public void showElement(Graphics g) {
        if (this.getIcon() == null) return;
        g.drawImage(this.getIcon().getImage(), this.getX(), this.getY(), null);
    }
}
```

---

### 步骤 7：实现 Bomb

**文件**：`src/com/tedu/element/Bomb.java`

```java
package com.tedu.element;

import java.awt.Graphics;
import java.util.List;

import javax.swing.ImageIcon;

import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;
import com.tedu.manager.GameLoad;

public class Bomb extends ElementObj {

    private int speed;
    private int damage;
    private String type; // plane, enemy, boss
    private List<ImageIcon> frames;
    private int frameIndex = 0;

    public Bomb() {}

    @Override
    public ElementObj createElement(String str) {
        // 格式："x,y,speed,damage,type"
        String[] parts = str.split(",");
        this.setX(Integer.parseInt(parts[0]));
        this.setY(Integer.parseInt(parts[1]));
        this.speed = Integer.parseInt(parts[2]);
        this.damage = Integer.parseInt(parts[3]);
        this.type = parts[4];

        String key = "bomb_" + type;
        frames = GameLoad.animationMap.get(key);
        if (frames != null && !frames.isEmpty()) {
            this.setIcon(frames.get(0));
            this.setW(this.getIcon().getIconWidth());
            this.setH(this.getIcon().getIconHeight());
        }
        return this;
    }

    @Override
    protected void move() {
        this.setY(this.getY() + speed);
        // 落到地面
        if (this.getY() > 540) {
            explode();
            this.setLive(false);
        }
    }

    private void explode() {
        ElementObj expObj = GameLoad.getObj("explosion");
        if (expObj == null) return;
        ElementObj exp = expObj.createElement(this.getX() + "," + this.getY());
        ElementManager.getManager().addElement(exp, GameElement.EXPLOSION);
    }

    @Override
    protected void updateImage() {
        if (frames == null || frames.size() <= 1) return;
        frameIndex = (frameIndex + 1) % frames.size();
        this.setIcon(frames.get(frameIndex));
    }

    @Override
    public void showElement(Graphics g) {
        if (this.getIcon() == null) return;
        g.drawImage(this.getIcon().getImage(), this.getX(), this.getY(), null);
    }

    public int getDamage() { return damage; }
}
```

---

### 步骤 8：实现 Boss

**文件**：`src/com/tedu/element/Boss.java`

```java
package com.tedu.element;

import java.awt.Graphics;
import java.util.List;

import javax.swing.ImageIcon;

import com.tedu.controller.LevelManager;
import com.tedu.element.Player.Dir;
import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;
import com.tedu.manager.GameLoad;

public class Boss extends ElementObj {

    public enum State { IDLE, MOVE, ATTACK, SKILL, DIE }

    private int hp = 500;
    private int maxHp = 500;
    private State state = State.IDLE;
    private Player.Dir dir = Player.Dir.LEFT; // 朝向玩家

    private int speed = 1;
    private long lastSkillTime = 0;
    private long skillCooldown = 2000;

    private List<ImageIcon> idleFrames;
    private List<ImageIcon> attackFrames;
    private int frameIndex = 0;
    private long lastFrameTime = 0;

    public Boss() {}

    @Override
    public ElementObj createElement(String str) {
        // 格式："x,y"
        String[] parts = str.split(",");
        this.setX(Integer.parseInt(parts[0]));
        this.setY(Integer.parseInt(parts[1]));
        this.setW(100);
        this.setH(130);
        idleFrames = GameLoad.animationMap.get("boss_idle");
        attackFrames = GameLoad.animationMap.get("boss_attack");
        if (idleFrames != null && !idleFrames.isEmpty()) {
            this.setIcon(idleFrames.get(0));
        }
        return this;
    }

    @Override
    protected void move() {
        if (state == State.DIE) return;

        // 获取玩家位置
        List<ElementObj> players = ElementManager.getManager().getElementsByKey(GameElement.PLAYER);
        if (players.isEmpty()) return;
        Player player = (Player) players.get(0);

        // 朝向玩家
        dir = player.getX() > this.getX() ? Player.Dir.RIGHT : Player.Dir.LEFT;

        // 追击玩家，保持 100~250 距离
        int dist = player.getX() - this.getX();
        if (Math.abs(dist) > 250) {
            this.setX(this.getX() + (dist > 0 ? speed : -speed));
            state = State.MOVE;
        } else if (Math.abs(dist) < 100) {
            this.setX(this.getX() + (dist > 0 ? -speed : speed));
            state = State.MOVE;
        } else {
            state = State.IDLE;
        }

        // 上下微调
        int dy = player.getY() - this.getY();
        if (Math.abs(dy) > 20) {
            this.setY(this.getY() + (dy > 0 ? speed : -speed));
        }
    }

    @Override
    public void add(long gameTime) {
        if (state == State.DIE) return;

        long now = System.currentTimeMillis();
        if (now - lastSkillTime > skillCooldown) {
            lastSkillTime = now;
            useSkill();
        }
    }

    private void useSkill() {
        state = State.ATTACK;
        frameIndex = 0;
        // 发射 BOSS 子弹
        ElementObj bulletObj = GameLoad.getObj("enemy_bullet");
        if (bulletObj == null) return;
        int bx = this.getX() + (dir == Player.Dir.RIGHT ? this.getW() : 0);
        int by = this.getY() + this.getH() / 2;
        String dirStr = dir == Player.Dir.RIGHT ? "R" : "L";
        ElementObj bullet = bulletObj.createElement(bx + "," + by + "," + dirStr + ",35,8");
        ElementManager.getManager().addElement(bullet, GameElement.ENEMY_BULLET);
    }

    @Override
    protected void updateImage() {
        if (state == State.ATTACK && attackFrames != null) {
            updateFrames(attackFrames, 100);
        } else if (idleFrames != null) {
            updateFrames(idleFrames, 150);
            state = State.IDLE;
        }
    }

    private void updateFrames(List<ImageIcon> frames, long interval) {
        long now = System.currentTimeMillis();
        if (now - lastFrameTime > interval) {
            frameIndex = (frameIndex + 1) % frames.size();
            this.setIcon(frames.get(frameIndex));
            lastFrameTime = now;
        }
    }

    @Override
    public void showElement(Graphics g) {
        if (this.getIcon() == null) return;
        int x = this.getX();
        int w = this.getIcon().getIconWidth();
        if (dir == Player.Dir.LEFT) {
            // 水平翻转
            x = -x - w;
            java.awt.Graphics2D g2d = (java.awt.Graphics2D) g.create();
            g2d.scale(-1, 1);
            g2d.drawImage(this.getIcon().getImage(), x, this.getY(), null);
            g2d.dispose();
        } else {
            g.drawImage(this.getIcon().getImage(), this.getX(), this.getY(), null);
        }
    }

    public void takeDamage(int damage) {
        if (state == State.DIE) return;
        hp -= damage;
        if (hp <= 0) {
            hp = 0;
            state = State.DIE;
            this.setLive(false);
        }
    }

    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public State getState() { return state; }
}
```

---

### 步骤 9：实现 Hostage

**文件**：`src/com/tedu/element/Hostage.java`

```java
package com.tedu.element;

import java.awt.Graphics;
import java.util.List;

import javax.swing.ImageIcon;

import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;
import com.tedu.manager.GameLoad;

public class Hostage extends ElementObj {

    public enum State { TIED, RESCUING, RUNNING, SAVED }

    private State state = State.TIED;
    private String bindType; // ground 或 tree
    private long rescueStartTime = 0;
    private final long RESCUE_DURATION = 1000;

    private List<ImageIcon> tiedFrames;
    private List<ImageIcon> runFrames;
    private int frameIndex = 0;
    private long lastFrameTime = 0;

    public Hostage() {}

    @Override
    public ElementObj createElement(String str) {
        // 格式："x,y,bindType"
        String[] parts = str.split(",");
        this.setX(Integer.parseInt(parts[0]));
        this.setY(Integer.parseInt(parts[1]));
        this.bindType = parts[2];
        this.setW(60);
        this.setH(100);

        String tiedKey = "hostage_tied_" + bindType;
        tiedFrames = GameLoad.animationMap.get(tiedKey);
        runFrames = GameLoad.animationMap.get("hostage_run");

        if (tiedFrames != null && !tiedFrames.isEmpty()) {
            this.setIcon(tiedFrames.get(0));
        }
        return this;
    }

    @Override
    protected void move() {
        if (state == State.RUNNING) {
            this.setX(this.getX() + 2); // 向右逃跑
            if (this.getX() > 1450) {
                state = State.SAVED;
                this.setLive(false);
                System.out.println("人质解救成功！");
            }
        }
    }

    @Override
    protected void updateImage() {
        long now = System.currentTimeMillis();
        if (now - lastFrameTime > 100) {
            frameIndex++;
            lastFrameTime = now;
        }

        if (state == State.TIED || state == State.RESCUING) {
            if (tiedFrames != null && !tiedFrames.isEmpty()) {
                this.setIcon(tiedFrames.get(frameIndex % tiedFrames.size()));
            }
        } else if (state == State.RUNNING) {
            if (runFrames != null && !runFrames.isEmpty()) {
                this.setIcon(runFrames.get(frameIndex % runFrames.size()));
            }
        }
    }

    public void startRescue() {
        if (state != State.TIED) return;
        state = State.RESCUING;
        rescueStartTime = System.currentTimeMillis();
    }

    public void updateRescue() {
        if (state != State.RESCUING) return;
        if (System.currentTimeMillis() - rescueStartTime > RESCUE_DURATION) {
            state = State.RUNNING;
        }
    }

    public boolean isRescued() {
        return state == State.SAVED;
    }

    @Override
    public void showElement(Graphics g) {
        if (this.getIcon() == null) return;
        g.drawImage(this.getIcon().getImage(), this.getX(), this.getY(), null);

        // 解救进度条
        if (state == State.RESCUING) {
            long progress = System.currentTimeMillis() - rescueStartTime;
            int barW = (int) (60 * progress / RESCUE_DURATION);
            g.setColor(java.awt.Color.GREEN);
            g.fillRect(this.getX(), this.getY() - 10, barW, 5);
            g.setColor(java.awt.Color.WHITE);
            g.drawRect(this.getX(), this.getY() - 10, 60, 5);
        }
    }
}
```

---

### 步骤 10：扩展 GameListener

**文件**：`src/com/tedu/controller/GameListener.java`

```java
package com.tedu.controller;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.tedu.element.ElementObj;
import com.tedu.element.Player;
import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;

public class GameListener implements KeyListener, MouseListener {

    private ElementManager em = ElementManager.getManager();
    private Set<Integer> set = new HashSet<>();

    private int mouseX = 0;
    private int mouseY = 0;
    private boolean mousePressed = false;

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (set.contains(key)) return;
        set.add(key);
        dispatchKey(true, key);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        if (!set.contains(key)) return;
        set.remove(key);
        dispatchKey(false, key);
    }

    private void dispatchKey(boolean bl, int key) {
        List<ElementObj> players = em.getElementsByKey(GameElement.PLAYER);
        for (ElementObj obj : players) {
            obj.keyClick(bl, key);
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            mousePressed = true;
            updateMouse(e);
            setPlayerAttack(true);
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            mousePressed = false;
            setPlayerAttack(false);
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {}

    @Override
    public void mouseEntered(MouseEvent e) {}

    @Override
    public void mouseExited(MouseEvent e) {}

    @Override
    public void mouseDragged(MouseEvent e) {} // 若需持续瞄准可扩展 MouseMotionListener

    private void updateMouse(MouseEvent e) {
        this.mouseX = e.getX();
        this.mouseY = e.getY();
    }

    private void setPlayerAttack(boolean attack) {
        List<ElementObj> players = em.getElementsByKey(GameElement.PLAYER);
        for (ElementObj obj : players) {
            if (obj instanceof Player) {
                ((Player) obj).setMouseAttack(attack);
            }
        }
    }

    public int getMouseX() { return mouseX; }
    public int getMouseY() { return mouseY; }
    public boolean isMousePressed() { return mousePressed; }
}
```

---

### 步骤 11：修改 GameJFrame 绑定鼠标监听

**文件**：`src/com/tedu/show/GameJFrame.java`

在 `start()` 方法中添加：

```java
if (keyListener != null) {
    this.addKeyListener(keyListener);
}
// 新增：鼠标监听
if (keyListener instanceof java.awt.event.MouseListener) {
    this.addMouseListener((java.awt.event.MouseListener) keyListener);
}
```

---

### 步骤 12：实现 HUD

**文件**：`src/com/tedu/show/HUD.java`

```java
package com.tedu.show;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.util.List;

import com.tedu.element.Boss;
import com.tedu.element.ElementObj;
import com.tedu.element.Player;
import com.tedu.controller.LevelManager;
import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;

public class HUD {

    public void draw(Graphics g) {
        drawPlayerHp(g);
        drawLevel(g);
        drawBossHp(g);
        drawButtons(g);
    }

    private void drawPlayerHp(Graphics g) {
        List<ElementObj> players = ElementManager.getManager().getElementsByKey(GameElement.PLAYER);
        if (players.isEmpty()) return;
        Player p = (Player) players.get(0);
        int hp = p.getHp();
        int max = p.getMaxHp();

        g.setColor(Color.BLACK);
        g.fillRect(20, 20, 204, 24);
        g.setColor(Color.RED);
        g.fillRect(22, 22, (int) (200 * hp / (double) max), 20);
        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.BOLD, 14));
        g.drawString("HP: " + hp + "/" + max, 30, 38);
    }

    private void drawLevel(Graphics g) {
        g.setColor(Color.YELLOW);
        g.setFont(new Font("微软雅黑", Font.BOLD, 24));
        String text = "关卡 " + LevelManager.getInstance().getCurrentLevel();
        int sw = g.getFontMetrics().stringWidth(text);
        g.drawString(text, (GameJFrame.GameX - sw) / 2, 40);
    }

    private void drawBossHp(Graphics g) {
        List<ElementObj> bosses = ElementManager.getManager().getElementsByKey(GameElement.BOSS);
        if (bosses.isEmpty()) return;
        Boss boss = (Boss) bosses.get(0);
        int hp = boss.getHp();
        int max = boss.getMaxHp();

        int barW = 400;
        int x = (GameJFrame.GameX - barW) / 2;
        int y = 70;

        g.setColor(Color.BLACK);
        g.fillRect(x - 2, y - 2, barW + 4, 24);
        g.setColor(Color.ORANGE);
        g.fillRect(x, y, (int) (barW * hp / (double) max), 20);
        g.setColor(Color.WHITE);
        g.drawRect(x, y, barW, 20);
        g.drawString("BOSS", x + barW + 10, y + 16);
    }

    private void drawButtons(Graphics g) {
        // 设置按钮
        g.setColor(Color.GRAY);
        g.fillRect(GameJFrame.GameX - 120, 20, 100, 30);
        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.BOLD, 14));
        g.drawString("设置/退出", GameJFrame.GameX - 110, 40);
    }
}
```

---

### 步骤 13：扩展 GameMainJPanel

**文件**：`src/com/tedu/show/GameMainJPanel.java`

```java
package com.tedu.show;

import java.awt.Color;
import java.awt.Graphics;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;

import com.tedu.controller.LevelManager;
import com.tedu.element.ElementObj;
import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;

public class GameMainJPanel extends JPanel implements Runnable {

    private ElementManager em;
    private HUD hud = new HUD();

    public GameMainJPanel() {
        init();
    }

    public void init() {
        em = ElementManager.getManager();
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);

        // 关卡切换闪烁效果
        if (LevelManager.getInstance().isInTransitionEffect()) {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, getWidth(), getHeight());
            return;
        }

        Map<GameElement, List<ElementObj>> all = em.getGameElements();
        for (GameElement ge : GameElement.values()) {
            List<ElementObj> list = all.get(ge);
            if (list == null) continue;
            for (int i = 0; i < list.size(); i++) {
                ElementObj obj = list.get(i);
                obj.showElement(g);
            }
        }

        hud.draw(g);
    }

    @Override
    public void run() {
        while (true) {
            this.repaint();
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
```

---

### 步骤 14：修改 GameThread 主流程

**文件**：`src/com/tedu/controller/GameThread.java`

```java
package com.tedu.controller;

import java.util.List;
import java.util.Map;

import com.tedu.element.Boss;
import com.tedu.element.ElementObj;
import com.tedu.element.Hostage;
import com.tedu.element.Player;
import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;
import com.tedu.manager.GameLoad;

public class GameThread extends Thread {

    private ElementManager em;
    private LevelManager lm;

    public GameThread() {
        em = ElementManager.getManager();
        lm = LevelManager.getInstance();
    }

    @Override
    public void run() {
        while (true) {
            gameLoad();
            gameRun();
            gameOver();
            try {
                sleep(50);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private void gameLoad() {
        GameLoad.loadImg();
        GameLoad.loadAnimationConfig();
        GameLoad.loadObj();
        lm.loadLevel(1);
        GameLoad.loadPlay(); // 生成玩家
    }

    private void gameRun() {
        long gameTime = 0L;
        while (true) {
            // 关卡切换中
            if (lm.isTransitioning()) {
                gameTime++;
                sleep10();
                continue;
            }

            Map<GameElement, List<ElementObj>> all = em.getGameElements();
            moveAndUpdate(all, gameTime);

            updateCamera();
            updatePlaneSpawner(gameTime);
            updateHostage();
            checkLevelClear();

            gameTime++;
            sleep10();
        }
    }

    private void updateCamera() {
        List<ElementObj> players = em.getElementsByKey(GameElement.PLAYER);
        if (!players.isEmpty()) {
            Player p = (Player) players.get(0);
            lm.updateCamera(p.getX());
        }
    }

    private void updatePlaneSpawner(long gameTime) {
        int interval = GameLoad.getLevelInt("planeInterval", 300);
        if (gameTime % interval == 0) {
            ElementObj planeObj = GameLoad.getObj("plane");
            if (planeObj == null) return;
            int y = 30 + (int) (Math.random() * 100);
            String dir = Math.random() > 0.5 ? "R" : "L";
            int startX = dir.equals("R") ? -150 : 1500;
            int speed = GameLoad.getLevelInt("planeBombSpeed", 2);
            int count = GameLoad.getLevelInt("planeBombCount", 1);
            ElementObj plane = planeObj.createElement(
                startX + "," + y + "," + dir + ",2000," + speed);
            em.addElement(plane, GameElement.PLANE);
        }
    }

    private void updateHostage() {
        List<ElementObj> hostages = em.getElementsByKey(GameElement.HOSTAGE);
        if (hostages.isEmpty()) return;
        Hostage hostage = (Hostage) hostages.get(0);

        // 检查 BOSS 是否死亡
        List<ElementObj> bosses = em.getElementsByKey(GameElement.BOSS);
        boolean bossDead = true;
        for (ElementObj b : bosses) {
            if (b.isLive()) {
                bossDead = false;
                break;
            }
        }

        if (!bossDead) return;

        List<ElementObj> players = em.getElementsByKey(GameElement.PLAYER);
        if (players.isEmpty()) return;
        Player p = (Player) players.get(0);

        if (p.pk(hostage)) {
            hostage.startRescue();
        }
        hostage.updateRescue();

        if (hostage.isRescued()) {
            // 可触发通关或下一关
        }
    }

    private void checkLevelClear() {
        List<ElementObj> enemies = em.getElementsByKey(GameElement.ENEMY);
        List<ElementObj> knife = em.getElementsByKey(GameElement.KNIFE_ENEMY);
        List<ElementObj> bosses = em.getElementsByKey(GameElement.BOSS);

        boolean enemyAlive = false;
        for (ElementObj e : enemies) if (e.isLive()) enemyAlive = true;
        for (ElementObj e : knife) if (e.isLive()) enemyAlive = true;
        for (ElementObj b : bosses) if (b.isLive()) enemyAlive = true;

        if (enemyAlive) return;

        List<ElementObj> players = em.getElementsByKey(GameElement.PLAYER);
        if (players.isEmpty()) return;
        Player p = (Player) players.get(0);

        if (lm.canGoNextLevel() && p.getX() >= lm.getCameraOffsetX() + GameJFrame.GameX - 80) {
            lm.startTransition();
            new Thread(() -> {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                lm.nextLevel();
            }).start();
        }
    }

    public void moveAndUpdate(Map<GameElement, List<ElementObj>> all, long gameTime) {
        for (GameElement ge : GameElement.values()) {
            List<ElementObj> list = all.get(ge);
            if (list == null) continue;
            for (int i = list.size() - 1; i >= 0; i--) {
                ElementObj obj = list.get(i);
                if (!obj.isLive()) {
                    obj.die();
                    list.remove(i);
                    continue;
                }
                obj.model(gameTime);
            }
        }
    }

    private void gameOver() {}

    private void sleep10() {
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
```

---

### 步骤 15：配置 obj.pro

**文件**：`src/com/tedu/text/obj.pro`

在成员 A 的基础上追加：

```properties
play=com.tedu.element.Player
enemy=com.tedu.element.Enemy
knife_enemy=com.tedu.element.KnifeEnemy
player_bullet=com.tedu.element.PlayerBullet
enemy_bullet=com.tedu.element.EnemyBullet
explosion=com.tedu.element.Explosion

# 成员 B 添加
background=com.tedu.element.Background
plane=com.tedu.element.Plane
bomb=com.tedu.element.Bomb
boss=com.tedu.element.Boss
hostage=com.tedu.element.Hostage
```

---

### 步骤 16：配置 animation.pro

**文件**：`src/com/tedu/text/animation.pro`

在成员 A 的基础上追加：

```properties
# 飞机
plane_left=飞机/plane,0,2,1
plane_right=飞机/plane_fly,0,3,1

# 炸弹
bomb_plane=子弹/plane_bomb,0,3,1
bomb_enemy=子弹/bomb,1,2,1
bomb_boss=子弹/boss_bomb

# BOSS
boss_idle=boss/D_boss,1,16,1
boss_attack=Enemy/boss_lv/boss_attack,0,120,3

# 人质
hostage_tied_ground=人质/oder,0,9,1
hostage_tied_tree=人质/oder,10,19,1
hostage_run=人质/oder,20,37,1
```

---

### 步骤 17：音效接入（可选）

**文件**：`src/com/tedu/manager/SoundManager.java`

```java
package com.tedu.manager;

import java.io.File;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class SoundManager {

    public static void playWav(String path) {
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(AudioSystem.getAudioInputStream(new File(path)));
            clip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void play(String name) {
        playWav("music/" + name + ".wav");
    }
}
```

**触发点**：
- 玩家射击：`SoundManager.play("fire")`
- 爆炸：`SoundManager.play("die")` 或 `"buzi"`
- BOSS 出现：`SoundManager.play("boss_lv")`
- 背景音乐：循环播放 `music/music (1).mp3`（MP3 需要额外库如 JavaFX 或 JLayer）

---

## 五、与成员 A 的接口约定

| 约定项 | 说明 |
|---|---|
| `GameElement` 枚举 | 新增 BACKGROUND, PLAYER, ENEMY, KNIFE_ENEMY, BOSS, PLAYER_BULLET, ENEMY_BULLET, PLANE, BOMB, EXPLOSION, HOSTAGE, UI_HUD |
| `Player` 类 | 成员 A 提供 `setMouseAttack(boolean)`、`getHp()`、`getMaxHp()`、`getX()`、`getY()`、`getDir()` |
| `Enemy` 类 | 成员 A 提供 `takeDamage(int)`，死亡后 `setLive(false)` |
| `Explosion` 类 | 成员 A 提供，Bomb/Enemy 死亡时调用 |
| 玩家出生 | 成员 B 在 `gameLoad()` 中调用 `GameLoad.loadPlay()`，传入地面 Y 坐标 |
| 边界限制 | `LevelManager.GROUND_TOP` 和 `GROUND_BOTTOM` 供 Player 限制移动范围 |
| 相机偏移 | `LevelManager.getCameraOffsetX()` 供成员 A 限制玩家左边界 |

---

## 六、测试清单

- [ ] 窗口尺寸为 1411×560，标题为“合金弹头 - MVC 版”。
- [ ] 第 1~3 关显示 `backimage.jpg` 的对应区域。
- [ ] 第 4~6 关显示 `backimage1.gif` 的缩放区域。
- [ ] 相机跟随玩家，玩家移动到右边界可触发下一关。
- [ ] 关卡切换时有白屏闪烁效果。
- [ ] 飞机按关卡配置频率出现并投弹。
- [ ] 炸弹下落到地面后触发爆炸。
- [ ] 第 3、6 关生成 BOSS 和人质。
- [ ] BOSS 追击玩家并发射子弹，头顶/顶部显示血条。
- [ ] BOSS 死亡后玩家靠近人质 1 秒，人质开始向右逃跑。
- [ ] HUD 显示玩家血量、关卡号、BOSS 血条、设置按钮。
- [ ] WASD、空格、Shift、鼠标左键都能正确响应。

---

## 七、常见错误排查

| 现象 | 原因 | 解决 |
|---|---|---|
| 背景不显示或错位 | 相机偏移计算错误 | 检查 `LevelManager.getCameraOffsetX()` 和 `Background.showElement()` |
| 关卡不切换 | 敌人未全部死亡或玩家未到边界 | 检查 `checkLevelClear()` 条件 |
| 飞机不投弹 | `Plane.add()` 未调用或 bomb 未配置 | 确认 `obj.pro` 有 `bomb` 映射 |
| BOSS 血条不显示 | `GameElement.BOSS` 列表为空 | 确认第 3、6 关生成了 BOSS |
| 人质不解救 | 碰撞检测或状态未切换 | 检查 `Hostage.startRescue()` 调用条件 |
| 鼠标点击无效 | 未将 `GameListener` 注册为鼠标监听 | 在 `GameJFrame.start()` 中添加 |

package com.tedu.controller;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Properties;

import com.tedu.element.ElementObj;
import com.tedu.element.Player;
import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;
import com.tedu.manager.GameLoad;

/**
 * 关卡管理器：负责关卡进度、敌人生成、相机偏移、关卡完成判定。
 * 关卡配置从 level{n}.pro 读取。
 */
public class LevelManager {

    // ====== 关卡配置（当前关卡） ======
    private int currentLevel = 1;
    private int maxLevel = 6;

    // 从配置读取
    private int enemyCount;
    private int knifeEnemyCount;
    private int planeInterval; // 飞机投弹间隔（tick），0=不生成飞机
    private boolean hasBoss;
    private String bossType;   // "green" 或 "knife"
    private boolean hasHostage;
    private String levelName;

    // ====== 地面 / 窗口常量 ======
    public static final int WINDOW_WIDTH = 1411;
    public static final int WINDOW_HEIGHT = 560;
    public static final int GROUND_TOP = 420;    // 地面顶部Y
    public static final int GROUND_BOTTOM = 560;  // 地面底部Y

    // ====== 相机 ======
    private static int cameraOffsetX = 0;
    private static int levelWidth = WINDOW_WIDTH * 2; // 关卡宽度

    // ====== 敌人生成计数 ======
    private int spawnedEnemyCount = 0;
    private int spawnedKnifeCount = 0;
    private long lastEnemySpawnTime = 0;
    private long enemySpawnInterval = 120; // 每120 tick生成一个敌人
    private int planeTickCounter = 0;
    private boolean bossSpawned = false;
    private boolean hostageSpawned = false;

    // ====== 关卡状态 ======
    private boolean levelComplete = false;
    private boolean transitioning = false;
    private long transitionStartTime = 0;
    private static final long TRANSITION_DURATION = 1500; // 过渡1.5秒

    // ====== 单例 ======
    private static LevelManager instance;

    public static LevelManager getInstance() {
        if (instance == null) {
            instance = new LevelManager();
        }
        return instance;
    }

    private LevelManager() {}

    /**
     * 初始化/重置关卡管理器，加载指定关卡配置。
     */
    public void initLevel(int level) {
        this.currentLevel = level;
        this.levelComplete = false;
        this.transitioning = false;
        this.cameraOffsetX = 0;
        this.spawnedEnemyCount = 0;
        this.spawnedKnifeCount = 0;
        this.lastEnemySpawnTime = 0;
        this.planeTickCounter = 0;
        this.bossSpawned = false;
        this.hostageSpawned = false;
        loadLevelConfig(level);
    }

    /**
     * 从 level{n}.pro 加载关卡配置。
     */
    private void loadLevelConfig(int levelId) {
        String url = "com/tedu/text/level" + levelId + ".pro";
        ClassLoader loader = LevelManager.class.getClassLoader();
        InputStream is = loader.getResourceAsStream(url);
        Properties pro = new Properties();
        if (is == null) {
            System.out.println("关卡配置 " + url + " 不存在，使用默认值");
            setDefaults();
            return;
        }
        try {
            pro.load(new InputStreamReader(is, "UTF-8"));
            enemyCount = getInt(pro, "enemyCount", 5);
            knifeEnemyCount = getInt(pro, "knifeEnemyCount", 0);
            planeInterval = getInt(pro, "planeInterval", 0);
            hasBoss = "true".equalsIgnoreCase(pro.getProperty("hasBoss", "false"));
            bossType = pro.getProperty("bossType", "green");
            hasHostage = "true".equalsIgnoreCase(pro.getProperty("hasHostage", "false"));
            levelName = pro.getProperty("levelName", "MISSION " + levelId);
        } catch (IOException e) {
            e.printStackTrace();
            setDefaults();
        }
    }

    private void setDefaults() {
        enemyCount = 5;
        knifeEnemyCount = 0;
        planeInterval = 0;
        hasBoss = false;
        bossType = "green";
        hasHostage = false;
        levelName = "MISSION";
    }

    private int getInt(Properties pro, String key, int def) {
        try {
            return Integer.parseInt(pro.getProperty(key, String.valueOf(def)));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    /**
     * 每tick调用：生成敌人、飞机，更新相机，检查关卡完成。
     */
    public void update(long gameTime) {
        if (levelComplete || transitioning) return;

        ElementManager em = ElementManager.getManager();

        // 1. 逐步生成普通敌人
        if (spawnedEnemyCount < enemyCount && gameTime - lastEnemySpawnTime > enemySpawnInterval) {
            lastEnemySpawnTime = gameTime;
            spawnEnemy(em, false);
            spawnedEnemyCount++;
        }

        // 2. 逐步生成持刀敌人
        if (spawnedKnifeCount < knifeEnemyCount && gameTime - lastEnemySpawnTime > enemySpawnInterval * 2) {
            spawnEnemy(em, true);
            spawnedKnifeCount++;
        }

        // 3. 生成飞机
        if (planeInterval > 0) {
            planeTickCounter++;
            if (planeTickCounter >= planeInterval) {
                planeTickCounter = 0;
                spawnPlane(em);
            }
        }

        // 4. 生成 BOSS（所有普通敌人消灭后）
        if (hasBoss && !bossSpawned && spawnedEnemyCount >= enemyCount) {
            int bossAlive = em.getElementsByKey(GameElement.BOSS).size();
            if (bossAlive == 0) {
                spawnBoss(em);
                bossSpawned = true;
                // 人质随Boss一起出现，玩家可以看到
                if (hasHostage && !hostageSpawned) {
                    spawnHostage(em);
                    hostageSpawned = true;
                }
            }
        }

        // 5. 人质已随Boss生成，此处不再重复生成

        // 6. 更新相机：跟随玩家
        updateCamera(em);

        // 7. 检查关卡完成（所有人质获救 或 无boss无hostage时所有敌人消灭）
        checkLevelComplete(em);
    }

    private void spawnEnemy(ElementManager em, boolean isKnife) {
        String key = isKnife ? "knife_enemy" : "enemy";
        ElementObj factory = GameLoad.getObj(key);
        if (factory == null) return;

        // 在可见屏幕右侧区域生成（相机感知）
        int x = cameraOffsetX + WINDOW_WIDTH / 2 + (int)(Math.random() * (WINDOW_WIDTH / 2 - 100));
        int y = GROUND_TOP + (int)(Math.random() * (GROUND_BOTTOM - GROUND_TOP - 70));
        String dir = Math.random() > 0.5 ? "L" : "R";
        ElementObj enemy = factory.createElement(x + "," + y + "," + dir);
        GameElement ge = isKnife ? GameElement.KNIFE_ENEMY : GameElement.ENEMY;
        em.addElement(enemy, ge);
    }

    private void spawnPlane(ElementManager em) {
        ElementObj factory = GameLoad.getObj("plane");
        if (factory == null) return;
        int x = WINDOW_WIDTH + 50;
        int y = 50 + (int)(Math.random() * 100);
        ElementObj plane = factory.createElement(x + "," + y);
        em.addElement(plane, GameElement.PLANE);
    }

    private void spawnBoss(ElementManager em) {
        ElementObj factory = GameLoad.getObj("boss");
        if (factory == null) return;
        // Boss出现在可见屏幕右侧区域
        int x = cameraOffsetX + WINDOW_WIDTH / 2 + 200;
        // Boss脚底对齐地面：精灵图181px高，底部应贴GROUND_BOTTOM
        int y = GROUND_BOTTOM - 181;
        ElementObj boss = factory.createElement(x + "," + y + "," + bossType);
        em.addElement(boss, GameElement.BOSS);
    }

    private void spawnHostage(ElementManager em) {
        ElementObj factory = GameLoad.getObj("hostage");
        if (factory == null) return;
        // 人质出现在可见屏幕中央偏左
        int x = cameraOffsetX + WINDOW_WIDTH / 3;
        int y = GROUND_TOP + 20;
        ElementObj hostage = factory.createElement(x + "," + y);
        em.addElement(hostage, GameElement.HOSTAGE);
    }

    private void updateCamera(ElementManager em) {
        java.util.List<ElementObj> players = em.getElementsByKey(GameElement.PLAYER);
        if (players.isEmpty()) return;
        Player player = (Player) players.get(0);
        int playerScreenX = player.getX() - cameraOffsetX;
        // 玩家超过屏幕中间时滚动
        if (playerScreenX > WINDOW_WIDTH / 2) {
            cameraOffsetX = player.getX() - WINDOW_WIDTH / 2;
        }
        if (cameraOffsetX < 0) cameraOffsetX = 0;
        int maxOffset = levelWidth - WINDOW_WIDTH;
        if (cameraOffsetX > maxOffset) cameraOffsetX = maxOffset;
    }

    private void checkLevelComplete(ElementManager em) {
        // 有人质的关卡：所有人质获救即过关
        if (hasHostage) {
            java.util.List<ElementObj> hostages = em.getElementsByKey(GameElement.HOSTAGE);
            if (hostageSpawned && hostages.isEmpty()) {
                triggerLevelComplete();
            }
            return;
        }
        // 无boss无hostage：所有敌人消灭即过关
        if (!hasBoss) {
            int enemies = em.getElementsByKey(GameElement.ENEMY).size()
                        + em.getElementsByKey(GameElement.KNIFE_ENEMY).size();
            if (spawnedEnemyCount >= enemyCount && enemies == 0) {
                triggerLevelComplete();
            }
        }
        // 有boss无hostage：boss死亡即过关
        if (hasBoss && !hasHostage) {
            if (bossSpawned && em.getElementsByKey(GameElement.BOSS).size() == 0) {
                triggerLevelComplete();
            }
        }
    }

    private void triggerLevelComplete() {
        levelComplete = true;
        transitioning = true;
        transitionStartTime = System.currentTimeMillis();
        System.out.println("★ " + levelName + " 完成！");
    }

    /**
     * 检查是否正在过渡，以及是否应该进入下一关。
     */
    public boolean shouldAdvanceLevel() {
        if (!transitioning) return false;
        return System.currentTimeMillis() - transitionStartTime > TRANSITION_DURATION;
    }

    /**
     * 进入下一关。
     */
    public void nextLevel() {
        if (currentLevel < maxLevel) {
            currentLevel++;
        } else {
            currentLevel = 1; // 循环回第一关
        }
        transitioning = false;
        levelComplete = false;
    }

    // ====== Getters ======
    public int getCurrentLevel() { return currentLevel; }
    public int getMaxLevel() { return maxLevel; }
    public boolean isLevelComplete() { return levelComplete; }
    public boolean isTransitioning() { return transitioning; }
    public long getTransitionStartTime() { return transitionStartTime; }
    public String getLevelName() { return levelName; }
    public boolean hasBoss() { return hasBoss; }
    public boolean hasHostage() { return hasHostage; }

    public static int getCameraOffsetX() { return cameraOffsetX; }
    public static void setCameraOffsetX(int offset) { cameraOffsetX = offset; }
    public static int getLevelWidth() { return levelWidth; }
    public static void setLevelWidth(int w) { levelWidth = w; }
}

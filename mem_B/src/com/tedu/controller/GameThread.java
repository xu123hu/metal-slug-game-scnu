package com.tedu.controller;

import java.util.List;
import java.util.Map;

import com.tedu.element.Boss;
import com.tedu.element.Bullet;
import com.tedu.element.ElementObj;
import com.tedu.element.Enemy;
import com.tedu.element.EnemyBullet;
import com.tedu.element.Player;
import com.tedu.element.PlayerBullet;
import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;
import com.tedu.manager.GameLoad;

/**
 * 游戏主线程：加载、运行、回收、碰撞检测。
 * 集成 LevelManager 实现关卡管理。
 */
public class GameThread extends Thread {

    private ElementManager em;

    /** 游戏结束标志 */
    public static volatile boolean gameOver = false;
    /** 重新开始请求 */
    public static volatile boolean restartRequested = false;
    /** 暂停标志（由 UIManager 控制） */
    public static volatile boolean paused = false;
    /** 就绪标志：UIManager 在 startLevel() 中设为 true，通知 GameThread 开始游戏循环 */
    public static volatile boolean ready = false;

    public GameThread() {
        em = ElementManager.getManager();
    }

    @Override
    public void run() {
        // 等待 UIManager 通知开始（用户从菜单进入游戏）
        while (!ready) {
            try { sleep(100); } catch (Exception ex) {}
        }
        // 资源已在后台加载，直接进入游戏循环
        while (true) {
            gameRun();
            gameOver();
            // 等待下一次开始（UIManager.startLevel 会重置 ready）
            ready = false;
            while (!ready) {
                try { sleep(100); } catch (Exception ex) {}
            }
        }
    }

    /**
     * 游戏加载。
     */
    private void gameLoad() {
        GameLoad.loadImg();        // 加载单张图片
        GameLoad.loadPlay();       // 加载玩家、动画配置、关卡初始化
    }

    /**
     * 游戏运行主循环。
     */
    private void gameRun() {
        long gameTime = 0L;
        LevelManager lm = LevelManager.getInstance();

        while (true) {
            Map<GameElement, List<ElementObj>> all = em.getGameElements();

            // 关卡管理：敌人生成、飞机、BOSS、相机
            lm.update(gameTime);

            moveAndUpdate(all, gameTime);
            checkCollisions();

            // 游戏结束检查：玩家列表为空 = 玩家死亡后已移除
            List<ElementObj> playersCheck = em.getElementsByKey(GameElement.PLAYER);
            if (playersCheck.isEmpty() && !gameOver) {
                gameOver = true;
                System.out.println("=== GAME OVER ===");
            }

            // 重启逻辑
            if (restartRequested) {
                restartRequested = false;
                gameOver = false;
                clearLevelElements();
                lm.initLevel(1);
                GameLoad.reloadBackground();
                ElementObj playerFactory = GameLoad.getObj("play");
                if (playerFactory != null) {
                    ElementObj player = playerFactory.createElement("100,480");
                    em.addElement(player, GameElement.PLAYER);
                }
                gameTime = 0;
                continue;
            }

            // 游戏结束时暂停游戏循环
            if (gameOver) {
                try { sleep(100); } catch (Exception ex) {}
                continue;
            }

            // 关卡过渡判定
            if (lm.shouldAdvanceLevel()) {
                System.out.println(">>> 进入下一关...");
                // 清除场上所有敌人/子弹/爆炸
                clearLevelElements();
                // 进入下一关
                lm.nextLevel();
                lm.initLevel(lm.getCurrentLevel());
                // 重新加载背景
                GameLoad.reloadBackground();
                // 玩家回血
                healPlayer();
                gameTime = 0;
                continue; // 继续循环，不重新加载玩家
            }

            gameTime++;

            // 暂停时只 sleep，不执行游戏逻辑
            if (paused) {
                try { sleep(100); } catch (Exception ex) {}
                continue;
            }

            try {
                sleep(10);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 清除关卡元素（关卡切换时）。
     */
    private void clearLevelElements() {
        em.getElementsByKey(GameElement.ENEMY).clear();
        em.getElementsByKey(GameElement.KNIFE_ENEMY).clear();
        em.getElementsByKey(GameElement.BOSS).clear();
        em.getElementsByKey(GameElement.PLAYER_BULLET).clear();
        em.getElementsByKey(GameElement.ENEMY_BULLET).clear();
        em.getElementsByKey(GameElement.BOMB).clear();
        em.getElementsByKey(GameElement.EXPLOSION).clear();
        em.getElementsByKey(GameElement.HOSTAGE).clear();
        em.getElementsByKey(GameElement.PLANE).clear();
    }

    /**
     * 关卡切换后给玩家回血。
     */
    private void healPlayer() {
        List<ElementObj> players = em.getElementsByKey(GameElement.PLAYER);
        if (!players.isEmpty()) {
            Player player = (Player) players.get(0);
            player.takeDamage(-30); // 回30血（takeDamage负数=回血）
        }
    }

    /**
     * 碰撞检测。
     */
    private void checkCollisions() {
        List<ElementObj> playerBullets = em.getElementsByKey(GameElement.PLAYER_BULLET);
        List<ElementObj> enemyBullets = em.getElementsByKey(GameElement.ENEMY_BULLET);
        List<ElementObj> enemies = em.getElementsByKey(GameElement.ENEMY);
        List<ElementObj> knifeEnemies = em.getElementsByKey(GameElement.KNIFE_ENEMY);
        List<ElementObj> bosses = em.getElementsByKey(GameElement.BOSS);
        List<ElementObj> players = em.getElementsByKey(GameElement.PLAYER);
        List<ElementObj> bombs = em.getElementsByKey(GameElement.BOMB);

        Player player = players.isEmpty() ? null : (Player) players.get(0);

        // 玩家子弹 vs 普通敌人
        for (ElementObj b : playerBullets) {
            PlayerBullet bullet = (PlayerBullet) b;
            if (!bullet.isLive()) continue;
            for (ElementObj e : enemies) {
                Enemy enemy = (Enemy) e;
                if (bullet.pk(enemy)) {
                    enemy.takeDamage(bullet.getDamage());
                    bullet.setLive(false);
                    break;
                }
            }
        }

        // 玩家子弹 vs 持刀敌人
        for (ElementObj b : playerBullets) {
            PlayerBullet bullet = (PlayerBullet) b;
            if (!bullet.isLive()) continue;
            for (ElementObj e : knifeEnemies) {
                Enemy enemy = (Enemy) e;
                if (bullet.pk(enemy)) {
                    enemy.takeDamage(bullet.getDamage());
                    bullet.setLive(false);
                    break;
                }
            }
        }

        // 玩家子弹 vs BOSS
        for (ElementObj b : playerBullets) {
            PlayerBullet bullet = (PlayerBullet) b;
            if (!bullet.isLive()) continue;
            for (ElementObj bossObj : bosses) {
                Boss boss = (Boss) bossObj;
                if (bullet.pk(boss)) {
                    boss.takeDamage(bullet.getDamage());
                    bullet.setLive(false);
                    break;
                }
            }
        }

        // 玩家子弹 vs 飞机（E键仰射可打飞机）
        List<ElementObj> planes = em.getElementsByKey(GameElement.PLANE);
        for (ElementObj b : playerBullets) {
            PlayerBullet bullet = (PlayerBullet) b;
            if (!bullet.isLive()) continue;
            for (ElementObj planeObj : planes) {
                if (bullet.pk(planeObj)) {
                    bullet.setLive(false);
                    planeObj.setLive(false);
                    // 生成爆炸效果
                    ElementObj explosionFactory = GameLoad.getObj("explosion");
                    if (explosionFactory != null) {
                        ElementObj exp = explosionFactory.createElement(
                            planeObj.getX() + "," + planeObj.getY());
                        em.addElement(exp, GameElement.EXPLOSION);
                    }
                    break;
                }
            }
        }

        // 敌人子弹 vs 玩家
        if (player != null) {
            for (ElementObj b : enemyBullets) {
                EnemyBullet bullet = (EnemyBullet) b;
                if (bullet.pk(player)) {
                    player.takeDamage(bullet.getDamage());
                    bullet.setLive(false);
                }
            }

            // 炸弹 vs 玩家
            for (ElementObj bombObj : bombs) {
                if (bombObj.pk(player)) {
                    player.takeDamage(25);
                    bombObj.setLive(false);
                }
            }
        }
    }

    /**
     * 遍历所有元素，执行 model() 模板方法，并移除死亡元素。
     */
    public void moveAndUpdate(Map<GameElement, List<ElementObj>> all, long gameTime) {
        for (GameElement ge : GameElement.values()) {
            List<ElementObj> list = all.get(ge);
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

    /**
     * 关卡结束回收。
     */
    private void gameOver() {
    }
}

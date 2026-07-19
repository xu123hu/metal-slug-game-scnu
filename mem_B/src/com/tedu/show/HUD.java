package com.tedu.show;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;

import com.tedu.controller.GameThread;
import com.tedu.controller.LevelManager;
import com.tedu.element.Boss;
import com.tedu.element.ElementObj;
import com.tedu.element.Player;
import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;

/**
 * HUD：绘制玩家血条、关卡名称、BOSS血条。
 * 在 GameMainJPanel.paint() 最后调用 drawHUD(g)。
 */
public class HUD {

    private static final int BAR_X = 20;
    private static final int BAR_Y = 20;
    private static final int BAR_WIDTH = 200;
    private static final int BAR_HEIGHT = 18;

    private static final Font FONT_NAME = new Font("微软雅黑", Font.BOLD, 16);
    private static final Font FONT_LEVEL = new Font("微软雅黑", Font.BOLD, 20);
    private static final Font FONT_BOSS = new Font("微软雅黑", Font.BOLD, 14);

    /**
     * 在面板上绘制 HUD。
     */
    public static void drawHUD(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        ElementManager em = ElementManager.getManager();
        LevelManager lm = LevelManager.getInstance();

        // 1. 玩家血条
        List<ElementObj> players = em.getElementsByKey(GameElement.PLAYER);
        if (!players.isEmpty()) {
            Player player = (Player) players.get(0);
            drawPlayerHP(g2d, player);
        }

        // 2. 关卡名称（LevelManager 初始化后才显示）
        if (lm.getLevelName() != null) {
            drawLevelName(g2d);
        }

        // 3. BOSS血条（场上有BOSS时显示）
        List<ElementObj> bosses = em.getElementsByKey(GameElement.BOSS);
        if (!bosses.isEmpty()) {
            Boss boss = (Boss) bosses.get(0);
            drawBossHP(g2d, boss);
        }

        // 4. 过渡白闪效果
        if (lm.isTransitioning()) {
            drawTransition(g2d);
        }

        // 5. 游戏结束画面（不在这里绘制，由 UIManager 处理菜单交互）
        // if (GameThread.gameOver) {
        //     drawGameOver(g2d);
        // }

        g2d.dispose();
    }

    private static void drawPlayerHP(Graphics2D g, Player player) {
        int hp = player.getHp();
        int maxHp = player.getMaxHp();
        float ratio = (float) hp / maxHp;

        // 标签
        g.setFont(FONT_NAME);
        g.setColor(Color.WHITE);
        g.drawString("HP", BAR_X, BAR_Y - 4);

        // 背景
        g.setColor(new Color(60, 60, 60));
        g.fillRoundRect(BAR_X, BAR_Y, BAR_WIDTH, BAR_HEIGHT, 6, 6);

        // 血条（绿→黄→红）
        Color barColor;
        if (ratio > 0.5f) barColor = new Color(0, 200, 0);
        else if (ratio > 0.25f) barColor = new Color(220, 200, 0);
        else barColor = new Color(220, 30, 30);
        g.setColor(barColor);
        g.fillRoundRect(BAR_X, BAR_Y, (int)(BAR_WIDTH * ratio), BAR_HEIGHT, 6, 6);

        // 边框
        g.setColor(Color.WHITE);
        g.drawRoundRect(BAR_X, BAR_Y, BAR_WIDTH, BAR_HEIGHT, 6, 6);

        // 数值
        g.setColor(Color.WHITE);
        g.drawString(hp + "/" + maxHp, BAR_X + BAR_WIDTH + 10, BAR_Y + 14);
    }

    private static void drawLevelName(Graphics2D g) {
        LevelManager lm = LevelManager.getInstance();
        String name = lm.getLevelName();
        if (name == null) return; // LevelManager 尚未初始化
        g.setFont(FONT_LEVEL);
        g.setColor(new Color(255, 255, 100));
        int textWidth = g.getFontMetrics().stringWidth(name);
        g.drawString(name, LevelManager.WINDOW_WIDTH / 2 - textWidth / 2, 30);
    }

    private static void drawBossHP(Graphics2D g, Boss boss) {
        int hp = boss.getHp();
        int maxHp = boss.getMaxHp();
        float ratio = (float) hp / maxHp;

        int bx = LevelManager.WINDOW_WIDTH / 2 - 150;
        int by = LevelManager.WINDOW_HEIGHT - 50;
        int bw = 300;
        int bh = 20;

        // 标签
        g.setFont(FONT_BOSS);
        g.setColor(new Color(255, 80, 80));
        String bossLabel = boss.getBossType() == Boss.BossType.GREEN ? "GREEN BOSS" : "KNIFE BOSS";
        g.drawString(bossLabel, bx, by - 6);

        // 背景
        g.setColor(new Color(60, 60, 60));
        g.fillRoundRect(bx, by, bw, bh, 6, 6);

        // 血条（红色）
        g.setColor(new Color(200, 30, 30));
        g.fillRoundRect(bx, by, (int)(bw * ratio), bh, 6, 6);

        // 边框
        g.setColor(new Color(255, 100, 100));
        g.drawRoundRect(bx, by, bw, bh, 6, 6);

        // 数值
        g.setColor(Color.WHITE);
        g.drawString(hp + "/" + maxHp, bx + bw + 10, by + 15);
    }

    /**
     * 关卡过渡白闪效果。
     */
    private static void drawTransition(Graphics2D g) {
        LevelManager lm = LevelManager.getInstance();
        long elapsed = System.currentTimeMillis() - lm.getTransitionStartTime();
        float progress = Math.min(1.0f, elapsed / 1500f);

        // 前半段渐白，后半段渐透明
        float alpha;
        if (progress < 0.5f) {
            alpha = progress * 2f; // 0→1
        } else {
            alpha = (1f - progress) * 2f; // 1→0
        }
        alpha = Math.max(0, Math.min(1, alpha));

        g.setComposite(java.awt.AlphaComposite.getInstance(
            java.awt.AlphaComposite.SRC_OVER, alpha));
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, LevelManager.WINDOW_WIDTH, LevelManager.WINDOW_HEIGHT);
    }

    /**
     * 游戏结束画面。
     */
    private static void drawGameOver(Graphics2D g) {
        // 半透明黑色遮罩
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, LevelManager.WINDOW_WIDTH, LevelManager.WINDOW_HEIGHT);

        // GAME OVER 文字
        g.setFont(new Font("微软雅黑", Font.BOLD, 48));
        g.setColor(new Color(255, 50, 50));
        String text = "GAME OVER";
        int tw = g.getFontMetrics().stringWidth(text);
        g.drawString(text, LevelManager.WINDOW_WIDTH / 2 - tw / 2, LevelManager.WINDOW_HEIGHT / 2 - 30);

        // 关卡信息
        LevelManager lm = LevelManager.getInstance();
        g.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        g.setColor(new Color(255, 255, 100));
        String levelInfo = "当前关卡: " + (lm.getLevelName() != null ? lm.getLevelName() : "");
        tw = g.getFontMetrics().stringWidth(levelInfo);
        g.drawString(levelInfo, LevelManager.WINDOW_WIDTH / 2 - tw / 2, LevelManager.WINDOW_HEIGHT / 2 + 10);

        // 重新开始提示
        g.setFont(new Font("微软雅黑", Font.PLAIN, 20));
        g.setColor(Color.WHITE);
        String tip = "按 R 键重新开始";
        tw = g.getFontMetrics().stringWidth(tip);
        g.drawString(tip, LevelManager.WINDOW_WIDTH / 2 - tw / 2, LevelManager.WINDOW_HEIGHT / 2 + 50);
    }
}

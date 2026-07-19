package com.tedu.element;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;

import javax.swing.ImageIcon;

import com.tedu.controller.LevelManager;
import com.tedu.manager.AnimationLoader;
import com.tedu.manager.GameLoad;

/**
 * 滚动背景：根据相机偏移绘制背景图。
 * 关卡1-3使用 backimage.jpg（4234×560）
 * 关卡4-6使用 backimage1.gif（1480×224，缩放到窗口大小）
 */
public class Background extends ElementObj {

    private Image bgImage;
    private boolean scaled = false; // 是否需要缩放

    public Background() {}

    @Override
    public ElementObj createElement(String str) {
        this.setX(0);
        this.setY(0);
        this.setW(LevelManager.WINDOW_WIDTH);
        this.setH(LevelManager.WINDOW_HEIGHT);
        loadBackground();
        return this;
    }

    /**
     * 根据当前关卡加载背景图。
     * 使用 AnimationLoader.getBaseDir() 获取绝对路径，避免工作目录问题。
     */
    public void loadBackground() {
        int level = LevelManager.getInstance().getCurrentLevel();
        String baseDir = AnimationLoader.getBaseDir();
        if (level <= 3) {
            // 优先从 imgMap 获取，失败则用绝对路径
            ImageIcon icon = GameLoad.imgMap.get("background");
            if (icon == null || icon.getIconWidth() <= 0) {
                String path = baseDir + "/background/backimage.jpg";
                icon = new ImageIcon(path);
                System.out.println("加载背景: " + path + " size=" + icon.getIconWidth() + "x" + icon.getIconHeight());
            }
            bgImage = icon.getImage();
            scaled = false;
        } else {
            ImageIcon icon = GameLoad.imgMap.get("background2");
            if (icon == null || icon.getIconWidth() <= 0) {
                String path = baseDir + "/background/backimage1.gif";
                icon = new ImageIcon(path);
                System.out.println("加载背景: " + path + " size=" + icon.getIconWidth() + "x" + icon.getIconHeight());
            }
            bgImage = icon.getImage();
            scaled = true;
        }
    }

    @Override
    public void showElement(Graphics g) {
        if (bgImage == null) return;
        int camX = LevelManager.getCameraOffsetX();
        int drawX = -camX;
        if (scaled) {
            // 缩放到窗口大小
            g.drawImage(bgImage, drawX, 0, LevelManager.WINDOW_WIDTH, LevelManager.WINDOW_HEIGHT, null);
            // 重复绘制以实现无缝滚动
            g.drawImage(bgImage, drawX + LevelManager.WINDOW_WIDTH, 0,
                        LevelManager.WINDOW_WIDTH, LevelManager.WINDOW_HEIGHT, null);
        } else {
            g.drawImage(bgImage, drawX, 0, null);
        }
    }

    /**
     * 重新加载背景（关卡切换时调用）。
     */
    public void reloadForLevel() {
        loadBackground();
    }

    @Override
    protected void move() {
        // 背景不需要移动逻辑
    }
}

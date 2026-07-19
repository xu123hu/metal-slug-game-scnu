package com.tedu.element;

import java.awt.Graphics;
import java.util.List;

import javax.swing.ImageIcon;

import com.tedu.controller.LevelManager;
import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;
import com.tedu.manager.GameLoad;

/**
 * 飞机类：从右向左飞行，每隔一段时间投下炸弹。
 * 飞出屏幕左侧后自动销毁。
 */
public class Plane extends ElementObj {

    private int speed = 2;
    private long lastBombTime = 0;
    private static final long BOMB_INTERVAL = 2000; // 每2秒投一次弹
    private boolean firstBombDropped = false;

    public Plane() {}

    @Override
    public ElementObj createElement(String str) {
        String[] parts = str.split(",");
        this.setX(Integer.parseInt(parts[0]));
        this.setY(Integer.parseInt(parts[1]));
        this.setW(80);
        this.setH(40);

        // 设置飞机图片
        List<ImageIcon> frames = GameLoad.animationMap.get("plane");
        if (frames != null && !frames.isEmpty()) {
            this.setIcon(frames.get(0));
            this.setW(this.getIcon().getIconWidth());
            this.setH(this.getIcon().getIconHeight());
        }
        this.lastBombTime = System.currentTimeMillis();
        return this;
    }

    @Override
    protected void move() {
        this.setX(this.getX() - speed);

        // 飞出屏幕左侧则销毁
        if (this.getX() + this.getW() < 0) {
            this.setLive(false);
        }
    }

    @Override
    protected void add(long gameTime) {
        long now = System.currentTimeMillis();
        // 第一颗炸弹在飞行一段距离后投下
        if (!firstBombDropped) {
            if (this.getX() < LevelManager.WINDOW_WIDTH - 200) {
                dropBomb();
                firstBombDropped = true;
                lastBombTime = now;
            }
        } else if (now - lastBombTime > BOMB_INTERVAL) {
            dropBomb();
            lastBombTime = now;
        }
    }

    private void dropBomb() {
        ElementObj factory = GameLoad.getObj("bomb");
        if (factory == null) return;
        int bx = this.getX() + this.getW() / 2;
        int by = this.getY() + this.getH();
        ElementObj bomb = factory.createElement(bx + "," + by);
        ElementManager.getManager().addElement(bomb, GameElement.BOMB);
    }

    @Override
    public void showElement(Graphics g) {
        if (this.getIcon() == null) return;
        g.drawImage(this.getIcon().getImage(), this.getX(), this.getY(), null);
    }
}

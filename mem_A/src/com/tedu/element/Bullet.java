package com.tedu.element;

import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.ImageIcon;

import com.tedu.controller.LevelManager;

/**
 * 子弹抽象基类。
 * 方向 dir："R" 向右，"L" 向左，"UP" 向上。
 */
public abstract class Bullet extends ElementObj {

    protected int damage;
    protected int speed;
    protected String dir;
    protected boolean fromPlayer;

    public Bullet() {}

    @Override
    public ElementObj createElement(String str) {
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
        Graphics2D g2d = (Graphics2D) g.create();
        int x = this.getX();
        int y = this.getY();
        int w = this.getIcon().getIconWidth();
        int h = this.getIcon().getIconHeight();
        if ("UP".equals(dir)) {
            // 向上：旋转 -90°，以子弹中心为旋转点
            int cx = x + w / 2;
            int cy = y + h / 2;
            g2d.rotate(Math.toRadians(-90), cx, cy);
        } else if (dir != null && dir.startsWith("L")) {
            // 向左：水平翻转
            g2d.scale(-1, 1);
            x = -x - w;
        }
        g2d.drawImage(this.getIcon().getImage(), x, y, w, h, null);
        g2d.dispose();
    }

    @Override
    protected void move() {
        if ("UP".equals(dir)) {
            this.setY(this.getY() - speed);
        } else {
            if (dir.startsWith("R")) this.setX(this.getX() + speed);
            else if (dir.startsWith("L")) this.setX(this.getX() - speed);
        }
        if (this.getX() < -50 || this.getX() > LevelManager.getLevelWidth() + 50
            || this.getY() < -50 || this.getY() > 700) {
            this.setLive(false);
        }
    }

    public int getDamage() { return damage; }
    public boolean isFromPlayer() { return fromPlayer; }
}

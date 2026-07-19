package com.tedu.element;

import java.awt.Graphics;
import java.util.List;

import javax.swing.ImageIcon;

import com.tedu.controller.LevelManager;
import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;
import com.tedu.manager.GameLoad;

/**
 * 炸弹类：从空中下落，落地后产生爆炸并销毁。
 */
public class Bomb extends ElementObj {

    private int speed = 3;
    private int damage = 25;
    private List<ImageIcon> frames;

    public Bomb() {}

    @Override
    public ElementObj createElement(String str) {
        String[] parts = str.split(",");
        this.setX(Integer.parseInt(parts[0]));
        this.setY(Integer.parseInt(parts[1]));
        if (parts.length >= 3) this.speed = Integer.parseInt(parts[2]);
        if (parts.length >= 4) this.damage = Integer.parseInt(parts[3]);
        frames = GameLoad.animationMap.get("bomb");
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
        // 落地则爆炸
        if (this.getY() + this.getH() >= LevelManager.GROUND_TOP) {
            explode();
            this.setLive(false);
        }
    }

    private void explode() {
        ElementObj factory = GameLoad.getObj("explosion");
        if (factory == null) return;
        ElementObj exp = factory.createElement(
            (this.getX() - 20) + "," + (LevelManager.GROUND_TOP - 30) + ",grenade");
        ElementManager.getManager().addElement(exp, GameElement.EXPLOSION);
    }

    @Override
    public void showElement(Graphics g) {
        if (this.getIcon() == null) return;
        g.drawImage(this.getIcon().getImage(), this.getX(), this.getY(), null);
    }

    public int getDamage() { return damage; }
}

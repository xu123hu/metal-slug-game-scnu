package com.tedu.element;

import java.awt.Graphics;
import java.util.List;

import javax.swing.ImageIcon;

import com.tedu.manager.GameLoad;

/**
 * 爆炸特效：命中/轰炸后播放一次，结束后自动销毁。
 * 格式："x,y,type"，type 为 bullet 或 grenade。
 */
public class Explosion extends ElementObj {

    private List<ImageIcon> frames;
    private int frameIndex = 0;
    private long lastFrameTime = 0;
    private final long FRAME_INTERVAL = 60;

    public Explosion() {}

    @Override
    public ElementObj createElement(String str) {
        String[] parts = str.split(",");
        this.setX(Integer.parseInt(parts[0]));
        this.setY(Integer.parseInt(parts[1]));
        String type = parts.length >= 3 ? parts[2] : "bullet";
        String key = "grenade".equals(type) ? "grenade_explosion" : "bullet_explosion";
        frames = GameLoad.animationMap.get(key);
        if (frames != null && !frames.isEmpty()) {
            this.setIcon(frames.get(0));
            this.setW(this.getIcon().getIconWidth());
            this.setH(this.getIcon().getIconHeight());
        }
        return this;
    }

    @Override
    protected void updateImage() {
        if (frames == null || frames.isEmpty()) return;
        long now = System.currentTimeMillis();
        if (now - lastFrameTime > FRAME_INTERVAL) {
            frameIndex++;
            lastFrameTime = now;
        }
        if (frameIndex >= frames.size()) {
            this.setLive(false);
            return;
        }
        this.setIcon(frames.get(frameIndex));
    }

    @Override
    public void showElement(Graphics g) {
        if (this.getIcon() == null) return;
        g.drawImage(this.getIcon().getImage(), this.getX(), this.getY(), null);
    }
}

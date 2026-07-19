package com.tedu.element;

import java.util.List;

import javax.swing.ImageIcon;

import com.tedu.manager.GameLoad;

/**
 * 玩家发射的子弹。
 */
public class PlayerBullet extends Bullet {

    public PlayerBullet() {
        this.fromPlayer = true;
    }

    @Override
    public ElementObj createElement(String str) {
        super.createElement(str);
        List<ImageIcon> frames = GameLoad.animationMap.get("player_bullet");
        if (frames != null && !frames.isEmpty()) {
            this.setIcon(frames.get(0));
            this.setW(this.getIcon().getIconWidth());
            this.setH(this.getIcon().getIconHeight());
        }
        return this;
    }
}

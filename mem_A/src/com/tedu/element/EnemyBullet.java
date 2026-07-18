package com.tedu.element;

import java.util.List;

import javax.swing.ImageIcon;

import com.tedu.manager.GameLoad;

/**
 * 敌人发射的子弹。
 */
public class EnemyBullet extends Bullet {

    public EnemyBullet() {
        this.fromPlayer = false;
    }

    @Override
    public ElementObj createElement(String str) {
        super.createElement(str);
        List<ImageIcon> frames = GameLoad.animationMap.get("enemy_bullet");
        if (frames != null && !frames.isEmpty()) {
            this.setIcon(frames.get(0));
            this.setW(this.getIcon().getIconWidth());
            this.setH(this.getIcon().getIconHeight());
        }
        return this;
    }
}

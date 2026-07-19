package com.tedu.element;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;

import javax.swing.ImageIcon;

import com.tedu.manager.GameLoad;

/**
 * 持枪敌人：使用 Zombie 素材，远程射击 + 靠近时近战伤害。
 */
public class KnifeEnemy extends Enemy {

    private long lastHitTime = 0;
    private final long HIT_COOLDOWN = 500;

    public KnifeEnemy() {}

    @Override
    public ElementObj createElement(String str) {
        // 格式："x,y,dir"
        String[] parts = str.split(",");
        this.setX(Integer.parseInt(parts[0]));
        this.setY(Integer.parseInt(parts[1]));
        this.dir = "R".equals(parts[2]) ? Dir.RIGHT : Dir.LEFT;
        this.setW(60);
        this.setH(80);
        this.hp = 120;
        this.maxHp = 120;
        this.moveSpeed = 2;
        pickNewTarget();
        updateAnimation();
        return this;
    }

    @Override
    public void add(long gameTime) {
        if (state == State.DIE) return;

        long now = System.currentTimeMillis();

        if (state == State.STAND && now - lastActionTime > actionInterval) {
            if (random.nextBoolean()) {
                state = State.RUN;
                pickNewTarget();
            } else {
                state = State.ATTACK;
                isAttacking = true;
                burstCount = 0;
            }
        }

        if (state == State.RUN) {
            int dx = Integer.compare(targetX, this.getX());
            int dy = Integer.compare(targetY, this.getY());
            this.setX(this.getX() + dx * moveSpeed);
            this.setY(this.getY() + dy * moveSpeed);
            dir = dx >= 0 ? Dir.RIGHT : Dir.LEFT;

            if (Math.abs(this.getX() - targetX) < 5 && Math.abs(this.getY() - targetY) < 5) {
                state = State.STAND;
                lastActionTime = now;
            }
        }

        if (state == State.ATTACK) {
            if (now - lastAttackTime > attackCooldown) {
                lastAttackTime = now;
                fire();
                burstCount++;
                if (burstCount >= burstMax) {
                    state = State.STAND;
                    isAttacking = false;
                    lastActionTime = now;
                }
            }
        }

        // 靠近玩家时额外造成近战伤害
        Player player = findPlayer();
        if (player != null && this.pk(player) && now - lastHitTime > HIT_COOLDOWN) {
            player.takeDamage(15);
            lastHitTime = now;
        }
    }

    @Override
    protected void updateAnimation() {
        String key;
        switch (state) {
            case DIE: key = "enemy_zombie_die"; break;
            case ATTACK: key = "enemy_zombie_attack"; break;
            case RUN:
            case STAND:
            default: key = "enemy_zombie_stand"; break;
        }
        List<ImageIcon> newFrames = GameLoad.animationMap.get(key);
        if (newFrames != null && newFrames != currentFrames) {
            currentFrames = newFrames;
            frameIndex = 0;
        }
        if (currentFrames != null && !currentFrames.isEmpty()) {
            this.setIcon(currentFrames.get(frameIndex % currentFrames.size()));
        }
    }

    @Override
    public void showElement(Graphics g) {
        if (this.getIcon() == null) return;
        Graphics2D g2d = (Graphics2D) g.create();
        int x = this.getX();
        int w = this.getIcon().getIconWidth();
        if (dir == Dir.RIGHT) {
            g2d.scale(-1, 1);
            x = -x - w;
        }
        g2d.drawImage(this.getIcon().getImage(), x, this.getY(), null);
        g2d.dispose();
    }
}

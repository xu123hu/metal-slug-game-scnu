package com.tedu.element;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;
import java.util.Random;

import javax.swing.ImageIcon;

import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;
import com.tedu.manager.GameLoad;
import com.tedu.controller.LevelManager;

/**
 * 普通敌人：使用 Scientist 素材，单帧状态机。
 * 随机移动、停下射击、死亡。
 */
public class Enemy extends ElementObj {

    public enum State { STAND, RUN, ATTACK, DIE }
    public enum Dir { LEFT, RIGHT }

    protected int hp = 100;
    protected int maxHp = 100;
    protected State state = State.STAND;
    protected Dir dir = Dir.LEFT;

    protected int moveSpeed = 1;
    protected int attackRange = 400;

    protected int targetX;
    protected int targetY;
    protected long lastActionTime = 0;
    protected long actionInterval = 2000;
    protected long lastAttackTime = 0;
    protected long attackCooldown = 800;
    protected int burstCount = 0;
    protected final int burstMax = 3;
    protected boolean isAttacking = false;

    protected List<ImageIcon> currentFrames;
    protected int frameIndex = 0;
    protected long lastFrameTime = 0;
    protected final long FRAME_INTERVAL = 100;

    protected Random random = new Random();

    public Enemy() {}

    @Override
    public ElementObj createElement(String str) {
        // 格式："x,y,dir"
        String[] parts = str.split(",");
        this.setX(Integer.parseInt(parts[0]));
        this.setY(Integer.parseInt(parts[1]));
        this.dir = "R".equals(parts[2]) ? Dir.RIGHT : Dir.LEFT;
        this.setW(50);
        this.setH(70);
        pickNewTarget();
        updateAnimation();
        return this;
    }

    protected void pickNewTarget() {
        targetX = this.getX() + random.nextInt(400) - 200;
        targetY = this.getY() + random.nextInt(60) - 30;
        // 使用相机感知的边界，确保敌人在可见区域内
        int camX = LevelManager.getCameraOffsetX();
        int minScreenX = camX + 50;
        int maxScreenX = camX + LevelManager.WINDOW_WIDTH - this.getW() - 50;
        if (targetX < minScreenX) targetX = minScreenX;
        if (targetX > maxScreenX) targetX = maxScreenX;
    }

    @Override
    protected void move() {
        if (state == State.DIE) return;

        if (state == State.RUN) {
            int dx = Integer.compare(targetX, this.getX());
            int dy = Integer.compare(targetY, this.getY());
            this.setX(this.getX() + dx * moveSpeed);
            this.setY(this.getY() + dy * moveSpeed);
            dir = dx >= 0 ? Dir.RIGHT : Dir.LEFT;

            // 边界限制：确保敌人在可见区域内
            int camX = LevelManager.getCameraOffsetX();
            int minScreenX = camX + 50;
            int maxScreenX = camX + LevelManager.WINDOW_WIDTH - this.getW() - 50;
            if (this.getX() < minScreenX) this.setX(minScreenX);
            if (this.getX() > maxScreenX) this.setX(maxScreenX);
            // Y轴限制在地面范围内
            if (this.getY() < LevelManager.GROUND_TOP) this.setY(LevelManager.GROUND_TOP);
            if (this.getY() > LevelManager.GROUND_BOTTOM - this.getH()) this.setY(LevelManager.GROUND_BOTTOM - this.getH());

            if (Math.abs(this.getX() - targetX) < 5 && Math.abs(this.getY() - targetY) < 5) {
                state = State.STAND;
                lastActionTime = System.currentTimeMillis();
            }
        }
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
    }

    protected void fire() {
        ElementObj bulletObj = GameLoad.getObj("enemy_bullet");
        if (bulletObj == null) return;

        int bx = this.getX() + (dir == Dir.RIGHT ? this.getW() : 0);
        int by = this.getY() + this.getH() / 2;
        String dirStr = dir == Dir.RIGHT ? "R" : "L";

        ElementObj bullet = bulletObj.createElement(bx + "," + by + "," + dirStr + ",10,6");
        ElementManager.getManager().addElement(bullet, GameElement.ENEMY_BULLET);
    }

    protected Player findPlayer() {
        List<ElementObj> players = ElementManager.getManager().getElementsByKey(GameElement.PLAYER);
        if (players.isEmpty()) return null;
        return (Player) players.get(0);
    }

    @Override
    protected void updateImage() {
        if (hp <= 0 && state != State.DIE) {
            state = State.DIE;
            frameIndex = 0;
        }
        updateAnimation();
        updateFrameIndex();
    }

    protected void updateAnimation() {
        String key;
        switch (state) {
            case DIE: key = "enemy_scientist_die"; break;
            case ATTACK:
            case RUN:
            case STAND:
            default: key = "enemy_scientist_stand"; break;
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

    protected void updateFrameIndex() {
        long now = System.currentTimeMillis();
        if (now - lastFrameTime > FRAME_INTERVAL) {
            frameIndex++;
            lastFrameTime = now;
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

    public void takeDamage(int damage) {
        if (state == State.DIE) return;
        this.hp -= damage;
        if (this.hp <= 0) {
            this.hp = 0;
            this.setLive(false);
        }
    }

    @Override
    public void die() {
        ElementObj explosion = GameLoad.getObj("explosion");
        if (explosion != null) {
            ElementObj exp = explosion.createElement(this.getX() + "," + this.getY() + ",bullet");
            ElementManager.getManager().addElement(exp, GameElement.EXPLOSION);
        }
    }

    public boolean isDead() { return state == State.DIE; }
    public State getState() { return state; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
}

package com.tedu.element;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;

import javax.swing.ImageIcon;

import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;
import com.tedu.manager.GameLoad;
import com.tedu.controller.LevelManager;

/**
 * 玩家类：基于新素材（player/ 目录），仅使用右朝向图片，
 * 左朝向通过 Graphics2D 水平翻转实现。
 * 控制：WASD 移动、空格跳跃、Shift 蹲下、E 抬头/向上射击、鼠标左键射击。
 */
public class Player extends ElementObj {

    public enum State {
        STAND, RUN, SHOOT, SHOOT_UP, JUMP, CROUCH, CROUCH_SHOOT, KNIFE, DIE, VICTORY
    }

    public enum Dir { LEFT, RIGHT }

    private State state = State.STAND;
    private Dir dir = Dir.RIGHT;
    private int hp = 100;
    private int maxHp = 100;

    private boolean left = false;
    private boolean right = false;
    private boolean up = false;
    private boolean down = false;
    private boolean jump = false;
    private boolean squat = false;
    private boolean attack = false;
    private boolean knife = false;
    private boolean lookUp = false; // E 键抬头

    private boolean onGround = true;
    private int jumpVel = 0;
    private final int JUMP_POWER = 12;
    private final int GRAVITY = 1;

    private int moveSpeed = 3;
    private int squatSpeed = 1;

    private long lastAttackTime = 0;
    private final long ATTACK_COOLDOWN = 200;
    private long deathTime = 0; // 死亡时间戳

    private int groundY;
    private int groundTop;

    private List<ImageIcon> currentFrames;
    private int frameIndex = 0;
    private long lastFrameTime = 0;
    private final long FRAME_INTERVAL = 80;

    public Player() {}

    @Override
    public ElementObj createElement(String str) {
        String[] parts = str.split(",");
        this.setX(Integer.parseInt(parts[0]));
        this.setY(Integer.parseInt(parts[1]));
        this.groundY = this.getY();
        this.groundTop = this.getY() - 100;
        this.setW(50);
        this.setH(70);
        updateAnimation();
        return this;
    }

    @Override
    public void keyClick(boolean bl, int key) {
        switch (key) {
            case KeyEvent.VK_A: left = bl; break;
            case KeyEvent.VK_D: right = bl; break;
            case KeyEvent.VK_W: up = bl; break;
            case KeyEvent.VK_S: down = bl; break;
            case KeyEvent.VK_E: lookUp = bl; break; // 抬头 / 向上射击
            case KeyEvent.VK_SPACE:
                if (bl && onGround) {
                    jump = true;
                    onGround = false;
                    jumpVel = -JUMP_POWER;
                }
                break;
            case KeyEvent.VK_SHIFT: squat = bl; break;
        }
        updateDir();
    }

    public void setMouseAttack(boolean attack) {
        this.attack = attack;
    }

    private void updateDir() {
        if (left && !right) dir = Dir.LEFT;
        else if (right && !left) dir = Dir.RIGHT;
    }

    @Override
    public void move() {
        if (state == State.DIE) return;

        int speed = squat ? squatSpeed : moveSpeed;

        if (left) this.setX(this.getX() - speed);
        if (right) this.setX(this.getX() + speed);
        if (up) this.setY(this.getY() - speed);
        if (down) this.setY(this.getY() + speed);

        if (this.getY() < groundTop) this.setY(groundTop);
        if (this.getY() > groundY) this.setY(groundY);

        if (!onGround) {
            this.setY(this.getY() + jumpVel);
            jumpVel += GRAVITY;
            if (this.getY() >= groundY) {
                this.setY(groundY);
                onGround = true;
                jumpVel = 0;
            }
        }

        if (this.getX() < 0) this.setX(0);
        if (this.getX() > LevelManager.getLevelWidth() - this.getW()) {
            this.setX(LevelManager.getLevelWidth() - this.getW());
        }
    }

    @Override
    public void add(long gameTime) {
        if (state == State.DIE) {
            // 死亡3秒后才真正移除
            if (System.currentTimeMillis() - deathTime > 3000) {
                this.setLive(false);
            }
            return;
        }
        long now = System.currentTimeMillis();
        if (attack && now - lastAttackTime > ATTACK_COOLDOWN) {
            lastAttackTime = now;
            fireBullet();
        }
    }

    private void fireBullet() {
        ElementObj bulletObj = GameLoad.getObj("player_bullet");
        if (bulletObj == null) return;

        int bx, by;
        String dirStr;

        if (lookUp) {
            bx = this.getX() + this.getW() / 2;
            by = this.getY();
            dirStr = "UP";
        } else if (squat) {
            bx = this.getX() + (dir == Dir.RIGHT ? this.getW() : 0);
            by = this.getY() + this.getH() / 2 + 10;
            dirStr = dir == Dir.RIGHT ? "R" : "L";
        } else {
            bx = this.getX() + (dir == Dir.RIGHT ? this.getW() : 0);
            by = this.getY() + this.getH() / 2 - 5;
            dirStr = dir == Dir.RIGHT ? "R" : "L";
        }

        ElementObj bullet = bulletObj.createElement(bx + "," + by + "," + dirStr + ",20,10");
        ElementManager.getManager().addElement(bullet, GameElement.PLAYER_BULLET);
    }

    @Override
    protected void updateImage() {
        updateState();
        updateAnimation();
        updateFrameIndex();
    }

    private void updateState() {
        if (hp <= 0) {
            state = State.DIE;
            return;
        }
        if (!onGround) {
            state = State.JUMP;
        } else if (squat) {
            state = attack ? State.CROUCH_SHOOT : State.CROUCH;
        } else if (lookUp) {
            state = State.SHOOT_UP;
        } else if (knife) {
            state = State.KNIFE;
        } else if (attack) {
            state = State.SHOOT;
        } else if (left || right || up || down) {
            state = State.RUN;
        } else {
            state = State.STAND;
        }
    }

    private void updateAnimation() {
        String key;
        switch (state) {
            case SHOOT: key = "player_shoot_R"; break;
            case SHOOT_UP: key = "player_shoot_up_R"; break;
            case JUMP: key = "player_jump_R"; break;
            case CROUCH: key = "player_crouch_R"; break;
            case CROUCH_SHOOT: key = "player_crouch_shoot_R"; break;
            case KNIFE: key = "player_knife_R"; break;
            case DIE: key = "player_die_R"; break;
            case VICTORY: key = "player_victory_R"; break;
            case RUN: key = "player_run_R"; break;
            case STAND:
            default: key = "player_stand_R"; break;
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

    private void updateFrameIndex() {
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
        if (dir == Dir.LEFT) {
            g2d.scale(-1, 1);
            x = -x - w;
        }
        g2d.drawImage(this.getIcon().getImage(), x, this.getY(), null);
        g2d.dispose();
    }

    public void takeDamage(int damage) {
        if (state == State.DIE) return;
        this.hp -= damage;
        if (this.hp > maxHp) this.hp = maxHp; // 回血上限
        if (this.hp <= 0) {
            this.hp = 0;
            state = State.DIE;
            deathTime = System.currentTimeMillis();
            // 不立即设为dead，让死亡动画播放完
        }
    }

    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public Dir getDir() { return dir; }
    public boolean isLookUp() { return lookUp; }

    @Override
    public void die() {
        System.out.println("玩家死亡");
    }

    @Override
    public String toString() {
        return "Player[x=" + getX() + ",y=" + getY() + ",state=" + state + "]";
    }
}

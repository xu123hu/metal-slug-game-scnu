package com.tedu.element;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.ImageIcon;

import com.tedu.controller.LevelManager;
import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;
import com.tedu.manager.GameLoad;

/**
 * BOSS类：支持两种类型。
 * 绿色boss（green）：出拳攻击，帧07-20朝左，帧21-31朝右。
 * 拿刀boss（knife）：出刀攻击，帧01-16朝左，右朝向水平翻转。
 *
 * 行为：每隔一段时间瞬移到主角身后进行出招攻击。
 * 状态机：IDLE → TELEPORT_OUT → TELEPORT_IN → ATTACK → COOLDOWN → IDLE
 */
public class Boss extends ElementObj {

    public enum BossType { GREEN, KNIFE }
    public enum BossState { IDLE, TELEPORT_OUT, TELEPORT_IN, ATTACK, COOLDOWN, DIE }

    private BossType bossType;
    private BossState state = BossState.IDLE;
    private Player.Dir dir = Player.Dir.LEFT;

    private int hp = 500;
    private int maxHp = 500;

    // 瞬移参数
    private long lastActionTime = 0;
    private long idleCooldown = 1500;   // IDLE等待时间(ms)
    private long teleportDuration = 300; // 瞬移过渡时间
    private long attackDuration = 800;  // 攻击动画时长
    private long cooldownDuration = 500; // 攻击后冷却
    private long stateStartTime = 0;

    // 动画帧
    private List<ImageIcon> attackLeftFrames;
    private List<ImageIcon> attackRightFrames;
    private List<ImageIcon> currentFrames;
    private int frameIndex = 0;
    private long lastFrameTime = 0;
    private final long FRAME_INTERVAL = 50; // 每帧间隔（加快出拳动画）

    // 瞬移目标位置
    private int teleportTargetX;
    private int teleportTargetY;

    // 攻击判定
    private long lastDamageTime = 0;
    private static final long DAMAGE_COOLDOWN = 500;
    private int attackDamage = 20;

    public Boss() {}

    @Override
    public ElementObj createElement(String str) {
        String[] parts = str.split(",");
        this.setX(Integer.parseInt(parts[0]));
        this.setY(Integer.parseInt(parts[1]));
        // 碰撞箱比精灵图(250×181)小，用于碰撞检测和攻击判定
        this.setW(100);
        this.setH(130);

        String type = parts.length >= 3 ? parts[2].trim().toLowerCase() : "green";
        this.bossType = "knife".equals(type) ? BossType.KNIFE : BossType.GREEN;

        loadAnimations();

        this.lastActionTime = System.currentTimeMillis();
        this.stateStartTime = System.currentTimeMillis();
        return this;
    }

    /**
     * 加载攻击动画帧。
     * 绿色boss：左朝向帧07-20（加载后倒序），右朝向帧21-31（加载后倒序）。
     * 拿刀boss：帧01-16（仅左朝向），右朝向在showElement中水平翻转。
     */
    private void loadAnimations() {
        if (bossType == BossType.GREEN) {
            List<ImageIcon> rawLeft = GameLoad.animationMap.get("boss_green_attack_L");
            if (rawLeft != null) {
                attackLeftFrames = new ArrayList<>(rawLeft);
                Collections.reverse(attackLeftFrames); // 倒序：20→07
            }
            List<ImageIcon> rawRight = GameLoad.animationMap.get("boss_green_attack_R");
            if (rawRight != null) {
                attackRightFrames = new ArrayList<>(rawRight);
                Collections.reverse(attackRightFrames); // 倒序：31→21
            }
        } else {
            // 拿刀boss只有左朝向
            attackLeftFrames = GameLoad.animationMap.get("boss_knife_attack");
            attackRightFrames = null; // 右朝向通过翻转实现
        }
    }

    @Override
    protected void updateImage() {
        if (state == BossState.DIE) return;
        if (state != BossState.ATTACK || currentFrames == null || currentFrames.isEmpty()) return;

        long now = System.currentTimeMillis();
        if (now - lastFrameTime > FRAME_INTERVAL) {
            frameIndex++;
            lastFrameTime = now;
            if (frameIndex >= currentFrames.size()) {
                frameIndex = currentFrames.size() - 1; // 停在最后一帧
            }
        }
        if (frameIndex < currentFrames.size()) {
            this.setIcon(currentFrames.get(frameIndex));
        }
    }

    @Override
    protected void move() {
        if (state == BossState.DIE) return;

        long now = System.currentTimeMillis();

        switch (state) {
            case IDLE:
                if (now - stateStartTime > idleCooldown) {
                    startTeleportOut(now);
                }
                break;

            case TELEPORT_OUT:
                if (now - stateStartTime > teleportDuration) {
                    doTeleport();
                    state = BossState.TELEPORT_IN;
                    stateStartTime = now;
                }
                break;

            case TELEPORT_IN:
                if (now - stateStartTime > teleportDuration) {
                    startAttack(now);
                }
                break;

            case ATTACK:
                if (now - stateStartTime > attackDuration) {
                    state = BossState.COOLDOWN;
                    stateStartTime = now;
                    currentFrames = null;
                }
                // 攻击中检测与玩家的碰撞
                checkMeleeHit(now);
                break;

            case COOLDOWN:
                if (now - stateStartTime > cooldownDuration) {
                    state = BossState.IDLE;
                    stateStartTime = now;
                }
                break;

            case DIE:
                break;
        }
    }

    /**
     * 开始瞬移淡出。
     */
    private void startTeleportOut(long now) {
        state = BossState.TELEPORT_OUT;
        stateStartTime = now;
        currentFrames = null;
    }

    /**
     * 执行瞬移：计算玩家身后位置，移动boss。
     */
    private void doTeleport() {
        List<ElementObj> players = ElementManager.getManager().getElementsByKey(GameElement.PLAYER);
        if (players.isEmpty()) return;
        Player player = (Player) players.get(0);

        int playerX = player.getX();
        int playerW = player.getW();

        // 瞬移到玩家身后（紧贴玩家）
        if (player.getDir() == Player.Dir.RIGHT) {
            // 玩家朝右，boss出现在左边
            teleportTargetX = playerX - this.getW() - 10;
            dir = Player.Dir.RIGHT; // boss面向玩家
        } else {
            // 玩家朝左，boss出现在右边
            teleportTargetX = playerX + playerW + 10;
            dir = Player.Dir.LEFT; // boss面向玩家
        }
        // Boss脚底对齐地面：精灵图181px高，底部应贴GROUND_BOTTOM
        teleportTargetY = LevelManager.GROUND_BOTTOM - 181;

        // 边界检查（确保boss精灵图完整显示在屏幕内）
        // 精灵图250px宽，碰撞箱100px，精灵比碰撞箱右方多150px
        int camX = LevelManager.getCameraOffsetX();
        int minScreenX = camX;
        int maxScreenX = camX + LevelManager.WINDOW_WIDTH - 250; // 用精灵宽度250做右边界
        if (teleportTargetX < minScreenX) teleportTargetX = minScreenX;
        if (teleportTargetX > maxScreenX) teleportTargetX = maxScreenX;

        this.setX(teleportTargetX);
        this.setY(teleportTargetY);
    }

    /**
     * 开始攻击动画。
     */
    private void startAttack(long now) {
        state = BossState.ATTACK;
        stateStartTime = now;
        frameIndex = 0;
        lastFrameTime = now;

        // 根据方向选择动画帧
        if (dir == Player.Dir.LEFT) {
            currentFrames = attackLeftFrames;
        } else {
            if (attackRightFrames != null) {
                currentFrames = attackRightFrames;
            } else {
                currentFrames = attackLeftFrames; // 拿刀boss用左帧+翻转
            }
        }
    }

    /**
     * 攻击中检测与玩家的近战碰撞。
     */
    private void checkMeleeHit(long now) {
        if (now - lastDamageTime < DAMAGE_COOLDOWN) return;

        List<ElementObj> players = ElementManager.getManager().getElementsByKey(GameElement.PLAYER);
        if (players.isEmpty()) return;
        Player player = (Player) players.get(0);

        if (this.pk(player)) {
            player.takeDamage(attackDamage);
            lastDamageTime = now;
            // 产生爆炸特效
            spawnExplosion(player.getX(), player.getY());
        }
    }

    private void spawnExplosion(int x, int y) {
        ElementObj factory = GameLoad.getObj("explosion");
        if (factory == null) return;
        ElementObj exp = factory.createElement(x + "," + y + ",bullet");
        ElementManager.getManager().addElement(exp, GameElement.EXPLOSION);
    }

    @Override
    public void showElement(Graphics g) {
        if (this.getIcon() == null) {
            // 瞬移过渡中：半透明显示或不显示
            if (state == BossState.TELEPORT_OUT || state == BossState.TELEPORT_IN) {
                Graphics2D g2d = (Graphics2D) g.create();
                float alpha = state == BossState.TELEPORT_OUT ? 0.3f : 0.7f;
                g2d.setComposite(java.awt.AlphaComposite.getInstance(
                    java.awt.AlphaComposite.SRC_OVER, alpha));
                // 用最后一帧显示
                if (currentFrames != null && !currentFrames.isEmpty()) {
                    ImageIcon lastFrame = currentFrames.get(Math.min(frameIndex, currentFrames.size() - 1));
                    int drawX = this.getX();
                    if (dir == Player.Dir.RIGHT && bossType == BossType.KNIFE) {
                        g2d.scale(-1, 1);
                        drawX = -drawX - lastFrame.getIconWidth();
                    }
                    g2d.drawImage(lastFrame.getImage(), drawX, this.getY(), null);
                }
                g2d.dispose();
            }
            return;
        }

        Graphics2D g2d = (Graphics2D) g.create();
        int drawX = this.getX();
        int drawY = this.getY();
        int w = this.getIcon().getIconWidth();

        // 拿刀boss右朝向：水平翻转
        if (bossType == BossType.KNIFE && dir == Player.Dir.RIGHT) {
            g2d.scale(-1, 1);
            drawX = -drawX - w;
        }

        // 瞬移过渡中的半透明效果
        if (state == BossState.TELEPORT_OUT || state == BossState.TELEPORT_IN) {
            float alpha = state == BossState.TELEPORT_OUT ? 0.3f : 0.7f;
            g2d.setComposite(java.awt.AlphaComposite.getInstance(
                java.awt.AlphaComposite.SRC_OVER, alpha));
        }

        g2d.drawImage(this.getIcon().getImage(), drawX, drawY, null);
        g2d.dispose();
    }

    public void takeDamage(int damage) {
        if (state == BossState.DIE) return;
        this.hp -= damage;
        if (this.hp <= 0) {
            this.hp = 0;
            this.state = BossState.DIE;
            this.setLive(false);
            System.out.println("★ BOSS 被击败！");
            // 产生大爆炸
            spawnExplosion(this.getX() + this.getW() / 2, this.getY() + this.getH() / 2);
            spawnExplosion(this.getX() + 20, this.getY() + 30);
            spawnExplosion(this.getX() + this.getW() - 20, this.getY() + 50);
        }
    }

    // ====== Getters ======
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public BossType getBossType() { return bossType; }
    public BossState getBossState() { return state; }
    public boolean isTeleporting() {
        return state == BossState.TELEPORT_OUT || state == BossState.TELEPORT_IN;
    }

    @Override
    public void die() {
        System.out.println("BOSS死亡特效播放完毕");
    }
}

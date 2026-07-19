package com.tedu.element;

import java.awt.Graphics;
import java.util.List;

import javax.swing.ImageIcon;

import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;
import com.tedu.manager.GameLoad;

/**
 * 人质类：TIED → RESCUING → RUNNING → SAVED。
 * 当玩家靠近且BOSS已死时触发救助。
 * 获救后人质自动移除。
 */
public class Hostage extends ElementObj {

    public enum HostageState { TIED, RESCUING, RUNNING, SAVED }

    private HostageState state = HostageState.TIED;
    private List<ImageIcon> tiedFrames;
    private List<ImageIcon> rescuingFrames;
    private List<ImageIcon> runFrames;
    private List<ImageIcon> currentFrames;
    private int frameIndex = 0;
    private long lastFrameTime = 0;
    private final long FRAME_INTERVAL = 100;

    private long rescuingStartTime = 0;
    private static final long RESCUING_DURATION = 1500; // 救助动画1.5秒
    private int runSpeed = 2;
    private int runDistance = 0;
    private static final int MAX_RUN_DISTANCE = 400; // 跑多远后消失

    public Hostage() {}

    @Override
    public ElementObj createElement(String str) {
        String[] parts = str.split(",");
        this.setX(Integer.parseInt(parts[0]));
        this.setY(Integer.parseInt(parts[1]));
        this.setW(40);
        this.setH(60);

        tiedFrames = GameLoad.animationMap.get("hostage_tied");
        rescuingFrames = GameLoad.animationMap.get("hostage_rescuing");
        runFrames = GameLoad.animationMap.get("hostage_run");

        currentFrames = tiedFrames;
        frameIndex = 0;
        return this;
    }

    @Override
    protected void updateImage() {
        long now = System.currentTimeMillis();

        switch (state) {
            case TIED:
                currentFrames = tiedFrames;
                // 检测玩家靠近且BOSS已死
                if (isPlayerNearby() && isBossDead()) {
                    state = HostageState.RESCUING;
                    rescuingStartTime = now;
                    frameIndex = 0;
                }
                break;

            case RESCUING:
                currentFrames = rescuingFrames;
                if (now - rescuingStartTime > RESCUING_DURATION) {
                    state = HostageState.RUNNING;
                    frameIndex = 0;
                    runDistance = 0;
                }
                break;

            case RUNNING:
                currentFrames = runFrames;
                break;

            case SAVED:
                this.setLive(false); // 移除
                return;
        }

        // 更新动画帧
        if (currentFrames != null && !currentFrames.isEmpty()) {
            if (now - lastFrameTime > FRAME_INTERVAL) {
                frameIndex = (frameIndex + 1) % currentFrames.size();
                lastFrameTime = now;
            }
            this.setIcon(currentFrames.get(frameIndex % currentFrames.size()));
        }
    }

    @Override
    protected void move() {
        if (state == HostageState.RUNNING) {
            this.setX(this.getX() - runSpeed); // 人质朝左跑
            runDistance += runSpeed;
            if (runDistance >= MAX_RUN_DISTANCE) {
                state = HostageState.SAVED;
                System.out.println("★ 人质获救！");
            }
        }
    }

    @Override
    public void showElement(Graphics g) {
        if (this.getIcon() == null) return;
        g.drawImage(this.getIcon().getImage(), this.getX(), this.getY(), null);
    }

    /**
     * 检测玩家是否在附近。
     */
    private boolean isPlayerNearby() {
        List<ElementObj> players = ElementManager.getManager().getElementsByKey(GameElement.PLAYER);
        if (players.isEmpty()) return false;
        Player player = (Player) players.get(0);
        int dx = Math.abs((this.getX() + this.getW() / 2) - (player.getX() + player.getW() / 2));
        int dy = Math.abs((this.getY() + this.getH() / 2) - (player.getY() + player.getH() / 2));
        return dx < 80 && dy < 80;
    }

    /**
     * 检测BOSS是否已死（场上没有BOSS）。
     */
    private boolean isBossDead() {
        List<ElementObj> bosses = ElementManager.getManager().getElementsByKey(GameElement.BOSS);
        return bosses.isEmpty();
    }

    public HostageState getState() { return state; }
}

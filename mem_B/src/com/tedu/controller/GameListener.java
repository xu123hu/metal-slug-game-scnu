package com.tedu.controller;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.tedu.controller.GameThread;
import com.tedu.element.ElementObj;
import com.tedu.element.Player;
import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;
import com.tedu.show.UIManager;

/**
 * 游戏输入监听：键盘（WASD/空格/Shift/方向键） + 鼠标左键射击。
 */
public class GameListener implements KeyListener, MouseListener {

    private ElementManager em = ElementManager.getManager();
    private Set<Integer> set = new HashSet<>();
    private UIManager uiManager; // 由 GameStart 注入

    private int mouseX = 0;
    private int mouseY = 0;
    private boolean mousePressed = false;

    @Override
    public void keyTyped(KeyEvent e) {}

    public void setUIManager(UIManager ui) { this.uiManager = ui; }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (set.contains(key)) return;
        set.add(key);

        // ESC 键：游戏中暂停 / 暂停时由 UIManager 处理
        if (key == KeyEvent.VK_ESCAPE) {
            if (uiManager != null) {
                if (uiManager.getCurrentScreen() == UIManager.PLAYING) {
                    if (GameThread.gameOver) {
                        // Game Over 时 ESC 返回主菜单
                        uiManager.quitToMenu();
                    } else if (GameThread.paused) {
                        uiManager.resumeGame();
                    } else {
                        uiManager.pauseGame();
                    }
                    return;
                }
            }
        }

        // 暂停时不转发游戏按键
        if (GameThread.paused) return;

        // R 键：游戏结束后重新开始
        if (key == KeyEvent.VK_R && GameThread.gameOver) {
            if (uiManager != null) {
                uiManager.restartCurrentLevel();
            } else {
                GameThread.restartRequested = true;
            }
            return;
        }
        dispatchKey(true, key);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        if (!set.contains(key)) return;
        set.remove(key);
        dispatchKey(false, key);
    }

    private void dispatchKey(boolean bl, int key) {
        List<ElementObj> players = em.getElementsByKey(GameElement.PLAYER);
        for (ElementObj obj : players) {
            obj.keyClick(bl, key);
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (GameThread.paused) return; // 暂停时不处理射击
        if (e.getButton() == MouseEvent.BUTTON1) {
            mousePressed = true;
            updateMouse(e);
            setPlayerAttack(true);
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            mousePressed = false;
            setPlayerAttack(false);
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {}
    @Override
    public void mouseEntered(MouseEvent e) {}
    @Override
    public void mouseExited(MouseEvent e) {}

    private void updateMouse(MouseEvent e) {
        this.mouseX = e.getX();
        this.mouseY = e.getY();
    }

    private void setPlayerAttack(boolean attack) {
        List<ElementObj> players = em.getElementsByKey(GameElement.PLAYER);
        for (ElementObj obj : players) {
            if (obj instanceof Player) {
                ((Player) obj).setMouseAttack(attack);
            }
        }
    }

    /** UIManager 调用此方法转发 PLAYING 模式下的键盘事件 */
    public void forwardKeyEvent(int keyCode, boolean pressed) {
        if (pressed) {
            if (set.contains(keyCode)) return;
            set.add(keyCode);
            if (keyCode == KeyEvent.VK_ESCAPE) {
                if (uiManager != null && uiManager.getCurrentScreen() == UIManager.PLAYING) {
                    if (GameThread.gameOver) {
                        uiManager.quitToMenu();
                    } else if (GameThread.paused) {
                        uiManager.resumeGame();
                    } else {
                        uiManager.pauseGame();
                    }
                }
                return;
            }
            if (GameThread.paused) return;
            if (keyCode == KeyEvent.VK_R && GameThread.gameOver) {
                if (uiManager != null) {
                    uiManager.restartCurrentLevel();
                } else {
                    GameThread.restartRequested = true;
                }
                return;
            }
            dispatchKey(true, keyCode);
        } else {
            if (!set.contains(keyCode)) return;
            set.remove(keyCode);
            dispatchKey(false, keyCode);
        }
    }

    /** UIManager 调用此方法转发 PLAYING 模式下的鼠标点击 */
    public void forwardMousePress(int x, int y, int button) {
        if (GameThread.paused) return;
        if (button == MouseEvent.BUTTON1) {
            mousePressed = true;
            this.mouseX = x;
            this.mouseY = y;
            setPlayerAttack(true);
        }
    }

    public int getMouseX() { return mouseX; }
    public int getMouseY() { return mouseY; }
    public boolean isMousePressed() { return mousePressed; }
}

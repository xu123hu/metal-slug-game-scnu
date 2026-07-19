package com.tedu.show;

import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.tedu.controller.GameListener;
import com.tedu.controller.GameThread;
import com.tedu.controller.LevelManager;
import com.tedu.element.ElementObj;
import com.tedu.element.Player;
import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;
import com.tedu.manager.GameLoad;

/**
 * 游戏UI管理器 —— 主菜单、关卡选择、暂停菜单。
 * 所有UI直接绘制在此JPanel上，不需要子面板。
 * 暂停时叠加半透明遮罩和菜单。
 * 所有UI元素基于实际面板大小动态计算位置，自适应窗口尺寸。
 */
public class UIManager extends JPanel {

    // ====== 屏幕状态 ======
    public static final int MENU = 0;
    public static final int LEVEL_SELECT = 1;
    public static final int PLAYING = 2;

    private int currentScreen = MENU;
    private boolean gamePaused = false;

    // ====== 刷新线程（游戏模式下持续重绘） ======
    private Thread repaintThread = null;
    private volatile boolean repaintRunning = false;

    // ====== 窗体与游戏组件 ======
    private GameJFrame gameFrame;
    private GameMainJPanel gamePanel;
    private GameThread gameThread;
    private GameListener gameListener;

    // ====== 菜单按钮（动态计算） ======
    private Rectangle BTN_START = new Rectangle();
    private Rectangle BTN_LEVEL = new Rectangle();
    private Rectangle BTN_QUIT = new Rectangle();
    private int menuSelection = 0; // 0=开始, 1=选关

    // ====== 关卡按钮 ======
    private static final int LEVEL_COLS = 3;
    private static final int LEVEL_BTN_W = 220;
    private static final int LEVEL_BTN_H = 140;
    private static final int LEVEL_GAP = 30;
    private int levelGridX, levelGridY; // 动态计算
    private int levelHoverIndex = -1;
    private int selectedLevelIndex = 0; // 0~5

    // ====== 暂停菜单按钮（动态计算） ======
    private Rectangle BTN_RESUME = new Rectangle();
    private Rectangle BTN_BACK_MENU = new Rectangle();
    private int pauseSelection = 0; // 0=继续, 1=返回

    // ====== Game Over 菜单按钮（动态计算） ======
    private Rectangle BTN_RESTART = new Rectangle();
    private Rectangle BTN_GO_MENU = new Rectangle();
    private int gameOverSelection = 0; // 0=重新开始, 1=返回菜单

    // ====== 样式常量 ======
    private static final Color COLOR_BG_TOP = new Color(15, 20, 45);
    private static final Color COLOR_BG_BOT = new Color(5, 8, 20);
    private static final Color COLOR_TITLE = new Color(255, 215, 0);
    private static final Color COLOR_TITLE_SHADOW = new Color(180, 120, 0);
    private static final Color COLOR_BTN_NORMAL = new Color(40, 50, 80);
    private static final Color COLOR_BTN_HOVER = new Color(70, 90, 140);
    private static final Color COLOR_BTN_BORDER = new Color(100, 140, 220);
    private static final Color COLOR_BTN_TEXT = new Color(220, 230, 255);
    private static final Color COLOR_ACCENT = new Color(0, 200, 255);
    private static final Color COLOR_GOLD = new Color(255, 200, 50);
    private static final Color COLOR_LOCKED = new Color(80, 80, 80);
    private static final Color COLOR_UNLOCKED = new Color(50, 70, 120);

    private static final Font FONT_TITLE = new Font("微软雅黑", Font.BOLD, 72);
    private static final Font FONT_SUBTITLE = new Font("微软雅黑", Font.BOLD, 28);
    private static final Font FONT_BTN = new Font("微软雅黑", Font.BOLD, 24);
    private static final Font FONT_HINT = new Font("微软雅黑", Font.PLAIN, 16);
    private static final Font FONT_LEVEL_NUM = new Font("微软雅黑", Font.BOLD, 48);
    private static final Font FONT_LEVEL_NAME = new Font("微软雅黑", Font.PLAIN, 16);
    private static final Font FONT_SMALL = new Font("微软雅黑", Font.PLAIN, 14);
    private static final Font FONT_KEY = new Font("微软雅黑", Font.BOLD, 14);
    private static final Font FONT_PAUSE_TITLE = new Font("微软雅黑", Font.BOLD, 52);
    private static final Font FONT_PAUSE_BTN = new Font("微软雅黑", Font.BOLD, 22);

    // ====== 粒子背景 ======
    private static final int PARTICLE_COUNT = 60;
    private int[] px = new int[PARTICLE_COUNT];
    private int[] py = new int[PARTICLE_COUNT];
    private int[] ps = new int[PARTICLE_COUNT];
    private float[] pa = new float[PARTICLE_COUNT];
    private int[] pdy = new int[PARTICLE_COUNT];
    private final Random rand = new Random();
    private boolean particlesInited = false;

    // ====== 构造 ======
    public UIManager() {
        setFocusable(true);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                handleClick(e.getX(), e.getY());
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                handleHover(e.getX(), e.getY());
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKey(e.getKeyCode());
            }
            @Override
            public void keyReleased(KeyEvent e) {
                handleKeyRelease(e.getKeyCode());
            }
        });
    }

    // ====== 注入游戏组件 ======
    public void setGameFrame(GameJFrame frame) { this.gameFrame = frame; }
    public void setGamePanel(GameMainJPanel panel) { this.gamePanel = panel; }
    public void setGameThread(GameThread thread) { this.gameThread = thread; }
    public void setGameListener(GameListener listener) { this.gameListener = listener; }

    // ====== 根据实际面板大小动态计算所有UI元素位置 ======
    private void updateLayout() {
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;

        // 初始化粒子（在面板尺寸确定后）
        if (!particlesInited) {
            for (int i = 0; i < PARTICLE_COUNT; i++) {
                px[i] = rand.nextInt(w);
                py[i] = rand.nextInt(h);
                ps[i] = 1 + rand.nextInt(3);
                pa[i] = 0.1f + rand.nextFloat() * 0.4f;
                pdy[i] = 1 + rand.nextInt(2);
            }
            particlesInited = true;
        }

        // 菜单按钮：居中，垂直等距排列
        int btnW = 300, btnH = 56, btnGap = 22;
        int btnX = w / 2 - btnW / 2;
        int startY = (int)(h * 0.52);
        BTN_START.setBounds(btnX, startY, btnW, btnH);
        BTN_LEVEL.setBounds(btnX, startY + btnH + btnGap, btnW, btnH);
        BTN_QUIT.setBounds(btnX, startY + 2 * (btnH + btnGap), btnW, btnH);

        // 关卡选择网格：居中
        int gridTotalW = LEVEL_COLS * LEVEL_BTN_W + (LEVEL_COLS - 1) * LEVEL_GAP;
        int gridTotalH = 2 * LEVEL_BTN_H + LEVEL_GAP;
        levelGridX = w / 2 - gridTotalW / 2;
        levelGridY = h / 2 - gridTotalH / 2 + 10;

        // 暂停按钮：基于面板中心
        int pauseBtnW = 300, pauseBtnH = 50;
        int pauseBtnX = w / 2 - pauseBtnW / 2;
        int pauseBaseY = h / 2 - 30;
        BTN_RESUME.setBounds(pauseBtnX, pauseBaseY, pauseBtnW, pauseBtnH);
        BTN_BACK_MENU.setBounds(pauseBtnX, pauseBaseY + pauseBtnH + 18, pauseBtnW, pauseBtnH);

        // Game Over 按钮：与暂停按钮相同布局
        int goBtnW = 300, goBtnH = 50;
        int goBtnX = w / 2 - goBtnW / 2;
        int goBaseY = h / 2 + 20;
        BTN_RESTART.setBounds(goBtnX, goBaseY, goBtnW, goBtnH);
        BTN_GO_MENU.setBounds(goBtnX, goBaseY + goBtnH + 18, goBtnW, goBtnH);
    }

    // ====== 屏幕切换 ======
    public void showMenu() {
        stopRepaintLoop();
        currentScreen = MENU;
        gamePaused = false;
        GameThread.paused = false;
        menuSelection = 0;
        repaint();
        SwingUtilities.invokeLater(() -> requestFocusInWindow());
    }

    public void showLevelSelect() {
        stopRepaintLoop();
        currentScreen = LEVEL_SELECT;
        selectedLevelIndex = 0;
        repaint();
        SwingUtilities.invokeLater(() -> requestFocusInWindow());
    }

    public void showGame() {
        currentScreen = PLAYING;
        gamePaused = false;
        GameThread.paused = false;
        startRepaintLoop();
        SwingUtilities.invokeLater(() -> requestFocusInWindow());
    }

    /** 启动持续刷新线程（游戏模式下调用，约100fps） */
    private void startRepaintLoop() {
        stopRepaintLoop();
        repaintRunning = true;
        repaintThread = new Thread(() -> {
            while (repaintRunning) {
                repaint();
                try { Thread.sleep(10); } catch (InterruptedException e) { break; }
            }
        }, "UIRepaint");
        repaintThread.setDaemon(true);
        repaintThread.start();
    }

    /** 停止刷新线程 */
    private void stopRepaintLoop() {
        repaintRunning = false;
        if (repaintThread != null) {
            repaintThread.interrupt();
            repaintThread = null;
        }
    }

    // ====== 游戏流程控制 ======
    public void pauseGame() {
        if (currentScreen != PLAYING) return;
        gamePaused = true;
        GameThread.paused = true;
        pauseSelection = 0;
        repaint();
        SwingUtilities.invokeLater(() -> requestFocusInWindow());
    }

    public void resumeGame() {
        gamePaused = false;
        GameThread.paused = false;
        startRepaintLoop();
        SwingUtilities.invokeLater(() -> requestFocusInWindow());
        repaint();
    }

    public void quitToMenu() {
        gamePaused = false;
        GameThread.paused = false;
        GameThread.gameOver = true;
        clearAllElements();
        showMenu();
    }

    public void startGameFromMenu() {
        startLevel(1);
    }

    public void selectLevel(int level) {
        startLevel(level);
    }

    // ====== 开始指定关卡 ======
    private void startLevel(int level) {
        clearAllElements();
        LevelManager lm = LevelManager.getInstance();
        lm.initLevel(level);
        GameLoad.reloadBackground();
        ElementObj playerFactory = GameLoad.getObj("play");
        if (playerFactory != null) {
            ElementObj player = playerFactory.createElement("100,480");
            ElementManager.getManager().addElement(player, GameElement.PLAYER);
        }
        GameThread.gameOver = false;
        GameThread.paused = false;
        GameThread.restartRequested = false;
        GameThread.ready = true; // 通知 GameThread 开始游戏循环
        gamePaused = false;
        showGame();
    }

    // ====== 清除所有游戏元素 ======
    private void clearAllElements() {
        ElementManager em = ElementManager.getManager();
        em.getElementsByKey(GameElement.PLAYER).clear();
        em.getElementsByKey(GameElement.ENEMY).clear();
        em.getElementsByKey(GameElement.KNIFE_ENEMY).clear();
        em.getElementsByKey(GameElement.BOSS).clear();
        em.getElementsByKey(GameElement.PLAYER_BULLET).clear();
        em.getElementsByKey(GameElement.ENEMY_BULLET).clear();
        em.getElementsByKey(GameElement.BOMB).clear();
        em.getElementsByKey(GameElement.EXPLOSION).clear();
        em.getElementsByKey(GameElement.HOSTAGE).clear();
        em.getElementsByKey(GameElement.PLANE).clear();
        em.getElementsByKey(GameElement.BACKGROUND).clear();
    }

    // ====== 重新开始当前关卡 ======
    public void restartCurrentLevel() {
        LevelManager lm = LevelManager.getInstance();
        startLevel(lm.getCurrentLevel());
    }

    // ====== 键盘处理 ======
    private void handleKey(int keyCode) {
        switch (currentScreen) {
            case MENU: handleMenuKey(keyCode); break;
            case LEVEL_SELECT: handleLevelSelectKey(keyCode); break;
            case PLAYING:
                if (GameThread.gameOver) {
                    handleGameOverKey(keyCode);
                } else if (gamePaused) {
                    handlePauseKey(keyCode);
                } else {
                    if (gameListener != null) gameListener.forwardKeyEvent(keyCode, true);
                }
                break;
        }
    }

    /** 转发 keyReleased 给 GameListener */
    private void handleKeyRelease(int keyCode) {
        if (currentScreen == PLAYING && gameListener != null) {
            gameListener.forwardKeyEvent(keyCode, false);
        }
    }

    private void handleMenuKey(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                menuSelection = 0;
                repaint();
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                menuSelection = 1;
                repaint();
                break;
            case KeyEvent.VK_ENTER:
            case KeyEvent.VK_SPACE:
                if (menuSelection == 0) startGameFromMenu();
                else showLevelSelect();
                break;
            case KeyEvent.VK_ESCAPE:
                System.exit(0);
                break;
        }
    }

    private void handleLevelSelectKey(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                if (selectedLevelIndex > 0) { selectedLevelIndex--; repaint(); }
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                if (selectedLevelIndex < 5) { selectedLevelIndex++; repaint(); }
                break;
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                if (selectedLevelIndex >= LEVEL_COLS) { selectedLevelIndex -= LEVEL_COLS; repaint(); }
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                if (selectedLevelIndex + LEVEL_COLS < 6) { selectedLevelIndex += LEVEL_COLS; repaint(); }
                break;
            case KeyEvent.VK_ENTER:
            case KeyEvent.VK_SPACE:
                selectLevel(selectedLevelIndex + 1);
                break;
            case KeyEvent.VK_ESCAPE:
                showMenu();
                break;
        }
    }

    private void handlePauseKey(int keyCode) {
        if (!gamePaused) return;
        switch (keyCode) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                pauseSelection = 0;
                repaint();
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                pauseSelection = 1;
                repaint();
                break;
            case KeyEvent.VK_ENTER:
            case KeyEvent.VK_SPACE:
                if (pauseSelection == 0) resumeGame();
                else quitToMenu();
                break;
            case KeyEvent.VK_ESCAPE:
                resumeGame();
                break;
        }
    }

    // ====== 鼠标点击 ======
    private void handleGameOverKey(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                gameOverSelection = 0;
                repaint();
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                gameOverSelection = 1;
                repaint();
                break;
            case KeyEvent.VK_ENTER:
            case KeyEvent.VK_SPACE:
                if (gameOverSelection == 0) restartCurrentLevel();
                else quitToMenu();
                break;
            case KeyEvent.VK_R:
                restartCurrentLevel();
                break;
            case KeyEvent.VK_ESCAPE:
                quitToMenu();
                break;
        }
    }

    private void handleClick(int mx, int my) {
        switch (currentScreen) {
            case MENU:
                if (BTN_START.contains(mx, my)) startGameFromMenu();
                else if (BTN_LEVEL.contains(mx, my)) showLevelSelect();
                else if (BTN_QUIT.contains(mx, my)) System.exit(0);
                break;
            case LEVEL_SELECT:
                for (int i = 0; i < 6; i++) {
                    int col = i % LEVEL_COLS, row = i / LEVEL_COLS;
                    int bx = levelGridX + col * (LEVEL_BTN_W + LEVEL_GAP);
                    int by = levelGridY + row * (LEVEL_BTN_H + LEVEL_GAP);
                    if (mx >= bx && mx <= bx + LEVEL_BTN_W && my >= by && my <= by + LEVEL_BTN_H) {
                        selectLevel(i + 1);
                        return;
                    }
                }
                // 返回按钮区域
                int backY = levelGridY + 2 * (LEVEL_BTN_H + LEVEL_GAP) + 20;
                if (mx >= 30 && mx <= 230 && my >= backY && my <= backY + 40) showMenu();
                break;
            case PLAYING:
                if (GameThread.gameOver) {
                    if (BTN_RESTART.contains(mx, my)) restartCurrentLevel();
                    else if (BTN_GO_MENU.contains(mx, my)) quitToMenu();
                } else if (gamePaused) {
                    if (BTN_RESUME.contains(mx, my)) resumeGame();
                    else if (BTN_BACK_MENU.contains(mx, my)) quitToMenu();
                } else {
                    // 非暂停状态：转发鼠标点击给 GameListener 处理射击
                    if (gameListener != null) gameListener.forwardMousePress(mx, my, MouseEvent.BUTTON1);
                }
                break;
        }
    }

    // ====== 鼠标悬停 ======
    private void handleHover(int mx, int my) {
        if (currentScreen == LEVEL_SELECT) {
            int oldHover = levelHoverIndex;
            levelHoverIndex = -1;
            for (int i = 0; i < 6; i++) {
                int col = i % LEVEL_COLS, row = i / LEVEL_COLS;
                int bx = levelGridX + col * (LEVEL_BTN_W + LEVEL_GAP);
                int by = levelGridY + row * (LEVEL_BTN_H + LEVEL_GAP);
                if (mx >= bx && mx <= bx + LEVEL_BTN_W && my >= by && my <= by + LEVEL_BTN_H) {
                    levelHoverIndex = i;
                    break;
                }
            }
            if (oldHover != levelHoverIndex) repaint();
        }
    }

    // ====== 绘制入口 ======
    @Override
    public void paint(Graphics g) {
        updateLayout(); // 每帧根据实际面板大小更新位置
        switch (currentScreen) {
            case MENU: drawMenu(g); break;
            case LEVEL_SELECT: drawLevelSelect(g); break;
            case PLAYING:
                if (gamePanel != null) gamePanel.paint(g);
                if (GameThread.gameOver) drawGameOverOverlay(g);
                else if (gamePaused) drawPauseOverlay(g);
                break;
        }
    }

    // ====== 背景绘制 ======
    private void drawBackground(Graphics g, int w, int h) {
        Graphics2D g2d = (Graphics2D) g;
        GradientPaint gp = new GradientPaint(0, 0, COLOR_BG_TOP, 0, h, COLOR_BG_BOT);
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, w, h);
        g2d.setColor(new Color(255, 255, 255, 8));
        for (int x = 0; x < w; x += 80) g2d.drawLine(x, 0, x, h);
        for (int y = 0; y < h; y += 80) g2d.drawLine(0, y, w, y);
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            py[i] += pdy[i];
            if (py[i] > h) { py[i] = -5; px[i] = rand.nextInt(Math.max(w, 1)); }
            g2d.setColor(new Color(255, 255, 255, (int) (pa[i] * 255)));
            g2d.fillOval(px[i], py[i], ps[i], ps[i]);
        }
    }

    // ====== 主菜单 ======
    private void drawMenu(Graphics g) {
        int w = getWidth(), h = getHeight();
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        drawBackground(g2d, w, h);

        // 标题
        g2d.setFont(FONT_TITLE);
        String title = "合金弹头";
        int tw = g2d.getFontMetrics().stringWidth(title);
        int tx = w / 2 - tw / 2;
        int titleY = (int)(h * 0.26);
        g2d.setColor(COLOR_TITLE_SHADOW);
        g2d.drawString(title, tx + 3, titleY + 3);
        g2d.setColor(COLOR_TITLE);
        g2d.drawString(title, tx, titleY);

        // 副标题
        g2d.setFont(FONT_SUBTITLE);
        String sub = "MVC 完整版  -  团队合作项目";
        int sw = g2d.getFontMetrics().stringWidth(sub);
        g2d.setColor(new Color(180, 200, 255));
        g2d.drawString(sub, w / 2 - sw / 2, titleY + 45);

        // 按钮
        drawMenuButton(g2d, BTN_START, "开 始 游 戏", "Enter", menuSelection == 0);
        drawMenuButton(g2d, BTN_LEVEL, "选 择 关 卡", "L", menuSelection == 1);
        drawMenuButton(g2d, BTN_QUIT, "退 出 游 戏", "Esc", false);

        // 底部操作提示
        g2d.setFont(FONT_HINT);
        g2d.setColor(new Color(150, 160, 190));
        String hint = "W/S 或 ↑/↓ 选择    Enter 确认    ESC 退出";
        int hw = g2d.getFontMetrics().stringWidth(hint);
        g2d.drawString(hint, w / 2 - hw / 2, h - 18);

        g2d.dispose();
    }

    // ====== 主菜单按钮 ======
    private void drawMenuButton(Graphics2D g2d, Rectangle btn, String text, String key, boolean selected) {
        Color bg = selected ? COLOR_BTN_HOVER : COLOR_BTN_NORMAL;
        Color border = selected ? COLOR_ACCENT : COLOR_BTN_BORDER;
        float alpha = selected ? 0.95f : 0.85f;

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2d.setColor(bg);
        g2d.fillRoundRect(btn.x, btn.y, btn.width, btn.height, 12, 12);
        g2d.setColor(border);
        g2d.setStroke(new BasicStroke(selected ? 3 : 2));
        g2d.drawRoundRect(btn.x, btn.y, btn.width, btn.height, 12, 12);

        if (selected) {
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.08f));
            g2d.setColor(COLOR_ACCENT);
            g2d.fillRoundRect(btn.x, btn.y, btn.width, btn.height, 12, 12);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        }

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        g2d.setFont(FONT_BTN);
        FontMetrics fm = g2d.getFontMetrics();
        int textX = btn.x + btn.width / 2 - fm.stringWidth(text) / 2;
        int textY = btn.y + btn.height / 2 + fm.getAscent() / 2 - 3;
        g2d.setColor(selected ? Color.WHITE : COLOR_BTN_TEXT);
        g2d.drawString(text, textX, textY);

        // 快捷键标签（仅当右边有空间时显示）
        int w = getWidth();
        int rightEdge = btn.x + btn.width + 12 + 50;
        if (rightEdge < w) {
            g2d.setFont(FONT_KEY);
            g2d.setColor(selected ? COLOR_ACCENT : new Color(100, 120, 160));
            g2d.drawString("[" + key + "]", btn.x + btn.width + 12, btn.y + btn.height / 2 + 5);
        }
    }

    // ====== 关卡选择 ======
    private void drawLevelSelect(Graphics g) {
        int w = getWidth(), h = getHeight();
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        drawBackground(g2d, w, h);

        // 标题
        g2d.setFont(FONT_SUBTITLE);
        String title = "选 择 关 卡";
        int tw = g2d.getFontMetrics().stringWidth(title);
        g2d.setColor(COLOR_TITLE);
        g2d.drawString(title, w / 2 - tw / 2, (int)(h * 0.10));

        // 关卡网格
        String[] levelNames = {"新手训练", "丛林突袭", "BOSS 初见", "沙漠风暴", "刀客伏击", "终极决战"};
        int[] stars = {0, 0, 0, 0, 0, 0};

        for (int i = 0; i < 6; i++) {
            int col = i % LEVEL_COLS, row = i / LEVEL_COLS;
            int bx = levelGridX + col * (LEVEL_BTN_W + LEVEL_GAP);
            int by = levelGridY + row * (LEVEL_BTN_H + LEVEL_GAP);
            boolean unlocked = true;
            boolean selected = (i == selectedLevelIndex);
            boolean hovered = (i == levelHoverIndex);
            drawLevelButton(g2d, bx, by, i + 1, levelNames[i], stars[i], unlocked, selected, hovered);
        }

        // 返回按钮
        int backY = levelGridY + 2 * (LEVEL_BTN_H + LEVEL_GAP) + 20;
        g2d.setFont(FONT_BTN);
        g2d.setColor(new Color(180, 200, 255));
        g2d.drawString("< 返回主菜单", 30, backY + 25);

        // 操作提示
        g2d.setFont(FONT_HINT);
        g2d.setColor(new Color(150, 160, 190));
        String hint = "方向键/WASD 选择    Enter 进入关卡    ESC 返回";
        int hw = g2d.getFontMetrics().stringWidth(hint);
        g2d.drawString(hint, w / 2 - hw / 2, h - 18);

        g2d.dispose();
    }

    // ====== 关卡按钮 ======
    private void drawLevelButton(Graphics2D g2d, int x, int y, int num, String name,
                                  int stars, boolean unlocked, boolean selected, boolean hovered) {
        Color bg = unlocked ? (hovered ? new Color(70, 100, 160) : COLOR_UNLOCKED) : COLOR_LOCKED;
        Color border = selected ? new Color(255, 220, 80) :
                       (unlocked ? new Color(80, 120, 200) : new Color(60, 60, 60));

        // 阴影
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
        g2d.setColor(Color.BLACK);
        g2d.fillRoundRect(x + 4, y + 4, LEVEL_BTN_W, LEVEL_BTN_H, 16, 16);

        // 主体
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        g2d.setColor(bg);
        g2d.fillRoundRect(x, y, LEVEL_BTN_W, LEVEL_BTN_H, 16, 16);

        // 选中光晕
        if (selected && unlocked) {
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.15f));
            g2d.setColor(COLOR_GOLD);
            g2d.fillRoundRect(x, y, LEVEL_BTN_W, LEVEL_BTN_H, 16, 16);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        }

        // 边框
        g2d.setColor(border);
        g2d.setStroke(new BasicStroke(selected ? 3 : 2));
        g2d.drawRoundRect(x, y, LEVEL_BTN_W, LEVEL_BTN_H, 16, 16);

        // 关卡编号
        g2d.setFont(FONT_LEVEL_NUM);
        g2d.setColor(unlocked ? (selected ? COLOR_GOLD : new Color(200, 220, 255))
                               : new Color(120, 120, 120));
        String numStr = String.valueOf(num);
        int nw = g2d.getFontMetrics().stringWidth(numStr);
        g2d.drawString(numStr, x + LEVEL_BTN_W / 2 - nw / 2, y + 60);

        // MISSION 标签
        g2d.setFont(FONT_SMALL);
        g2d.setColor(unlocked ? new Color(140, 170, 220) : new Color(100, 100, 100));
        String mission = "MISSION " + num;
        int mw = g2d.getFontMetrics().stringWidth(mission);
        g2d.drawString(mission, x + LEVEL_BTN_W / 2 - mw / 2, y + 82);

        // 关卡名
        g2d.setFont(FONT_LEVEL_NAME);
        int nmw = g2d.getFontMetrics().stringWidth(name);
        g2d.drawString(name, x + LEVEL_BTN_W / 2 - nmw / 2, y + 105);

        // 星星
        if (unlocked) {
            int starY = y + LEVEL_BTN_H - 20;
            int starStartX = x + LEVEL_BTN_W / 2 - 30;
            for (int s = 0; s < 3; s++) {
                g2d.setColor(s < stars ? COLOR_GOLD : new Color(60, 70, 100));
                g2d.drawString("★", starStartX + s * 20, starY);
            }
        }

        // 锁定图标
        if (!unlocked) {
            g2d.setFont(new Font("微软雅黑", Font.BOLD, 32));
            g2d.setColor(new Color(150, 150, 150));
            String lock = "🔒";
            int lw = g2d.getFontMetrics().stringWidth(lock);
            g2d.drawString(lock, x + LEVEL_BTN_W / 2 - lw / 2, y + LEVEL_BTN_H / 2 + 12);
        }
    }

    // ====== Game Over 遮罩 ======
    private void drawGameOverOverlay(Graphics g) {
        int w = getWidth(), h = getHeight();
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        // 半透明红色遮罩
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
        g2d.setColor(new Color(30, 5, 5));
        g2d.fillRect(0, 0, w, h);
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));

        // 面板
        int panelW = Math.min(420, w - 60);
        int panelH = 320;
        int panelX = w / 2 - panelW / 2;
        int panelY = h / 2 - panelH / 2 - 20;

        // 面板阴影
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
        g2d.setColor(Color.BLACK);
        g2d.fillRoundRect(panelX + 5, panelY + 5, panelW, panelH, 20, 20);
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));

        // 面板主体
        g2d.setColor(new Color(40, 15, 15));
        g2d.fillRoundRect(panelX, panelY, panelW, panelH, 20, 20);
        g2d.setColor(new Color(200, 60, 60));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(panelX, panelY, panelW, panelH, 20, 20);

        // GAME OVER 标题
        g2d.setFont(new Font("微软雅黑", Font.BOLD, 52));
        g2d.setColor(new Color(255, 80, 80));
        String goTitle = "GAME OVER";
        int gotw = g2d.getFontMetrics().stringWidth(goTitle);
        g2d.drawString(goTitle, w / 2 - gotw / 2, panelY + 65);

        // 副标题
        g2d.setFont(new Font("微软雅黑", Font.PLAIN, 20));
        g2d.setColor(new Color(255, 180, 180));
        String goSub = "任务失败";
        int gosw = g2d.getFontMetrics().stringWidth(goSub);
        g2d.drawString(goSub, w / 2 - gosw / 2, panelY + 100);

        // 分割线
        g2d.setColor(new Color(200, 60, 60));
        g2d.drawLine(panelX + 30, panelY + 115, panelX + panelW - 30, panelY + 115);

        // 按钮
        drawGameOverButton(g2d, BTN_RESTART, "重 新 开 始", "R", gameOverSelection == 0);
        drawGameOverButton(g2d, BTN_GO_MENU, "返 回 主 菜 单", "ESC", gameOverSelection == 1);

        // 底部提示
        g2d.setFont(FONT_SMALL);
        g2d.setColor(new Color(180, 120, 120));
        String hintStr = "W/S 选择   Enter 确认   R 重新开始   ESC 返回菜单";
        int hintw = g2d.getFontMetrics().stringWidth(hintStr);
        g2d.drawString(hintStr, w / 2 - hintw / 2, h - 15);
    }

    private void drawGameOverButton(Graphics2D g2d, Rectangle btn, String text, String key, boolean selected) {
        Color bg = selected ? new Color(120, 40, 40) : new Color(60, 20, 20);
        Color border = selected ? new Color(255, 100, 100) : new Color(150, 60, 60);

        g2d.setColor(bg);
        g2d.fillRoundRect(btn.x, btn.y, btn.width, btn.height, 10, 10);
        g2d.setColor(border);
        g2d.setStroke(new BasicStroke(selected ? 2 : 1));
        g2d.drawRoundRect(btn.x, btn.y, btn.width, btn.height, 10, 10);

        g2d.setFont(FONT_PAUSE_BTN);
        g2d.setColor(selected ? Color.WHITE : new Color(240, 200, 200));
        FontMetrics fm = g2d.getFontMetrics();
        int textX = btn.x + btn.width / 2 - fm.stringWidth(text) / 2;
        int textY = btn.y + btn.height / 2 + fm.getAscent() / 2 - 3;
        g2d.drawString(text, textX, textY);

        // 快捷键标签
        g2d.setFont(FONT_KEY);
        g2d.setColor(selected ? new Color(255, 100, 100) : new Color(150, 80, 80));
        g2d.drawString("[" + key + "]", btn.x + btn.width + 12, btn.y + btn.height / 2 + 5);
    }

    // ====== 暂停遮罩 ======
    private void drawPauseOverlay(Graphics g) {
        int w = getWidth(), h = getHeight();
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        // 半透明遮罩
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
        g2d.setColor(new Color(10, 15, 35));
        g2d.fillRect(0, 0, w, h);
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));

        // 暂停面板
        int panelW = Math.min(400, w - 60);
        int panelH = 280;
        int panelX = w / 2 - panelW / 2;
        int panelY = h / 2 - panelH / 2;

        // 面板阴影
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
        g2d.setColor(Color.BLACK);
        g2d.fillRoundRect(panelX + 5, panelY + 5, panelW, panelH, 20, 20);
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));

        // 面板主体
        g2d.setColor(new Color(25, 35, 65));
        g2d.fillRoundRect(panelX, panelY, panelW, panelH, 20, 20);
        g2d.setColor(new Color(80, 120, 200));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(panelX, panelY, panelW, panelH, 20, 20);

        // 标题
        g2d.setFont(FONT_PAUSE_TITLE);
        g2d.setColor(COLOR_TITLE);
        String pauseTitle = "游戏暂停";
        int ptw = g2d.getFontMetrics().stringWidth(pauseTitle);
        g2d.drawString(pauseTitle, w / 2 - ptw / 2, panelY + 60);

        // 分割线
        g2d.setColor(new Color(80, 120, 200));
        g2d.drawLine(panelX + 30, panelY + 80, panelX + panelW - 30, panelY + 80);

        // 继续按钮
        drawPauseButton(g2d, BTN_RESUME, "继 续 游 戏", pauseSelection == 0);
        // 返回按钮
        drawPauseButton(g2d, BTN_BACK_MENU, "返 回 主 菜 单", pauseSelection == 1);

        // 底部操作提示
        g2d.setFont(FONT_SMALL);
        g2d.setColor(new Color(120, 140, 180));
        String hintStr = "W/S 选择  Enter 确认  ESC 继续";
        int hintw = g2d.getFontMetrics().stringWidth(hintStr);
        g2d.drawString(hintStr, w / 2 - hintw / 2, h - 15);
    }

    // ====== 暂停菜单按钮 ======
    private void drawPauseButton(Graphics2D g2d, Rectangle btn, String text, boolean selected) {
        Color bg = selected ? new Color(60, 90, 150) : new Color(35, 45, 75);
        Color border = selected ? COLOR_ACCENT : new Color(70, 100, 170);

        g2d.setColor(bg);
        g2d.fillRoundRect(btn.x, btn.y, btn.width, btn.height, 10, 10);
        g2d.setColor(border);
        g2d.setStroke(new BasicStroke(selected ? 2 : 1));
        g2d.drawRoundRect(btn.x, btn.y, btn.width, btn.height, 10, 10);

        g2d.setFont(FONT_PAUSE_BTN);
        g2d.setColor(selected ? Color.WHITE : new Color(200, 210, 240));
        FontMetrics fm = g2d.getFontMetrics();
        int textX = btn.x + btn.width / 2 - fm.stringWidth(text) / 2;
        int textY = btn.y + btn.height / 2 + fm.getAscent() / 2 - 3;
        g2d.drawString(text, textX, textY);
    }

    // ====== Getters ======
    public int getCurrentScreen() { return currentScreen; }
    public boolean isGamePaused() { return gamePaused; }
}

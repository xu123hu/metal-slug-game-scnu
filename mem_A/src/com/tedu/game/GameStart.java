package com.tedu.game;

import java.io.File;
import java.net.URL;
import java.net.URLDecoder;

import com.tedu.controller.GameListener;
import com.tedu.controller.GameThread;
import com.tedu.manager.AnimationLoader;
import com.tedu.show.GameJFrame;
import com.tedu.show.GameMainJPanel;
import com.tedu.show.UIManager;
import com.tedu.manager.GameLoad;

public class GameStart {
	/**
	 * 程序的唯一入口
	 */
	public static void main(String[] args) {
		initImageBaseDir();

		// 创建游戏组件
		GameJFrame gj = new GameJFrame();
		GameMainJPanel jp = new GameMainJPanel();
		GameListener listener = new GameListener();
		GameThread th = new GameThread();

		// 创建 UI 管理器（主菜单、选关、暂停）
		UIManager uiManager = new UIManager();
		uiManager.setGameFrame(gj);
		uiManager.setGamePanel(jp);
		uiManager.setGameThread(th);
		uiManager.setGameListener(listener);
		listener.setUIManager(uiManager);

		// 将 UIManager 设为窗体内容面板，显示主菜单
		gj.setContentPane(uiManager);
		gj.addMouseListener(listener);
		gj.setVisible(true);
		uiManager.showMenu();

		// 后台加载游戏资源（图片、对象映射、动画配置）
		new Thread(() -> {
			GameLoad.loadResources();
		}).start();

		// 启动游戏主线程（会在后台等待 UIManager.startLevel() 发出 ready 信号）
		th.start();
	}

	/**
	 * 自动定位项目根目录下的 image 文件夹，避免相对路径依赖当前工作目录。
	 */
	private static void initImageBaseDir() {
		try {
			URL url = GameStart.class.getProtectionDomain().getCodeSource().getLocation();
			String path = URLDecoder.decode(url.getPath(), "UTF-8");
			File dir = new File(path);
			// 如果当前是从 bin/ 目录运行，dir 是 bin/；需要向上找到项目根目录
			if (dir.isDirectory()) {
				File imageDir = new File(dir, "image");
				if (imageDir.isDirectory()) {
					AnimationLoader.setBaseDir(imageDir.getAbsolutePath());
					return;
				}
				File parent = dir.getParentFile();
				if (parent != null) {
					imageDir = new File(parent, "image");
					if (imageDir.isDirectory()) {
						AnimationLoader.setBaseDir(imageDir.getAbsolutePath());
						return;
					}
				}
			}
			// 兜底：从 user.dir 查找项目根目录
			String userDir = System.getProperty("user.dir");
			if (userDir != null) {
				String[] candidates = {
					userDir + "/MVC游戏开发框架/image",
					userDir + "/mem_A/image",
					userDir + "/image"
				};
				for (String candidate : candidates) {
					File imageDir = new File(candidate);
					if (imageDir.isDirectory()) {
						AnimationLoader.setBaseDir(imageDir.getAbsolutePath());
						return;
					}
				}
			}
		} catch (Exception e) {
			System.err.println("初始化图片目录失败：" + e.getMessage());
		}
	}

}

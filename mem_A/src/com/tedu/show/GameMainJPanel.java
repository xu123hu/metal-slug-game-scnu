package com.tedu.show;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;

import com.tedu.element.ElementObj;
import com.tedu.controller.LevelManager;
import com.tedu.manager.ElementManager;
import com.tedu.manager.GameElement;

/**
 * @说明 游戏的主要面板
 * @author renjj
 * @功能说明 主要进行元素的显示，同时进行界面的刷新(多线程)
 */
public class GameMainJPanel extends JPanel implements Runnable{
//	联动管理器
	private ElementManager em;
	
	public GameMainJPanel() {
		init();
	}

	public void init() {
		em = ElementManager.getManager();//得到元素管理器对象
	}
	/**
	 * paint方法是进行绘画元素。
	 * 绘画时是有固定的顺序，先绘画的图片会在底层，后绘画的图片会覆盖先绘画的
	 * 约定：本方法只执行一次,想实时刷新需要使用 多线程
	 */
	@Override  //用于绘画的    Graphics 画笔 专门用于绘画的
	public void paint(Graphics g) {
		super.paint(g);  //调用父类的paint方法
		Map<GameElement, List<ElementObj>> all = em.getGameElements();
		int camX = LevelManager.getCameraOffsetX();
		for(GameElement ge:GameElement.values()) {
			// 复制列表，避免游戏线程增删元素时 ConcurrentModificationException
			List<ElementObj> list = new java.util.ArrayList<>(all.get(ge));
			if (ge == GameElement.BACKGROUND) {
				// 背景自己处理相机偏移
				for(ElementObj obj : list) {
					obj.showElement(g);
				}
			} else {
				// 其他所有元素统一应用相机偏移
				Graphics2D g2d = (Graphics2D) g.create();
				g2d.translate(-camX, 0);
				for(ElementObj obj : list) {
					obj.showElement(g2d);
				}
				g2d.dispose();
			}
		}
		// 绘制 HUD（最顶层，不应用相机偏移）
		HUD.drawHUD(g);
	}
	@Override
	public void run() {  //接口实现
		while(true) {
			this.repaint();
			try {
				Thread.sleep(10);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}		
		}
	}
}











package com.tedu.manager;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import javax.swing.ImageIcon;

import com.tedu.controller.LevelManager;
import com.tedu.element.Background;
import com.tedu.element.ElementObj;

/**
 * @说明  加载器(工具：用户读取配置文件的工具)工具类,大多提供的是 static方法
 * @author renjj
 *
 */
public class GameLoad {
//	得到资源管理器
	private static ElementManager em=ElementManager.getManager();
	
//	图片集合  使用map来进行存储     枚举类型配合移动(扩展)
	public static Map<String,ImageIcon> imgMap = new HashMap<>();
	
	public static Map<String,List<ImageIcon>> imgMaps;
	
	/** 动画序列缓存：key -> List<ImageIcon> */
	public static Map<String, List<ImageIcon>> animationMap = new HashMap<>();

//	用户读取文件的类
	private static Properties pro =new Properties();	
	/**
	 * @说明 传入地图id有加载方法依据文件规则自动产生地图文件名称，加载文件
	 * @param mapId  文件编号 文件id
	 */
	public static void MapLoad(int mapId) {
//		得到啦我们的文件路径
		String mapName="com/tedu/text/"+mapId+".map";
//		使用io流来获取文件对象   得到类加载器
		ClassLoader classLoader = GameLoad.class.getClassLoader();
		InputStream maps = classLoader.getResourceAsStream(mapName);
		if(maps ==null) {
			System.out.println("地图文件 "+mapName+" 不存在，跳过地图加载");
			return;
		}
		
		// 框架说明：地图元素类通过 obj.pro 中的 "map" 键反射获取，
		// 如果未配置，则跳过地图加载。开发新游戏时，可创建自己的地图元素类
		// 并在 obj.pro 中添加：map=your.package.YourMapObj
		ElementObj mapFactory = getObj("map");
		if(mapFactory == null) {
			System.out.println("未在 obj.pro 中配置地图元素类(map)，跳过地图加载");
			return;
		}
		
		try {
//			以后用的 都是 xml 和 json
			pro.clear();
			pro.load(new InputStreamReader(maps, "UTF-8"));
//			可以直接动态的获取所有的key，有key就可以获取 value
//			java学习中最好的老师 是 java的API文档。
			Enumeration<?> names = pro.propertyNames();
			while(names.hasMoreElements()) {//获取是无序的
//				这样的迭代都有一个问题：一次迭代一个元素。
				String key=names.nextElement().toString();
				System.out.println(pro.getProperty(key));
//				就可以自动的创建和加载 我们的地图啦 
				String [] arrs=pro.getProperty(key).split(";");
				for(int i=0;i<arrs.length;i++) {
					ElementObj element = mapFactory.createElement(key+","+arrs[i]);
					System.out.println(element);
					em.addElement(element, GameElement.BACKGROUND);
				}
			}	
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	/**
	 *@说明 加载图片代码
	 *加载图片 代码和图片之间差 一个 路径问题 
	 */
	public static void loadImg() {//可以带参数，因为不同的关也可能需要不一样的图片资源
		String texturl="com/tedu/text/GameData.pro";//文件的命名可以更加有规律
		ClassLoader classLoader = GameLoad.class.getClassLoader();
		InputStream texts = classLoader.getResourceAsStream(texturl);
//		imgMap用于存放数据
		pro.clear();
		if(texts == null) {
			System.out.println("单张图片配置 "+texturl+" 不存在，跳过加载");
			return;
		}
		try {
			pro.load(new InputStreamReader(texts, "UTF-8"));
			Set<Object> set = pro.keySet();
			String baseDir = AnimationLoader.getBaseDir();
			for(Object o:set) {
				String url = pro.getProperty(o.toString());
				// 使用 AnimationLoader 的绝对路径，避免工作目录问题
				if (baseDir != null && !baseDir.isEmpty()) {
					String relativePath = url;
					// 去掉 "image/" 前缀，因为 baseDir 已经指向 image 目录
					if (relativePath.startsWith("image/") || relativePath.startsWith("image\\")) {
						relativePath = relativePath.substring(6);
					}
					String absPath = baseDir + "/" + relativePath;
					ImageIcon icon = new ImageIcon(absPath);
					imgMap.put(o.toString(), icon);
					System.out.println("loadImg: " + o + " -> " + absPath + " (" + icon.getIconWidth() + "x" + icon.getIconHeight() + ")");
				} else {
					imgMap.put(o.toString(), new ImageIcon(url));
				}
			}
			
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * 加载动画配置文件 animation.pro
	 * 格式：key=prefix 或 key=prefix,start,end,digit
	 */
	public static void loadAnimationConfig() {
		String url = "com/tedu/text/animation.pro";
		ClassLoader loader = GameLoad.class.getClassLoader();
		InputStream is = loader.getResourceAsStream(url);
		if (is == null) {
			System.out.println("animation.pro 不存在，跳过动画配置加载");
			return;
		}
		try {
			pro.clear();
			pro.load(new InputStreamReader(is, "UTF-8"));
			for (Object keyObj : pro.keySet()) {
				String key = keyObj.toString();
				String value = pro.getProperty(key);
				String[] parts = value.split(",");
				if (parts.length == 1) {
					// 前缀自动扫描
					animationMap.put(key, AnimationLoader.loadSequence(parts[0]));
				} else if (parts.length == 2 && parts[1].trim().startsWith("dir=")) {
					// 方向过滤模式：prefix,dir=X
					String prefix = parts[0].trim();
					int direction = Integer.parseInt(parts[1].trim().substring(4));
					animationMap.put(key, AnimationLoader.loadSequenceByDirection(prefix, direction));
				} else if (parts.length >= 3) {
					String prefix = parts[0];
					int start = Integer.parseInt(parts[1]);
					int end = Integer.parseInt(parts[2]);
					int digit = parts.length >= 4 ? Integer.parseInt(parts[3]) : 2;
					animationMap.put(key, AnimationLoader.loadSequence(prefix, start, end, digit));
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * 只加载资源（图片、对象映射、动画配置），不初始化游戏。
	 * UIManager 在后台线程中调用此方法。
	 */
	public static void loadResources() {
		loadObj();
		loadAnimationConfig();
		loadImg();
	}

	/**
	 * 加载玩家 + 初始化关卡
	 */
	public static void loadPlay() {
		loadObj();              // 加载对象映射
		loadAnimationConfig();  // 加载动画序列
		loadImg();              // 加载单张图片
		
		// 初始化关卡管理器
		LevelManager lm = LevelManager.getInstance();
		lm.initLevel(1);
		
		// 加载背景
		loadBackground();
		
		String playStr = "100,480";
		ElementObj obj = getObj("play");
		if (obj == null) {
			System.out.println("未在 obj.pro 中配置玩家类(play)，跳过加载玩家");
			return;
		}
		ElementObj play = obj.createElement(playStr);
		em.addElement(play, GameElement.PLAYER);
	}
	
	/**
	 * 加载背景元素。
	 */
	public static void loadBackground() {
		ElementObj bgFactory = getObj("background");
		if (bgFactory == null) return;
		ElementObj bg = bgFactory.createElement("0,0");
		em.addElement(bg, GameElement.BACKGROUND);
	}
	
	/**
	 * 重新加载背景（关卡切换时调用）。
	 */
	public static void reloadBackground() {
		java.util.List<ElementObj> bgs = em.getElementsByKey(GameElement.BACKGROUND);
		for (ElementObj bg : bgs) {
			if (bg instanceof Background) {
				((Background) bg).reloadForLevel();
				return;
			}
		}
		// 没有背景则新建
		loadBackground();
	}
	
	/**
	 * 临时生成测试敌人（普通敌人 + 持刀敌人）
	 * ★ 所有敌人脚底 Y 统一为 480（与玩家一致），敌人高 70，所以顶部 Y = 410
	 */
	private static final int GROUND_FOOT_Y = 480;
	private static final int ENEMY_HEIGHT = 70;

	private static void loadTestEnemies() {
		ElementObj enemyFactory = getObj("enemy");
		ElementObj knifeFactory = getObj("knife_enemy");
		for (int i = 0; i < 5; i++) {
			if (enemyFactory != null) {
				int x = 600 + (int)(Math.random() * 600);
				int y = GROUND_FOOT_Y - ENEMY_HEIGHT;
				String dir = Math.random() > 0.5 ? "R" : "L";
				ElementObj enemy = enemyFactory.createElement(x + "," + y + "," + dir);
				em.addElement(enemy, GameElement.ENEMY);
			}
		}
		if (knifeFactory != null) {
			int y = GROUND_FOOT_Y - ENEMY_HEIGHT;
			ElementObj knife = knifeFactory.createElement("900," + y + ",L");
			em.addElement(knife, GameElement.KNIFE_ENEMY);
		}
	}
	
	public static ElementObj getObj(String str) {
		try {
			Class<?> class1 = objMap.get(str);
			if(class1 == null) {
				return null;
			}
			Object newInstance = class1.newInstance();
			if(newInstance instanceof ElementObj) {
				return (ElementObj)newInstance;   //这个对象就和 new Play()等价
//				新建立啦一个叫  GamePlay的类
			}
		} catch (InstantiationException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IllegalAccessException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
	}
	
	/**
	 * 扩展： 使用配置文件，来实例化对象 通过固定的key(字符串来实例化)
	 * @param args
	 */
	private static Map<String,Class<?>> objMap=new HashMap<>();
	
	public static void loadObj() {
		String texturl="com/tedu/text/obj.pro";//文件的命名可以更加有规律
		ClassLoader classLoader = GameLoad.class.getClassLoader();
		InputStream texts = classLoader.getResourceAsStream(texturl);
		pro.clear();
		if(texts == null) {
			System.out.println("对象映射配置 "+texturl+" 不存在，跳过加载");
			return;
		}
		try {
			pro.load(new InputStreamReader(texts, "UTF-8"));
			Set<Object> set = pro.keySet();//是一个set集合
			for(Object o:set) {
				String classUrl=pro.getProperty(o.toString());
//				使用反射的方式直接将 类进行获取
				Class<?> forName = Class.forName(classUrl);
				objMap.put(o.toString(), forName);
			}
			
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (ClassNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	
	
//	用于测试
	public static void main(String[] args) {
		MapLoad(5);
	}
	
	
	
	
	
	
	
	
	
}

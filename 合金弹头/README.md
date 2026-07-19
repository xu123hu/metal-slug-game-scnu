# MVC 游戏开发框架使用说明

> 本框架提取自 `D:\ScnuGame\hnsfGame04`（泡泡堂/坦克大战演示项目），严格遵循老师讲解的 MVC 三层游戏开发模式。你可以基于本框架直接开发属于自己的新游戏。

---

## 一、框架简介

本框架采用经典的 **MVC（Model-View-Controller）** 设计模式，将游戏的逻辑、显示、控制解耦，便于维护和扩展。

- **M（Model / 模型）**：负责存储游戏数据，核心是 `ElementManager` 元素管理器 + `ElementObj` 元素基类。
- **V（View / 视图）**：负责界面显示，核心是 `GameJFrame` 窗体 + `GameMainJPanel` 主面板。
- **C（Controller / 控制）**：负责键盘监听和游戏主循环，核心是 `GameListener` + `GameThread`。

---

## 二、目录结构

```
MVC游戏开发框架/
├── README.md                  # 本说明文档
├── .classpath                 # Eclipse 项目配置文件
├── .project                   # Eclipse 项目配置文件
├── image/                     # 图片资源目录（示例资源，开发新游戏时请替换）
│   └── tank/
│       └── play2/             # 主角示例图片
├── src/
│   └── com/tedu/
│       ├── controller/        # 控制层
│       │   ├── GameListener.java   # 键盘监听
│       │   └── GameThread.java     # 游戏主线程（加载、运行、回收）
│       ├── element/           # 元素层（Model）
│       │   ├── ElementObj.java     # 所有元素的抽象基类（完整保留）
│       │   └── Play.java           # 主角子类示例（唯一保留的子类参考）
│       ├── game/              # 程序入口
│       │   └── GameStart.java      # main 方法，组装并启动游戏
│       ├── manager/           # 管理层（Model）
│       │   ├── ElementManager.java # 元素管理器（单例模式）
│       │   ├── GameElement.java    # 元素类型枚举
│       │   └── GameLoad.java       # 资源/地图/对象加载器
│       ├── show/              # 视图层（View）
│       │   ├── GameJFrame.java     # 游戏窗体
│       │   └── GameMainJPanel.java # 游戏主面板（负责绘制）
│       └── text/              # 配置文件
│           ├── GameData.pro        # 图片资源配置
│           ├── obj.pro             # 对象类名反射配置
│           └── 5.map               # 地图配置文件示例
```

> **说明**：原项目中有 4 个具体子类（`Play`、`Enemy`、`MapObj`、`PlayFile`），按老师要求，框架中只保留 `Play.java` 作为子类开发参考。

---

## 三、MVC 各层职责

### 1. Model（模型层）

| 类 | 职责 |
|---|---|
| `ElementObj` | 所有游戏元素的抽象基类，定义了坐标、大小、图片、生死状态、显示、移动、换装、攻击等通用行为。 |
| `ElementManager` | 单例模式，使用 `Map<GameElement, List<ElementObj>>` 统一管理所有元素。 |
| `GameElement` | 枚举类型，区分不同元素类别：`MAPS`、`PLAY`、`ENEMY`、`BOSS`、`PLAYFILE`、`DIE`。 |
| `GameLoad` | 加载器：加载图片 `GameData.pro`、加载对象映射 `obj.pro`、加载地图 `*.map`。 |

### 2. View（视图层）

| 类 | 职责 |
|---|---|
| `GameJFrame` | 游戏窗体：设置大小、标题、关闭方式、居中，注入面板/监听/线程并启动。 |
| `GameMainJPanel` | 游戏主面板：实现 `Runnable`，通过多线程不断调用 `repaint()`，在 `paint()` 中遍历并绘制所有元素。 |

### 3. Controller（控制层）

| 类 | 职责 |
|---|---|
| `GameListener` | 键盘监听：使用 `Set<Integer>` 去重，将键盘事件分发给所有玩家元素。 |
| `GameThread` | 游戏主线程：循环执行 `gameLoad()` → `gameRun()` → `gameOver()`，驱动元素自动化、碰撞检测。 |

---

## 四、快速开始

### 1. 在 Eclipse 中导入

1. 打开 Eclipse。
2. `File` → `Import` → `Existing Projects into Workspace`。
3. 选择 `D:\ScnuGame\MVC游戏开发框架` 目录，导入项目。
4. 运行 `com.tedu.game.GameStart` 的 `main` 方法。

### 2. 运行效果

默认启动后：

- 窗口标题为 `MVC游戏开发框架 - 示例窗口`，大小 `800×600`。
- 会加载 `GameData.pro` 中的示例图片。
- 如果 `obj.pro` 中配置了 `play=com.tedu.element.Play`，会在屏幕中间生成一个玩家。
- 使用键盘 **↑ ↓ ← →** 控制玩家移动，**空格** 发射子弹（若未配置 `file` 则会在控制台提示）。
- 地图加载默认跳过，直到你在 `obj.pro` 中配置 `map=xxx.xxx.MapObj` 并提供对应地图文件。

---

## 五、开发新游戏步骤

### 步骤 1：创建自己的包和类（推荐）

不要直接修改框架核心类。建议新建包，例如 `com.mygame.element`，然后创建自己的元素类。

```
src/com/mygame/element/
├── MyPlayer.java      # 你的主角
├── MyBullet.java      # 你的子弹
├── MyEnemy.java       # 你的敌人
└── MyMapObj.java      # 你的地图块
```

### 步骤 2：继承 ElementObj 创建元素

参考 `Play.java`，一个最小化的元素子类只需要：

```java
package com.mygame.element;

import java.awt.Graphics;
import javax.swing.ImageIcon;
import com.tedu.element.ElementObj;

public class MyPlayer extends ElementObj {
    @Override
    public ElementObj createElement(String str) {
        // str 的格式由你自己约定，例如 "x,y,图片key"
        String[] split = str.split(",");
        this.setX(Integer.parseInt(split[0]));
        this.setY(Integer.parseInt(split[1]));
        ImageIcon icon = com.tedu.manager.GameLoad.imgMap.get(split[2]);
        this.setIcon(icon);
        this.setW(icon.getIconWidth());
        this.setH(icon.getIconHeight());
        return this;
    }

    @Override
    public void showElement(Graphics g) {
        g.drawImage(this.getIcon().getImage(),
                    this.getX(), this.getY(),
                    this.getW(), this.getH(), null);
    }
}
```

常用可重写方法：

| 方法 | 触发时机 | 用途 |
|---|---|---|
| `createElement(String)` | 加载器创建对象时 | 根据配置字符串初始化元素数据。 |
| `showElement(Graphics)` | 每帧绘制时 | 绘制元素外观。 |
| `keyClick(boolean, int)` | 键盘按下/松开时 | 处理玩家控制。 |
| `move()` | 每帧自动化时 | 实现移动逻辑。 |
| `updateImage()` | 每帧自动化时（move 之前） | 切换图片，实现动画/换装。 |
| `add(long)` | 每帧自动化时（move 之后） | 生成新元素，例如发射子弹。 |
| `die()` | 元素死亡被移除前 | 播放死亡动画、掉落道具等。 |

### 步骤 3：配置 obj.pro

`src/com/tedu/text/obj.pro` 使用键值对将字符串别名映射到完整类名，加载器通过反射实例化对象。

```properties
# 示例
play=com.mygame.element.MyPlayer
file=com.mygame.element.MyBullet
map=com.mygame.element.MyMapObj
enemy=com.mygame.element.MyEnemy
```

然后在 `GameLoad.loadPlay()`、`GameLoad.MapLoad()` 或你自己的加载逻辑中使用：

```java
ElementObj obj = GameLoad.getObj("play");
```

### 步骤 4：配置图片资源 GameData.pro

`src/com/tedu/text/GameData.pro` 使用键值对管理图片路径：

```properties
up=image/mygame/player_up.png
down=image/mygame/player_down.png
left=image/mygame/player_left.png
right=image/mygame/player_right.png
brick=image/mygame/brick.png
```

在元素类中通过 `GameLoad.imgMap.get("up")` 获取图片对象。

### 步骤 5：配置地图文件 *.map

地图文件是 `Properties` 格式，示例：

```properties
BRICK=100,100;120,100;140,100
IRON=200,200;220,200
GRASS=300,300
RIVER=400,400
```

规则：

- 等号左边是地图块类型（由你的 `MapObj` 类的 `createElement` 解析）。
- 等号右边是多个坐标，用 `;` 分隔，每个坐标为 `x,y`。
- `GameLoad.MapLoad(int mapId)` 会自动读取 `com/tedu/text/{mapId}.map`。

`MapObj.createElement(String str)` 接收到的字符串格式为：`类型,x,y`。例如 `BRICK,100,100`。

### 步骤 6：自定义 GameThread

如果你的新游戏需要特殊的加载顺序、关卡切换、碰撞规则，可以复制 `GameThread.java` 到自己的包中修改，例如：

```java
package com.mygame.controller;
import com.tedu.controller.GameThread; // 或完全重写
```

然后在 `GameStart.main` 中替换为自定义线程：

```java
MyGameThread th = new MyGameThread();
gj.setThead(th);
```

### 步骤 7：修改 GameStart 入口

将 `com.tedu.game.GameStart` 复制到你自己的包中，或使用原入口，注入自定义的监听/面板/线程：

```java
GameJFrame gj = new GameJFrame();
GameMainJPanel jp = new GameMainJPanel();
GameListener listener = new GameListener();
MyGameThread th = new MyGameThread();

gj.setjPanel(jp);
gj.setKeyListener(listener);
gj.setThead(th);
gj.start();
```

---

## 六、核心类详细说明

### 1. ElementObj（元素基类）

- 封装了所有元素的通用属性：`x, y, w, h, icon, live`。
- 提供了 `getRectangle()` 和 `pk(ElementObj)` 用于碰撞检测。
- 使用 **模板方法模式**：`model(long gameTime)` 固定调用顺序 `updateImage()` → `move()` → `add(gameTime)`。
- 子类只需重写需要的方法即可。

### 2. ElementManager（元素管理器）

- 单例模式，通过 `ElementManager.getManager()` 获取。
- 内部使用 `Map<GameElement, List<ElementObj>>` 存储所有元素。
- 提供 `addElement(ElementObj, GameElement)` 和 `getElementsByKey(GameElement)`。

### 3. GameThread（主线程）

- `gameLoad()`：加载图片、地图、玩家等。
- `gameRun()`：主循环，调用 `moveAndUpdate()` 驱动所有元素，并执行 `ElementPK()` 碰撞检测。
- `moveAndUpdate()`：倒序遍历元素，死亡元素调用 `die()` 后移除，存活元素调用 `model()`。
- `ElementPK()`：两层循环做两两碰撞判定，碰撞后设置双方 `live=false`。

### 4. GameMainJPanel（主面板）

- 实现 `Runnable`，独立线程不断 `repaint()`。
- `paint(Graphics)` 按 `GameElement.values()` 顺序遍历绘制，先绘制的在底层。

---

## 七、常见问题与扩展建议

### 1. 为什么运行时地图没有加载？

因为框架默认没有在 `obj.pro` 中配置 `map` 元素类。配置后即可加载对应 `.map` 文件。

### 2. 为什么按空格没有子弹？

因为框架默认只配置了 `play`，没有配置 `file`。在 `obj.pro` 中添加：

```properties
file=com.mygame.element.MyBullet
```

并实现对应的子弹类即可。

### 3. 如何添加敌人？

1. 创建 `MyEnemy extends ElementObj`。
2. 在 `obj.pro` 中添加 `enemy=com.mygame.element.MyEnemy`。
3. 在 `GameThread.gameLoad()` 中调用加载逻辑，例如 `GameLoad.loadEnemy()`（需自行扩展 `GameLoad`）。
4. 在 `GameThread.gameRun()` 中使用 `em.getElementsByKey(GameElement.ENEMY)` 处理敌人。

### 4. 如何修改窗口大小和标题？

修改 `GameJFrame` 中的：

```java
public static int GameX = 800;
public static int GameY = 600;
this.setTitle("你的游戏标题");
```

### 5. 图片路径错误怎么办？

图片路径是相对于项目根目录的。例如 `image/mygame/player.png` 对应项目根目录下的 `image/mygame/player.png`。

---

## 八、设计思想总结

1. **单一职责**：每个类只负责自己的功能。
2. **开闭原则**：新增元素类型时，只需新增子类并在配置文件中注册，不需要修改框架核心代码。
3. **依赖倒置**：`GameLoad.getObj()` 通过反射和配置文件创建对象，上层代码不依赖具体子类。
4. **单例模式**：`ElementManager` 保证全局只有一个元素管理器，所有模块访问同一份数据。
5. **模板方法模式**：`ElementObj.model()` 定义元素每帧行为顺序，子类选择性重写。

---

## 九、文件来源说明

本框架代码主要提取自 `D:\ScnuGame\hnsfGame04`，并做以下必要调整以使其成为可复用框架：

- 完整保留 `ElementObj.java` 及注释。
- 完整保留 MVC 核心类（`controller`、`manager`、`show`、`game`）。
- 仅保留 `Play.java` 一个具体子类作为参考。
- 移除 `Enemy.java`、`MapObj.java`、`PlayFile.java` 三个游戏专属子类。
- `GameLoad.java` 中的地图加载改为通过 `obj.pro` 反射获取地图元素类，不再硬编码 `MapObj`。
- `Play.java` 的发射子弹逻辑增加空指针保护，未配置 `file` 时不会崩溃。
- `GameJFrame` 标题改为通用标题。

---

**祝你开发出精彩的新游戏！**

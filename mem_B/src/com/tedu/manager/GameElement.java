package com.tedu.manager;

/**
 * 游戏元素枚举。绘制顺序为声明顺序，先声明的在底层。
 */
public enum GameElement {
    BACKGROUND,   // 背景（成员 B 实现）
    PLAYER,       // 玩家
    ENEMY,        // 普通敌人
    KNIFE_ENEMY,  // 持刀敌人
    BOSS,         // BOSS（成员 B 实现）
    PLAYER_BULLET,// 玩家子弹
    ENEMY_BULLET, // 敌人子弹
    PLANE,        // 飞机（成员 B 实现）
    BOMB,         // 炸弹（成员 B 实现）
    EXPLOSION,    // 爆炸特效
    HOSTAGE,      // 人质（成员 B 实现）
    UI_HUD        // HUD（成员 B 实现）
}

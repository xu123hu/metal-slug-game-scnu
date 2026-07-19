# ============== 玩家动画（仅右朝向，左朝向在代码中水平翻转） ==============
player_stand_R=player/stand/stand_,0,10,2
player_run_R=player/run/run_,0,22,2
player_shoot_R=player/shoot/shoot_,0,7,2
player_shoot_up_R=player/shoot_up/shoot_up_,0,7,2
player_jump_R=player/jump/jump_,0,5,2
player_crouch_R=player/crouch/crouch_,0,0,2
player_crouch_shoot_R=player/crouch_shoot/crouch_shoot_,0,16,2
player_knife_R=player/knife/knife_,0,7,2
player_die_R=player/die/die_,0,1,2
player_victory_R=player/victory/victory_,0,6,2

# ============== 敌人动画（单帧） ==============
enemy_scientist_stand=enemy/scientist/scientist_stand_,0,0,2
enemy_scientist_die=enemy/scientist/scientist_die_,0,0,2
enemy_zombie_stand=enemy/zombie/zombie_stand_,0,0,2
enemy_zombie_attack=enemy/zombie/zombie_attack_,0,0,2
enemy_zombie_die=enemy/zombie/zombie_die_,0,0,2

# ============== 子弹 / 炸弹 / 飞机（单帧） ==============
player_bullet=bullet/player_bullet_,0,0,2
enemy_bullet=bullet/enemy_bullet_,0,0,2
bomb=bomb/bomb_,0,0,2
plane=plane/plane_,0,0,2

# ============== 爆炸动画 ==============
bullet_explosion=explosion/bullet_explosion/bullet_explosion_,0,10,2
grenade_explosion=explosion/grenade_explosion/grenade_explosion_,0,19,2

# ============== BOSS 动画 ==============
# 绿色boss出拳（左朝向帧07-20，右朝向帧21-31），加载后在代码中倒序播放
boss_green_attack_L=boss/boss_attack_,7,20,2
boss_green_attack_R=boss/boss_attack_,21,31,2
# 拿刀boss出刀（仅左朝向帧01-16，右朝向在代码中水平翻转）
boss_knife_attack=boss/D_boss_,1,16,2

# ============== 人质动画 ==============
hostage_tied=hostage/hostage_,0,9,2
hostage_rescuing=hostage/hostage_,10,19,2
hostage_run=hostage/hostage_,20,37,2

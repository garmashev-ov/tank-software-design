package ru.mipt.bit.platformer;

import java.time.Duration;

public class GameConfig {
    public static final float TANK_MOVEMENT_SPEED = 2f;
    public static final int TREES_COUNT = 15;
    public static final int TOTAL_TANKS_COUNT = 5;
    public static final int MIN_TANK_HEALTH = 80;
    public static final int MAX_TANK_HEALTH = 100;
    public static final int LEVEL_TILES_WIDTH = 10;
    public static final int LEVEL_TILES_HEIGHT = 8;
    public static final int TILE_SIZE = 128;
    public static final String TREE_TEXTURE_PATH = "images/greenTree.png";
    public static final String PLAYER_TANK_TEXTURE_PATH = "images/tank_blue.png";
    public static final String OTHER_TANK_TEXTURE_PATH = "images/tank_red.png";
    public static final String BULLET_TEXTURE_PATH = "images/bullet3_30x24.png"; // Временно используем текстуру танка
    public static final String LEVEL_MAP_PATH = "level_map.txt";
    public static final String FIELD_PATH = "level.tmx";
    
    // Настройки пуль
    public static final float BULLET_SPEED = 3f;
    public static final int BULLET_DAMAGE = 20;
    public static final Duration TANK_SHOT_INTERVAL = Duration.ofMillis(500);
    
    // Вероятность стрельбы для AI (0.0 - 1.0)
    public static final float AI_SHOOT_PROBABILITY = 0.3f;
}

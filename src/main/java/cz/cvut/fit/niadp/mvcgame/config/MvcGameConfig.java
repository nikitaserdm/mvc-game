package cz.cvut.fit.niadp.mvcgame.config;

import cz.cvut.fit.niadp.mvcgame.bridge.GameColor;

public class MvcGameConfig {
    // window, the playfield is scaled to fit the display
    public static final boolean FULLSCREEN = true;   // false = normal window
    public static final int MAX_X = 1280;
    public static final int MAX_Y = 720;
    public static final int MIN_X = 0;
    public static final int MIN_Y = 0;
    public static final int MOVE_STEP = 6;
    public static final int ENEMY_BOND = 10;   // how far before the edge of the playfield enemies can go before changing direction

    // cannon
    public static final int CANNON_POS_X = 500;
    public static final int CANNON_POS_Y = MAX_Y / 2;

    // missile
    public static final double INIT_ANGLE = 0;
    public static final int INIT_POWER = 10;
    // default ammo of a fresh cannon (a level sets its own)
    public static final int INIT_AMMO = 100;
    public static final double ANGLE_STEP = Math.PI / 18;
    public static final int POWER_STEP = 1;
    public static final double POWER_MIN = 0;
    public static final double POWER_MAX = 100;
    public static final double GRAVITY = 1;
    // the physics was tuned for a 1920 wide playfield, this scale keeps trajectories looking the same on other sizes
    public static final int PHYSICS_REFERENCE_WIDTH = 1920;
    public static final double PHYSICS_SCALE = (double) MAX_X / PHYSICS_REFERENCE_WIDTH;
    public static final int MAGIC_TIME_CONST = 100;
    // todo: add damage per family
    public static final int MISSILE_DAMAGE = -1;

    // trajectory preview, it simulates the frames of a missile that is not fired yet
    public static final int FRAME_TIME_MS = 17;           // about 60 fps, must match the real frame loop
    public static final int PREDICTION_MAX_FRAMES = 2000; // safety limit for the simulation
    public static final int PREVIEW_POINT_STEP = 3;       // draw every n-th simulated frame
    public static final int PREVIEW_DOT_RADIUS = 2;
    public static final GameColor PREVIEW_COLOR = GameColor.DARK_GRAY;

    // missile trail, the last positions of a flying missile
    public static final int TRAIL_LENGTH = 12;
    public static final int TRAIL_MAX_RADIUS = 4;
    public static final GameColor TRAIL_COLOR = GameColor.ORANGE;

    // effects: a small mark for a hit that does not kill, an explosion for a kill
    public static final long HIT_EFFECT_LIFETIME_MS = 100;
    public static final long EXPLOSION_LIFETIME_MS = 350;

    // levels
    public static final int AMMO_PER_ENEMY = 10;         // default ammo of a level = enemies * this
    public static final int TIGHT_LEVEL_EVERY = 4;       // every n-th level has less ammo ...
    public static final double TIGHT_LEVEL_AMMO_FACTOR = 0.6;   // ... this share of the normal amount
    public static final int LEVEL_MAX_ENEMIES = 10;
    public static final int LEVEL_COLUMN_X = 1100;       // x of the first enemy column
    public static final int LEVEL_COLUMN_GAP = 120;      // next columns go to the left
    public static final int LEVEL_COLUMN_ROWS = 5;       // enemies per column
    public static final int LEVEL_ENEMY_MIN_Y = 100;
    public static final int LEVEL_ENEMY_MAX_Y = 620;

    // dynamic difficulty, chosen from the player's accuracy when a level starts
    public static final int DIFFICULTY_MIN_SHOTS = 5;     // fewer shots than this: always normal
    public static final double HARD_ACCURACY = 0.6;       // this accuracy or better: hard
    public static final double EASY_ACCURACY = 0.3;       // this accuracy or worse: easy
    public static final double EASY_AMMO_FACTOR = 1.5;
    public static final double HARD_AMMO_FACTOR = 0.8;
    public static final int HARD_EXTRA_ENEMIES = 2;

    // enemy defense (chain of responsibility): ENEMY1 has a shield, ENEMY2 has armor
    public static final double ENEMY1_SHIELD = 2;    // damage points the shield absorbs
    public static final double ENEMY2_ARMOR = 0.5;   // share of every hit the armor absorbs

    // new enemy types
    public static final double ENEMY3_HP = 2;
    public static final double ENEMY4_SHIELD = 1;
    public static final double ENEMY5_ARMOR = 0.5;
    public static final double ENEMY5_SHIELD = 1;
    public static final double BOSS_HP = 6;
    public static final double BOSS_ARMOR = 0.5;
    public static final double BOSS_SHIELD = 2;
    public static final int SINE_AMPLITUDE = 80;         // wave height in pixels
    public static final int SINE_PERIOD_TICKS = 80;      // frames for one full wave
    public static final int BOSS_LEVEL_EVERY = 5;        // every n-th level is a boss level
    public static final int BOSS_LEVEL_ESCORT = 2;       // ENEMY0 enemies next to the boss

    // enemy hp bar
    public static final int HP_BAR_WIDTH = 40;
    public static final int HP_BAR_HEIGHT = 6;
    public static final int HP_BAR_OFFSET_Y = 10;   // gap between the bar and the top of the enemy sprite
    public static final GameColor HP_BAR_FILL = GameColor.GREEN;
    public static final GameColor HP_BAR_BACKGROUND = GameColor.RED;
    public static final GameColor SHIELD_BAR_FILL = GameColor.BLUE;
    public static final GameColor SHIELD_BAR_BACKGROUND = GameColor.DARK_GRAY;

    // notification in the top right corner
    public static final int NOTIFICATION_TICKS = 180;   // game updates, about 3 s at 60 fps

    // game info
    public static final int PANEL_POSITION_X = 10;
    public static final int PANEL_POSITION_Y = 10;
    public static final int PANEL_WIDTH = 300;
    public static final int PANEL_LINE_HEIGHT = 20;
    public static final int PANEL_PADDING = 10;
    public static final GameColor PANEL_BACKGROUND = GameColor.LIGHT_GRAY;
}
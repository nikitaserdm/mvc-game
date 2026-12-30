package cz.cvut.fit.niadp.mvcgame.level;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;

import java.util.ArrayList;
import java.util.List;

public class LevelBuilder implements ILevelBuilder {
    private int number;
    private Difficulty difficulty;
    private int cannonX;
    private int cannonY;
    private Integer ammo;                       // null = use the default
    private final List<EnemySpawn> placed = new ArrayList<>();
    private final List<EnemyType> autoPlaced = new ArrayList<>();

    public LevelBuilder() {
        reset();
    }

    @Override
    public ILevelBuilder reset() {
        number = 1;
        difficulty = Difficulty.NORMAL;
        cannonX = MvcGameConfig.CANNON_POS_X;
        cannonY = MvcGameConfig.CANNON_POS_Y;
        ammo = null;
        placed.clear();
        autoPlaced.clear();
        return this;
    }

    @Override
    public ILevelBuilder setNumber(int number) {
        this.number = number;
        return this;
    }

    @Override
    public ILevelBuilder setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
        return this;
    }

    @Override
    public ILevelBuilder setCannonPosition(int x, int y) {
        this.cannonX = x;
        this.cannonY = y;
        return this;
    }

    @Override
    public ILevelBuilder addEnemy(EnemyType type, int x, int y) {
        placed.add(new EnemySpawn(type, x, y));
        return this;
    }

    @Override
    public ILevelBuilder addEnemies(EnemyType type, int count) {
        for (int i = 0; i < count; i++) {
            autoPlaced.add(type);
        }
        return this;
    }

    @Override
    public ILevelBuilder setAmmo(int ammo) {
        this.ammo = ammo;
        return this;
    }

    @Override
    public Level build() {
        List<EnemySpawn> enemies = new ArrayList<>(placed);
        enemies.addAll(placeInColumns());
        int levelAmmo = ammo != null ? ammo : enemies.size() * MvcGameConfig.AMMO_PER_ENEMY;
        Level level = new Level(number, cannonX, cannonY, levelAmmo, difficulty, enemies);
        reset();
        return level;
    }

    // fills columns from the right, each column has evenly spaced rows
    private List<EnemySpawn> placeInColumns() {
        int rows = MvcGameConfig.LEVEL_COLUMN_ROWS;
        int total = autoPlaced.size();
        List<EnemySpawn> result = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            int column = i / rows;
            int row = i % rows;
            int rowsInColumn = Math.min(rows, total - column * rows);
            int height = MvcGameConfig.LEVEL_ENEMY_MAX_Y - MvcGameConfig.LEVEL_ENEMY_MIN_Y;
            int y = MvcGameConfig.LEVEL_ENEMY_MIN_Y + (row + 1) * height / (rowsInColumn + 1);
            int x = MvcGameConfig.LEVEL_COLUMN_X - column * MvcGameConfig.LEVEL_COLUMN_GAP;
            result.add(new EnemySpawn(autoPlaced.get(i), x, y));
        }
        return result;
    }
}

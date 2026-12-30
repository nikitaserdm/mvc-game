package cz.cvut.fit.niadp.mvcgame.level;

import cz.cvut.fit.niadp.mvcgame.model.Position;

import java.util.List;

// Product of the builder: an immutable description of a level, it creates nothing itself
public class Level {
    private final int number;
    private final int cannonX;
    private final int cannonY;
    private final int ammo;
    private final Difficulty difficulty;
    private final List<EnemySpawn> enemies;

    // only the builder and its decorators create levels
    Level(int number, int cannonX, int cannonY, int ammo, Difficulty difficulty, List<EnemySpawn> enemies) {
        this.number = number;
        this.cannonX = cannonX;
        this.cannonY = cannonY;
        this.ammo = ammo;
        this.difficulty = difficulty;
        this.enemies = List.copyOf(enemies);
    }

    // the same level with other ammo (a level never changes)
    Level withAmmo(int newAmmo) {
        return new Level(number, cannonX, cannonY, newAmmo, difficulty, enemies);
    }

    public int getNumber() { return number; }
    public Difficulty getDifficulty() { return difficulty; }
    // the normal difficulty is not worth saying
    public String getName() {
        return difficulty == Difficulty.NORMAL ? "Level " + number : "Level " + number + " - " + difficulty.getLabel();
    }
    // a new object each time, so nobody can change the level through it
    public Position getCannonPosition() { return new Position(cannonX, cannonY); }
    public int getAmmo() { return ammo; }
    public List<EnemySpawn> getEnemies() { return enemies; }
}

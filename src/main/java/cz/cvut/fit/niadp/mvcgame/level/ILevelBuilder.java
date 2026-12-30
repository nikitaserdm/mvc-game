package cz.cvut.fit.niadp.mvcgame.level;

import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;

public interface ILevelBuilder {
    ILevelBuilder reset();
    ILevelBuilder setNumber(int number);
    ILevelBuilder setDifficulty(Difficulty difficulty);
    ILevelBuilder setCannonPosition(int x, int y);
    // enemy at an exact place
    ILevelBuilder addEnemy(EnemyType type, int x, int y);
    // enemies placed automatically in columns when the level is built
    ILevelBuilder addEnemies(EnemyType type, int count);
    // optional, the default is enemies * AMMO_PER_ENEMY
    ILevelBuilder setAmmo(int ammo);
    // returns the level and resets the builder
    Level build();
}

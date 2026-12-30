package cz.cvut.fit.niadp.mvcgame.level;

import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;

// Decorator: wraps another builder and forwards every call; a subclass changes only what it needs.
// The steps return this (the decorator), so a call chain stays decorated.
public abstract class LevelBuilderDecorator implements ILevelBuilder {
    protected final ILevelBuilder inner;

    protected LevelBuilderDecorator(ILevelBuilder inner) {
        this.inner = inner;
    }

    @Override
    public ILevelBuilder reset() {
        inner.reset();
        return this;
    }

    @Override
    public ILevelBuilder setNumber(int number) {
        inner.setNumber(number);
        return this;
    }

    @Override
    public ILevelBuilder setDifficulty(Difficulty difficulty) {
        inner.setDifficulty(difficulty);
        return this;
    }

    @Override
    public ILevelBuilder setCannonPosition(int x, int y) {
        inner.setCannonPosition(x, y);
        return this;
    }

    @Override
    public ILevelBuilder addEnemy(EnemyType type, int x, int y) {
        inner.addEnemy(type, x, y);
        return this;
    }

    @Override
    public ILevelBuilder addEnemies(EnemyType type, int count) {
        inner.addEnemies(type, count);
        return this;
    }

    @Override
    public ILevelBuilder setAmmo(int ammo) {
        inner.setAmmo(ammo);
        return this;
    }

    @Override
    public Level build() {
        return inner.build();
    }
}

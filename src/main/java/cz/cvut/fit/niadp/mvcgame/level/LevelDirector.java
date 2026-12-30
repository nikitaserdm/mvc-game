package cz.cvut.fit.niadp.mvcgame.level;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;

// Director: knows the recipe of level N, the builder does the assembling
public class LevelDirector {
    // the cannon starts higher or lower, so levels do not all begin the same way
    private static final int[] CANNON_Y_OFFSETS = {0, -100, 100, -50, 50};

    private final ILevelBuilder builder;

    public LevelDirector(ILevelBuilder builder) {
        this.builder = builder;
    }

    // any level number works, the recipe only grows up to LEVEL_MAX_ENEMIES
    public Level buildLevel(int number, Difficulty difficulty) {
        ILevelBuilder decorated = decorate(number, difficulty);
        decorated.reset()
                .setNumber(number)
                .setDifficulty(difficulty)
                .setCannonPosition(MvcGameConfig.CANNON_POS_X, cannonY(number));
        if (isBossLevel(number)) {
            decorated.addEnemies(EnemyType.BOSS, 1)
                    .addEnemies(EnemyType.ENEMY0, MvcGameConfig.BOSS_LEVEL_ESCORT);
        } else {
            addMixedEnemies(decorated, number);
        }
        return decorated.build();
    }

    private boolean isBossLevel(int number) {
        return number % MvcGameConfig.BOSS_LEVEL_EVERY == 0;
    }

    // each type has a first level, then takes a share of the total, ENEMY0 fills the rest
    private void addMixedEnemies(ILevelBuilder builder, int number) {
        int remaining = Math.min(MvcGameConfig.LEVEL_MAX_ENEMIES, 1 + number);
        int total = remaining;
        EnemyType[] types = {EnemyType.ENEMY1, EnemyType.ENEMY2, EnemyType.ENEMY3, EnemyType.ENEMY4, EnemyType.ENEMY5};
        int[] firstLevel = {2, 3, 2, 4, 6};
        int[] divisor = {3, 3, 4, 5, 5};
        for (int i = 0; i < types.length; i++) {
            if (number < firstLevel[i]) {
                continue;
            }
            int count = Math.min(remaining, Math.max(1, total / divisor[i]));
            builder.addEnemies(types[i], count);
            remaining -= count;
        }
        builder.addEnemies(EnemyType.ENEMY0, remaining);
    }

    // the difficulty is a stack of decorators around the plain builder
    private ILevelBuilder decorate(int number, Difficulty difficulty) {
        ILevelBuilder decorated = builder;
        switch (difficulty) {
            case EASY -> decorated = new AmmoScaleDecorator(decorated, MvcGameConfig.EASY_AMMO_FACTOR);
            case HARD -> decorated = new AmmoScaleDecorator(
                    new MoreEnemiesDecorator(decorated, EnemyType.ENEMY0, MvcGameConfig.HARD_EXTRA_ENEMIES),
                    MvcGameConfig.HARD_AMMO_FACTOR);
            case NORMAL -> { }
        }
        // every few levels the ammo is tight, whatever the difficulty
        if (number % MvcGameConfig.TIGHT_LEVEL_EVERY == 0 && !isBossLevel(number)) {
            decorated = new AmmoScaleDecorator(decorated, MvcGameConfig.TIGHT_LEVEL_AMMO_FACTOR);
        }
        return decorated;
    }

    private int cannonY(int number) {
        int offset = CANNON_Y_OFFSETS[Math.floorMod(number - 1, CANNON_Y_OFFSETS.length)];
        return MvcGameConfig.CANNON_POS_Y + offset;
    }
}

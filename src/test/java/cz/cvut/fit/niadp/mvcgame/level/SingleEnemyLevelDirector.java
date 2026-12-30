package cz.cvut.fit.niadp.mvcgame.level;

import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;

// test director: level 1 is one ENEMY0 and lots of ammo, later levels are empty (so killing it starts nothing new)
public class SingleEnemyLevelDirector extends LevelDirector {
    private final ILevelBuilder builder;

    public SingleEnemyLevelDirector() {
        this(new LevelBuilder());
    }

    private SingleEnemyLevelDirector(ILevelBuilder builder) {
        super(builder);
        this.builder = builder;
    }

    @Override
    public Level buildLevel(int number, Difficulty difficulty) {
        builder.reset().setNumber(number).setAmmo(1000);
        if (number == 1) {
            builder.addEnemy(EnemyType.ENEMY0, 1000, 550);
        }
        return builder.build();
    }
}

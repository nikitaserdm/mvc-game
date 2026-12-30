package cz.cvut.fit.niadp.mvcgame.level;

import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;

// adds extra enemies of one type to whatever level the wrapped builder makes
public class MoreEnemiesDecorator extends LevelBuilderDecorator {
    private final EnemyType type;
    private final int extra;

    public MoreEnemiesDecorator(ILevelBuilder inner, EnemyType type, int extra) {
        super(inner);
        this.type = type;
        this.extra = extra;
    }

    @Override
    public Level build() {
        inner.addEnemies(type, extra);
        return inner.build();
    }
}

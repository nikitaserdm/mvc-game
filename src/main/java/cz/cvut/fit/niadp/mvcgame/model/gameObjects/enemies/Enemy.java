package cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies;

import cz.cvut.fit.niadp.mvcgame.defense.DefenseHandler;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import cz.cvut.fit.niadp.mvcgame.strategy.enemy.IEnemyMovingStrategy;

public class Enemy extends AbstractEnemy {

    public Enemy(Position position, Size size, double hp, EnemyType type, IEnemyMovingStrategy movingStrategy) {
        this(position, size, hp, type, movingStrategy, null);
    }

    public Enemy(Position position, Size size, double hp, EnemyType type, IEnemyMovingStrategy movingStrategy,
                 DefenseHandler defense) {
        super(position, size, hp, type, movingStrategy, defense);
    }

    @Override
    public AbstractEnemy copy() {
        Enemy copy = new Enemy(
                new Position(position.getX(), position.getY()), size, maxHp, getType(), movingStrategy.copy(),
                defense == null ? null : defense.copy());
        copy.restoreHp(getHp());
        return copy;
    }
}

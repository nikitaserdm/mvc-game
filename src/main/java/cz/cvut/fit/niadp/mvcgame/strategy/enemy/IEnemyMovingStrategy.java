package cz.cvut.fit.niadp.mvcgame.strategy.enemy;

import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;

public interface IEnemyMovingStrategy {
    void move(AbstractEnemy enemy);

    // sprites face left, so a strategy that is moving right says so and the sprite is drawn mirrored
    default boolean isFacingRight() {
        return false;
    }

    // an independent strategy in the same state, an enemy copy must not share state with the original
    IEnemyMovingStrategy copy();
}

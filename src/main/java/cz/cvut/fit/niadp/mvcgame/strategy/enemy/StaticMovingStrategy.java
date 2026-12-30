package cz.cvut.fit.niadp.mvcgame.strategy.enemy;

import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;

public class StaticMovingStrategy implements IEnemyMovingStrategy {

    @Override
    public void move(AbstractEnemy enemy) {
    }

    @Override
    public IEnemyMovingStrategy copy() {
        return new StaticMovingStrategy();
    }
}

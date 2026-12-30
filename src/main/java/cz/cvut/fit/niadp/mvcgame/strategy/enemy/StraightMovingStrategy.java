package cz.cvut.fit.niadp.mvcgame.strategy.enemy;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.Vector;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;

public class StraightMovingStrategy implements IEnemyMovingStrategy {
    // -1 = left, 1 = right
    private int direction = -1;

    @Override
    public void move(AbstractEnemy enemy) {
        enemy.move(new Vector(direction * MvcGameConfig.MOVE_STEP, 0));
        // turn around at the screen edges
        int x = enemy.getPosition().getX();
        if (x <= MvcGameConfig.ENEMY_BOND) {
            direction = 1;
        } else if (x + enemy.getSize().width() >= MvcGameConfig.MAX_X - MvcGameConfig.ENEMY_BOND) {
            direction = -1;
        }
    }

    @Override
    public boolean isFacingRight() {
        return direction > 0;
    }

    @Override
    public IEnemyMovingStrategy copy() {
        StraightMovingStrategy copy = new StraightMovingStrategy();
        copy.direction = direction;
        return copy;
    }
}

package cz.cvut.fit.niadp.mvcgame.strategy.enemy;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.Vector;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;

// up and down at a fixed x, bounces at the top and bottom edges
public class VerticalMovingStrategy implements IEnemyMovingStrategy {
    // -1 = up, 1 = down
    private int direction = 1;

    @Override
    public void move(AbstractEnemy enemy) {
        enemy.move(new Vector(0, direction * MvcGameConfig.MOVE_STEP));
        int y = enemy.getPosition().getY();
        if (y <= 0) {
            direction = 1;
        } else if (y + enemy.getSize().height() >= MvcGameConfig.MAX_Y) {
            direction = -1;
        }
    }

    @Override
    public IEnemyMovingStrategy copy() {
        VerticalMovingStrategy copy = new VerticalMovingStrategy();
        copy.direction = direction;
        return copy;
    }
}

package cz.cvut.fit.niadp.mvcgame.strategy.enemy;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.Vector;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;

// bounces off all four screen edges
public class DiagonalMovingStrategy implements IEnemyMovingStrategy {
    // -1 = left / up, 1 = right / down
    private int dirX = -1;
    private int dirY = 1;

    @Override
    public void move(AbstractEnemy enemy) {
        enemy.move(new Vector(dirX * MvcGameConfig.MOVE_STEP, dirY * MvcGameConfig.MOVE_STEP));
        int x = enemy.getPosition().getX();
        int y = enemy.getPosition().getY();
        if (x <= 0) {
            dirX = 1;
        } else if (x + enemy.getSize().width() >= MvcGameConfig.MAX_X) {
            dirX = -1;
        }
        if (y <= 0) {
            dirY = 1;
        } else if (y + enemy.getSize().height() >= MvcGameConfig.MAX_Y) {
            dirY = -1;
        }
    }

    @Override
    public boolean isFacingRight() {
        return dirX > 0;
    }

    @Override
    public IEnemyMovingStrategy copy() {
        DiagonalMovingStrategy copy = new DiagonalMovingStrategy();
        copy.dirX = dirX;
        copy.dirY = dirY;
        return copy;
    }
}

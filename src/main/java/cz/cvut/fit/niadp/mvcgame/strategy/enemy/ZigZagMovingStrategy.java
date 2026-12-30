package cz.cvut.fit.niadp.mvcgame.strategy.enemy;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.Vector;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;

public class ZigZagMovingStrategy implements IEnemyMovingStrategy {
    private static final int HALF_PERIOD_TICKS = 20;

    // stateful: each enemy needs its own instance
    private int tick = 0;
    // -1 = left, 1 = right
    private int direction = -1;

    @Override
    public void move(AbstractEnemy enemy) {
        int dy = (tick++ / HALF_PERIOD_TICKS) % 2 == 0 ? MvcGameConfig.MOVE_STEP : -MvcGameConfig.MOVE_STEP;
        enemy.move(new Vector(direction * MvcGameConfig.MOVE_STEP, dy));
        // turn around at the screen edges, keep the enemy on screen vertically
        int x = enemy.getPosition().getX();
        if (x <= MvcGameConfig.ENEMY_BOND) {
            direction = 1;
        } else if (x + enemy.getSize().width() >= MvcGameConfig.MAX_X - MvcGameConfig.ENEMY_BOND) {
            direction = -1;
        }
        int y = enemy.getPosition().getY();
        int maxY = MvcGameConfig.MAX_Y - enemy.getSize().height();
        if (y < 0 || y > maxY) {
            enemy.move(new Vector(0, y < 0 ? -y : maxY - y));
        }
    }

    // keeps the tick and direction, so the copy continues the same zigzag
    @Override
    public boolean isFacingRight() {
        return direction > 0;
    }

    @Override
    public IEnemyMovingStrategy copy() {
        ZigZagMovingStrategy copy = new ZigZagMovingStrategy();
        copy.tick = tick;
        copy.direction = direction;
        return copy;
    }
}

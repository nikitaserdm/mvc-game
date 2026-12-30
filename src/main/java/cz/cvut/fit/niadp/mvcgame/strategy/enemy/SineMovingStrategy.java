package cz.cvut.fit.niadp.mvcgame.strategy.enemy;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.Vector;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;

// left and right along a smooth wave, bounces at the side edges
public class SineMovingStrategy implements IEnemyMovingStrategy {
    // stateful: each enemy needs its own instance
    private int tick = 0;
    // -1 = left, 1 = right
    private int direction = -1;

    @Override
    public void move(AbstractEnemy enemy) {
        // the step is the difference of two wave heights, so the wave does not drift
        int dy = waveY(tick + 1) - waveY(tick);
        tick++;
        enemy.move(new Vector(direction * MvcGameConfig.MOVE_STEP, dy));
        int x = enemy.getPosition().getX();
        if (x <= 0) {
            direction = 1;
        } else if (x + enemy.getSize().width() >= MvcGameConfig.MAX_X) {
            direction = -1;
        }
        // keep the enemy on screen vertically
        int y = enemy.getPosition().getY();
        int maxY = MvcGameConfig.MAX_Y - enemy.getSize().height();
        if (y < 0 || y > maxY) {
            enemy.move(new Vector(0, y < 0 ? -y : maxY - y));
        }
    }

    private int waveY(int t) {
        return (int) Math.round(MvcGameConfig.SINE_AMPLITUDE * Math.sin(2 * Math.PI * t / MvcGameConfig.SINE_PERIOD_TICKS));
    }

    @Override
    public boolean isFacingRight() {
        return direction > 0;
    }

    @Override
    public IEnemyMovingStrategy copy() {
        SineMovingStrategy copy = new SineMovingStrategy();
        copy.tick = tick;
        copy.direction = direction;
        return copy;
    }
}

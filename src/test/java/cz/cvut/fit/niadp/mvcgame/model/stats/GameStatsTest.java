package cz.cvut.fit.niadp.mvcgame.model.stats;

import cz.cvut.fit.niadp.mvcgame.strategy.missile.RealMovingStrategy;
import org.junit.Assert;
import org.junit.Test;

public class GameStatsTest {
    private final GameStats stats = new GameStats();

    @Test
    public void startsAtZero() {
        Assert.assertEquals(0, stats.getScore());
        Assert.assertEquals(0, stats.getShotsFired());
        Assert.assertEquals(0, stats.getHits());
    }

    @Test
    public void countsShotsHitsAndKills() {
        stats.onMissileFired();
        stats.onMissileFired();
        stats.onEnemyHit();
        stats.onEnemyKilled();

        Assert.assertEquals(2, stats.getShotsFired());
        Assert.assertEquals(1, stats.getHits());
        Assert.assertEquals(1, stats.getScore());
    }

    @Test
    public void accuracyIsZeroWithoutShots() {
        Assert.assertEquals(0, stats.getAccuracy(), 0.0001);
    }

    @Test
    public void accuracyIsHitsPerShot() {
        stats.onMissileFired();
        stats.onMissileFired();
        stats.onMissileFired();
        stats.onMissileFired();
        stats.onEnemyHit();

        Assert.assertEquals(0.25, stats.getAccuracy(), 0.0001);
    }

    @Test
    public void remembersMovingStrategyName() {
        stats.onMovingStrategyChanged(new RealMovingStrategy());

        Assert.assertEquals("Real", stats.getMovingStrategyName());
    }
}

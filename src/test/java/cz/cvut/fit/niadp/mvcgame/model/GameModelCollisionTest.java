package cz.cvut.fit.niadp.mvcgame.model;

import cz.cvut.fit.niadp.mvcgame.collision.ICollisionDetector;
import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.level.SingleEnemyLevelDirector;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.GameObject;
import cz.cvut.fit.niadp.mvcgame.observer.IGameEventListener;
import cz.cvut.fit.niadp.mvcgame.sprite.DummySpriteSizeProvider;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.SimpleMovingStrategy;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Assert;
import org.junit.Test;

public class GameModelCollisionTest {

    @Mocked
    private ICollisionDetector detector;
    @Mocked
    private IGameEventListener listener;

    private GameModel createModel() {
        return new GameModel(new SimpleMovingStrategy(), detector, new DummySpriteSizeProvider(new Size(1, 1)),
                new SingleEnemyLevelDirector());
    }

    @Test
    public void hitRemovesMissileAndDamagesEnemy() {
        new Expectations() {{
            detector.collides((GameObject) any, (GameObject) any);
            result = true;
        }};
        GameModel model = createModel();
        AbstractEnemy enemy = model.getEnemies().iterator().next();
        double hpBefore = enemy.getHp();
        model.cannonShoot();
        Assert.assertEquals(1, model.getMissiles().size());

        model.update();

        Assert.assertEquals(0, model.getMissiles().size());
        Assert.assertEquals(hpBefore + MvcGameConfig.MISSILE_DAMAGE, enemy.getHp(), 0.0001);
    }

    @Test
    public void enemyWithNoHpLeftIsRemoved() {
        new Expectations() {{
            detector.collides((GameObject) any, (GameObject) any);
            result = true;
        }};
        GameModel model = createModel();
        AbstractEnemy enemy = model.getEnemies().iterator().next();
        // enough missiles to take all of the enemy's hp
        int missilesNeeded = (int) Math.ceil(enemy.getMaxHp() / -MvcGameConfig.MISSILE_DAMAGE);
        for (int i = 0; i < missilesNeeded; i++) {
            model.cannonShoot();
        }

        model.update();

        Assert.assertTrue(model.getEnemies().isEmpty());
    }

    @Test
    public void missWithoutCollisionChangesNothing() {
        new Expectations() {{
            detector.collides((GameObject) any, (GameObject) any);
            result = false;
        }};
        GameModel model = createModel();
        AbstractEnemy enemy = model.getEnemies().iterator().next();
        double hpBefore = enemy.getHp();
        model.cannonShoot();

        model.update();

        Assert.assertEquals(1, model.getMissiles().size());
        Assert.assertEquals(hpBefore, enemy.getHp(), 0.0001);
        Assert.assertEquals(1, model.getEnemies().size());
    }

    @Test
    public void noMissilesMeansNoCollisionChecks() {
        GameModel model = createModel();

        model.update();

        new Verifications() {{
            detector.collides((GameObject) any, (GameObject) any);
            times = 0;
        }};
    }

    @Test
    public void shootingFiresMissileFiredEvent() {
        GameModel model = createModel();
        model.registerEventListener(listener);

        model.cannonShoot();

        new Verifications() {{
            listener.onMissileFired();
            times = 1;
        }};
    }

    @Test
    public void hitFiresHitEventButNoKillWhileEnemyLives() {
        new Expectations() {{
            detector.collides((GameObject) any, (GameObject) any);
            result = true;
        }};
        GameModel model = createModel();
        model.registerEventListener(listener);
        model.cannonShoot();

        model.update();

        new Verifications() {{
            listener.onEnemyHit();
            times = 1;
            listener.onEnemyKilled();
            times = 0;
        }};
    }

    @Test
    public void killingHitFiresKilledEventOnlyOnce() {
        new Expectations() {{
            detector.collides((GameObject) any, (GameObject) any);
            result = true;
        }};
        GameModel model = createModel();
        AbstractEnemy enemy = model.getEnemies().iterator().next();
        model.registerEventListener(listener);
        // more missiles than the enemy has hp, all hit in the same frame
        int missileCount = (int) Math.ceil(enemy.getMaxHp() / -MvcGameConfig.MISSILE_DAMAGE) + 2;
        for (int i = 0; i < missileCount; i++) {
            model.cannonShoot();
        }

        model.update();

        new Verifications() {{
            listener.onEnemyKilled();
            times = 1;
        }};
    }

    @Test
    public void missFiresNoHitEvent() {
        new Expectations() {{
            detector.collides((GameObject) any, (GameObject) any);
            result = false;
        }};
        GameModel model = createModel();
        model.registerEventListener(listener);
        model.cannonShoot();

        model.update();

        new Verifications() {{
            listener.onEnemyHit();
            times = 0;
        }};
    }
}

package cz.cvut.fit.niadp.mvcgame.model;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractMissile;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects.Explosion;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects.ExplosionType;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

public class ExplosionTest {

    private List<Explosion> explosions(GameModel model) {
        return model.getGameObjects().stream()
                .filter(Explosion.class::isInstance)
                .map(Explosion.class::cast)
                .toList();
    }

    private AbstractEnemy enemy(GameModel model) {
        return model.getEnemies().iterator().next();
    }

    // puts every missile one step before the enemy (the test model uses the Simple strategy, it moves right)
    // and runs one update, so the missiles arrive on the enemy and the collision happens
    private void hitEnemy(GameModel model) {
        Position enemyPosition = enemy(model).getPosition();
        for (AbstractMissile missile : model.getMissiles()) {
            missile.getPosition().setX(enemyPosition.getX() - MvcGameConfig.MOVE_STEP);
            missile.getPosition().setY(enemyPosition.getY());
        }
        model.update();
    }

    @Test
    public void noEffectAtTheStart() {
        Assert.assertTrue(explosions(new GameModel()).isEmpty());
    }

    @Test
    public void nonLethalHitShowsSmallMarkAtTheImpact() {
        GameModel model = new GameModel();
        model.cannonShoot();
        Position enemyPosition = enemy(model).getPosition();

        hitEnemy(model);

        Assert.assertTrue(enemy(model).isAlive());
        Assert.assertEquals(1, explosions(model).size());
        Explosion hit = explosions(model).get(0);
        Assert.assertEquals(ExplosionType.HIT, hit.getType());
        // centred on the impact point; sprites are 1x1 in tests, so the centre is the position
        // and the effect has the size the sprite provider gives
        Assert.assertEquals(enemyPosition.getX(), hit.getPosition().getX());
        Assert.assertEquals(enemyPosition.getY(), hit.getPosition().getY());
        Assert.assertEquals(1, hit.getSize().width());
    }

    @Test
    public void killingHitShowsExplosionOnTheEnemy() {
        GameModel model = new GameModel();
        Position enemyPosition = enemy(model).getPosition();
        enemy(model).changeHp(-(enemy(model).getHp() - 1));   // one hit left
        model.cannonShoot();

        hitEnemy(model);

        Assert.assertEquals(1, explosions(model).size());
        Explosion explosion = explosions(model).get(0);
        Assert.assertEquals(ExplosionType.KILL, explosion.getType());
        Assert.assertEquals(enemyPosition.getX(), explosion.getPosition().getX());
        Assert.assertEquals(enemyPosition.getY(), explosion.getPosition().getY());
    }

    @Test
    public void secondMissileOnAnAlreadyDeadEnemyAddsNoEffect() {
        GameModel model = new GameModel();
        enemy(model).changeHp(-(enemy(model).getHp() - 1));   // one hit left
        model.cannonShoot();
        model.cannonShoot();
        Assert.assertEquals(2, model.getMissiles().size());

        hitEnemy(model);

        // only the killing hit shows an explosion
        Assert.assertEquals(1, explosions(model).size());
        Assert.assertEquals(ExplosionType.KILL, explosions(model).get(0).getType());
    }

    @Test
    public void missWithoutHitShowsNothing() {
        GameModel model = new GameModel();
        model.cannonShoot();
        model.update();

        Assert.assertTrue(explosions(model).isEmpty());
    }

    @Test
    public void effectsExpireAfterTheirOwnLifetime() {
        Assert.assertTrue(ExplosionType.HIT.getLifetimeMs() < ExplosionType.KILL.getLifetimeMs());

        GameModel model = new GameModel();
        model.cannonShoot();
        hitEnemy(model);
        Explosion hit = explosions(model).get(0);
        Assert.assertFalse(hit.isExpired());

        hit.setAge(ExplosionType.HIT.getLifetimeMs() + 1);
        Assert.assertTrue(hit.isExpired());
        model.update();

        Assert.assertTrue(explosions(model).isEmpty());
    }

    @Test
    public void restoringASnapshotClearsEffects() {
        GameModel model = new GameModel();
        Object snapshot = model.createSnapshot();
        model.cannonShoot();
        hitEnemy(model);
        Assert.assertFalse(explosions(model).isEmpty());

        model.restoreSnapshot(snapshot);

        Assert.assertTrue(explosions(model).isEmpty());
    }
}

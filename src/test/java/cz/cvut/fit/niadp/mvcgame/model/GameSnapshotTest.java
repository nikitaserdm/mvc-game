package cz.cvut.fit.niadp.mvcgame.model;

import cz.cvut.fit.niadp.mvcgame.collision.BoxCollisionDetector;
import cz.cvut.fit.niadp.mvcgame.level.SingleEnemyLevelDirector;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractMissile;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractPanel;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.Enemy;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;
import cz.cvut.fit.niadp.mvcgame.sprite.DummySpriteSizeProvider;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import cz.cvut.fit.niadp.mvcgame.strategy.enemy.ZigZagMovingStrategy;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.SimpleMovingStrategy;
import org.junit.Assert;
import org.junit.Test;

public class GameSnapshotTest {

    private AbstractEnemy onlyEnemy(GameModel model) {
        return model.getEnemies().iterator().next();
    }

    private AbstractPanel activePanel(GameModel model) {
        return model.getActivePanel();
    }

    @Test
    public void restoreBringsBackKilledEnemyWithItsHp() {
        GameModel model = new GameModel(new SimpleMovingStrategy(), new BoxCollisionDetector(),
                new DummySpriteSizeProvider(new Size(1, 1)), new SingleEnemyLevelDirector());
        double hp = onlyEnemy(model).getHp();
        Object snapshot = model.createSnapshot();

        onlyEnemy(model).changeHp(-hp);
        model.update();   // the dead enemy is removed
        Assert.assertTrue(model.getEnemies().isEmpty());

        model.restoreSnapshot(snapshot);

        Assert.assertEquals(1, model.getEnemies().size());
        Assert.assertEquals(hp, onlyEnemy(model).getHp(), 0.0001);
    }

    @Test
    public void restoreRemovesMissilesFiredAfterSnapshotAndRollsBackStats() {
        GameModel model = new GameModel();
        Object snapshot = model.createSnapshot();

        model.cannonShoot();
        Assert.assertEquals(1, model.getMissiles().size());

        model.restoreSnapshot(snapshot);

        Assert.assertTrue(model.getMissiles().isEmpty());
        Assert.assertTrue(activePanel(model).getLines().contains("Shots fired: 0"));
    }

    @Test
    public void restoreBringsBackMissileAndCannonState() {
        GameModel model = new GameModel();
        model.cannonPowerUp();
        model.cannonShoot();
        Object snapshot = model.createSnapshot();

        model.cannonPowerUp();
        model.aimCannonUp();
        model.getMissiles().clear();
        model.restoreSnapshot(snapshot);

        Assert.assertEquals(1, model.getMissiles().size());
        Assert.assertTrue(activePanel(model).getLines().contains("Power: 11"));
        Assert.assertTrue(activePanel(model).getLines().contains("Angle: 0 deg"));
    }

    @Test
    public void snapshotIsNotChangedByLaterGameChanges() {
        GameModel model = new GameModel();
        double hp = onlyEnemy(model).getHp();
        Object snapshot = model.createSnapshot();

        // the live enemy changes, the saved copy must not
        onlyEnemy(model).changeHp(-1);
        model.restoreSnapshot(snapshot);
        Assert.assertEquals(hp, onlyEnemy(model).getHp(), 0.0001);

        // restoring twice works, because the snapshot is copied on restore too
        onlyEnemy(model).changeHp(-1);
        model.restoreSnapshot(snapshot);
        Assert.assertEquals(hp, onlyEnemy(model).getHp(), 0.0001);
    }

    @Test
    public void restoredMissileKeepsItsAge() throws InterruptedException {
        GameModel model = new GameModel();
        model.cannonShoot();
        model.getMissiles().iterator().next().setAge(1000);
        Object snapshot = model.createSnapshot();

        Thread.sleep(150);
        model.restoreSnapshot(snapshot);

        long age = model.getMissiles().iterator().next().getAge();
        Assert.assertTrue("age was " + age, age >= 1000 && age < 1100);
    }

    @Test
    public void zigZagCopyContinuesTheSamePath() {
        AbstractEnemy original = new Enemy(new Position(500, 300), new Size(1, 1), 1, EnemyType.ENEMY1, new ZigZagMovingStrategy());
        for (int i = 0; i < 25; i++) {
            original.move();   // past the first turn
        }

        AbstractEnemy copy = original.copy();
        for (int i = 0; i < 30; i++) {
            original.move();
            copy.move();
        }

        Assert.assertEquals(original.getPosition().getX(), copy.getPosition().getX());
        Assert.assertEquals(original.getPosition().getY(), copy.getPosition().getY());
    }

    @Test
    public void missileCopyIsIndependent() {
        GameModel model = new GameModel();
        model.cannonShoot();
        AbstractMissile original = model.getMissiles().iterator().next();
        original.move();

        AbstractMissile copy = original.copy();
        original.move();

        Assert.assertEquals(1, copy.getTrail().size());
        Assert.assertEquals(2, original.getTrail().size());
        Assert.assertNotSame(original.getPosition(), copy.getPosition());
    }
}

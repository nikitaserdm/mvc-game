package cz.cvut.fit.niadp.mvcgame.strategy;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.factory.enemies.EnemyFactory;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;
import cz.cvut.fit.niadp.mvcgame.sprite.DummySpriteSizeProvider;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import org.junit.Assert;
import org.junit.Test;

public class EnemyMovingStrategyTest {
    private final EnemyFactory factory = new EnemyFactory(null, new DummySpriteSizeProvider(new Size(50, 50)));

    // enemies never leave the screen, however long they move
    @Test
    public void everyMovingEnemyStaysOnScreen() {
        for (EnemyType type : new EnemyType[]{EnemyType.ENEMY1, EnemyType.ENEMY2, EnemyType.ENEMY3,
                EnemyType.ENEMY4, EnemyType.ENEMY5, EnemyType.BOSS}) {
            AbstractEnemy enemy = factory.createEnemy(type, new Position(600, 300));
            for (int i = 0; i < 5000; i++) {
                enemy.move();
                Assert.assertTrue(type + " left the screen at step " + i, enemy.isInBonds());
                Assert.assertTrue(type + " too far right", enemy.getPosition().getX() + 50 <= MvcGameConfig.MAX_X + MvcGameConfig.MOVE_STEP);
            }
        }
    }

    @Test
    public void straightEnemyTurnsBackAtTheEdge() {
        AbstractEnemy enemy = factory.createEnemy(EnemyType.ENEMY3, new Position(10, 300));
        enemy.move();
        enemy.move();

        int x = enemy.getPosition().getX();
        enemy.move();
        Assert.assertTrue(enemy.getPosition().getX() > x);
    }

    @Test
    public void verticalEnemyKeepsItsX() {
        AbstractEnemy enemy = factory.createEnemy(EnemyType.ENEMY4, new Position(700, 300));
        for (int i = 0; i < 500; i++) {
            enemy.move();
        }
        Assert.assertEquals(700, enemy.getPosition().getX());
    }

    @Test
    public void enemyFacesTheWayItMoves() {
        AbstractEnemy enemy = factory.createEnemy(EnemyType.ENEMY3, new Position(300, 300));
        enemy.move();
        Assert.assertFalse(enemy.isFacingRight());

        // it walks left until it turns at the edge
        for (int i = 0; i < 1000 && !enemy.isFacingRight(); i++) {
            enemy.move();
        }
        Assert.assertTrue(enemy.isFacingRight());
        // a copy keeps the direction
        Assert.assertTrue(enemy.copy().isFacingRight());
    }

    @Test
    public void verticalEnemyKeepsItsFacing() {
        AbstractEnemy enemy = factory.createEnemy(EnemyType.ENEMY4, new Position(700, 300));
        for (int i = 0; i < 100; i++) {
            enemy.move();
        }
        Assert.assertFalse(enemy.isFacingRight());
    }
}

package cz.cvut.fit.niadp.mvcgame.model;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.factory.enemies.EnemyFactory;
import cz.cvut.fit.niadp.mvcgame.factory.enemies.IEnemyFactory;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;
import cz.cvut.fit.niadp.mvcgame.sprite.DummySpriteSizeProvider;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class EnemyDefenseTest {
    private static final double DELTA = 0.0001;
    private IEnemyFactory factory;

    @Before
    public void setUp() {
        factory = new EnemyFactory(null, new DummySpriteSizeProvider(new Size(1, 1)));
    }

    private AbstractEnemy create(EnemyType type) {
        return factory.createEnemy(type, new Position(500, 300));
    }

    @Test
    public void plainEnemyTakesFullDamage() {
        AbstractEnemy enemy = create(EnemyType.ENEMY0);

        enemy.takeHit(1);

        Assert.assertEquals(enemy.getMaxHp() - 1, enemy.getHp(), DELTA);
        Assert.assertEquals(0, enemy.getMaxShield(), DELTA);
    }

    @Test
    public void shieldedEnemyLosesNoHpUntilTheShieldIsGone() {
        AbstractEnemy enemy = create(EnemyType.ENEMY1);
        double shield = MvcGameConfig.ENEMY1_SHIELD;
        Assert.assertEquals(shield, enemy.getShield(), DELTA);

        enemy.takeHit(shield);
        Assert.assertEquals(enemy.getMaxHp(), enemy.getHp(), DELTA);
        Assert.assertEquals(0, enemy.getShield(), DELTA);

        enemy.takeHit(1);
        Assert.assertEquals(enemy.getMaxHp() - 1, enemy.getHp(), DELTA);
    }

    @Test
    public void armoredEnemyTakesLessDamage() {
        AbstractEnemy enemy = create(EnemyType.ENEMY2);

        enemy.takeHit(1);

        Assert.assertEquals(enemy.getMaxHp() - (1 - MvcGameConfig.ENEMY2_ARMOR), enemy.getHp(), DELTA);
    }

    @Test
    public void onlyTheArmoredTypeShowsAnArmorIcon() {
        Assert.assertFalse(create(EnemyType.ENEMY0).hasArmor());
        Assert.assertFalse(create(EnemyType.ENEMY1).hasArmor());
        Assert.assertTrue(create(EnemyType.ENEMY2).hasArmor());
        Assert.assertTrue(create(EnemyType.ENEMY2).copy().hasArmor());
    }

    @Test
    public void everyEnemyHasItsOwnShield() {
        AbstractEnemy first = create(EnemyType.ENEMY1);
        AbstractEnemy second = create(EnemyType.ENEMY1);

        first.takeHit(1);

        Assert.assertEquals(MvcGameConfig.ENEMY1_SHIELD - 1, first.getShield(), DELTA);
        Assert.assertEquals(MvcGameConfig.ENEMY1_SHIELD, second.getShield(), DELTA);
    }

    @Test
    public void copyKeepsTheUsedUpShield() {
        AbstractEnemy enemy = create(EnemyType.ENEMY1);
        enemy.takeHit(1);

        AbstractEnemy copy = enemy.copy();
        copy.takeHit(1);

        Assert.assertEquals(MvcGameConfig.ENEMY1_SHIELD - 1, enemy.getShield(), DELTA);
        Assert.assertEquals(MvcGameConfig.ENEMY1_SHIELD - 2, copy.getShield(), DELTA);
    }

    @Test
    public void shieldedEnemySurvivesMoreMissilesThanItsHpAlone() {
        AbstractEnemy enemy = create(EnemyType.ENEMY1);
        int hits = 0;

        while (enemy.isAlive()) {
            enemy.takeHit(-MvcGameConfig.MISSILE_DAMAGE);
            hits++;
        }

        Assert.assertEquals(MvcGameConfig.ENEMY1_SHIELD + enemy.getMaxHp(), hits, DELTA);
    }

    @Test
    public void unarmoredEnemy3TakesFullDamage() {
        AbstractEnemy enemy = create(EnemyType.ENEMY3);

        enemy.takeHit(1);

        Assert.assertEquals(enemy.getMaxHp() - 1, enemy.getHp(), DELTA);
    }

    @Test
    public void bossArmorHitsFirstThenTheShield() {
        AbstractEnemy boss = create(EnemyType.BOSS);

        boss.takeHit(1);

        // armor lets half through, the shield takes it, the hp stays
        Assert.assertEquals(boss.getMaxHp(), boss.getHp(), DELTA);
        Assert.assertEquals(MvcGameConfig.BOSS_SHIELD - (1 - MvcGameConfig.BOSS_ARMOR), boss.getShield(), DELTA);
    }
}

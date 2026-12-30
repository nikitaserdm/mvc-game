package cz.cvut.fit.niadp.mvcgame.level;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;
import org.junit.Assert;
import org.junit.Test;

public class LevelBuilderTest {

    @Test
    public void builtLevelHasWhatWasAdded() {
        Level level = new LevelBuilder()
                .setNumber(4)
                .setCannonPosition(100, 200)
                .addEnemy(EnemyType.ENEMY1, 900, 300)
                .build();

        Assert.assertEquals(4, level.getNumber());
        Assert.assertEquals("Level 4", level.getName());
        Assert.assertEquals(100, level.getCannonPosition().getX());
        Assert.assertEquals(200, level.getCannonPosition().getY());
        Assert.assertEquals(1, level.getEnemies().size());
        Assert.assertEquals(new EnemySpawn(EnemyType.ENEMY1, 900, 300), level.getEnemies().get(0));
    }

    @Test
    public void defaultAmmoIsEnemiesTimesAmmoPerEnemy() {
        Level level = new LevelBuilder().addEnemies(EnemyType.ENEMY0, 3).build();

        Assert.assertEquals(3 * MvcGameConfig.AMMO_PER_ENEMY, level.getAmmo());
    }

    @Test
    public void explicitAmmoOverridesDefault() {
        Level level = new LevelBuilder().addEnemies(EnemyType.ENEMY0, 3).setAmmo(7).build();

        Assert.assertEquals(7, level.getAmmo());
    }

    @Test
    public void autoPlacedEnemiesStayInsidePlayfieldAndDoNotOverlap() {
        Level level = new LevelBuilder().addEnemies(EnemyType.ENEMY0, 8).build();

        Assert.assertEquals(8, level.getEnemies().size());
        Assert.assertEquals(8, level.getEnemies().stream().map(e -> e.x() + "," + e.y()).distinct().count());
        for (EnemySpawn spawn : level.getEnemies()) {
            Assert.assertTrue(spawn.toPosition().isInBounds());
        }
    }

    @Test
    public void buildResetsTheBuilder() {
        LevelBuilder builder = new LevelBuilder();
        builder.setNumber(5).addEnemies(EnemyType.ENEMY2, 2).build();

        Level second = builder.build();

        Assert.assertEquals(1, second.getNumber());
        Assert.assertTrue(second.getEnemies().isEmpty());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void levelEnemyListCannotBeChanged() {
        Level level = new LevelBuilder().addEnemies(EnemyType.ENEMY0, 1).build();

        level.getEnemies().clear();
    }
}

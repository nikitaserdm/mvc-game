package cz.cvut.fit.niadp.mvcgame.level;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class LevelDirectorTest {
    private LevelDirector director;

    @Before
    public void setUp() {
        director = new LevelDirector(new LevelBuilder());
    }

    private Level normal(int number) {
        return director.buildLevel(number, Difficulty.NORMAL);
    }

    private long count(Level level, EnemyType type) {
        return level.getEnemies().stream().filter(e -> e.type() == type).count();
    }

    @Test
    public void levelOneIsTwoBasicEnemies() {
        Level level = normal(1);

        Assert.assertEquals("Level 1", level.getName());
        Assert.assertEquals(2, level.getEnemies().size());
        Assert.assertEquals(2, count(level, EnemyType.ENEMY0));
        Assert.assertEquals(2 * MvcGameConfig.AMMO_PER_ENEMY, level.getAmmo());
    }

    @Test
    public void newEnemyTypesAppearInLaterLevels() {
        Assert.assertEquals(0, count(normal(1), EnemyType.ENEMY1));
        Assert.assertTrue(count(normal(2), EnemyType.ENEMY1) > 0);
        Assert.assertEquals(0, count(normal(2), EnemyType.ENEMY2));
        Assert.assertTrue(count(normal(3), EnemyType.ENEMY2) > 0);
    }

    @Test
    public void endlessLevelsAreCappedAndStayInsidePlayfield() {
        for (Difficulty difficulty : Difficulty.values()) {
            for (int n = 1; n <= 200; n++) {
                Level level = director.buildLevel(n, difficulty);

                Assert.assertTrue(level.getEnemies().size() <= MvcGameConfig.LEVEL_MAX_ENEMIES + MvcGameConfig.HARD_EXTRA_ENEMIES);
                Assert.assertTrue(level.getCannonPosition().isInBounds());
                level.getEnemies().forEach(e -> Assert.assertTrue(e.toPosition().isInBounds()));
            }
        }
    }

    @Test
    public void tightLevelHasLessAmmo() {
        Level before = normal(MvcGameConfig.TIGHT_LEVEL_EVERY - 1);
        Level tight = normal(MvcGameConfig.TIGHT_LEVEL_EVERY);

        Assert.assertEquals(before.getEnemies().size() + 1, tight.getEnemies().size());
        long expected = Math.round(tight.getEnemies().size() * MvcGameConfig.AMMO_PER_ENEMY * MvcGameConfig.TIGHT_LEVEL_AMMO_FACTOR);
        Assert.assertEquals(expected, tight.getAmmo());
    }

    @Test
    public void sameNumberAndDifficultyGiveSameLevel() {
        Level a = director.buildLevel(7, Difficulty.HARD);
        Level b = director.buildLevel(7, Difficulty.HARD);

        Assert.assertEquals(a.getEnemies(), b.getEnemies());
        Assert.assertEquals(a.getAmmo(), b.getAmmo());
        Assert.assertEquals(a.getCannonPosition().getY(), b.getCannonPosition().getY());
    }

    @Test
    public void cannonStartsInDifferentPlacesAcrossLevels() {
        Assert.assertNotEquals(
                normal(1).getCannonPosition().getY(),
                normal(2).getCannonPosition().getY());
    }

    @Test
    public void easyLevelHasMoreAmmoButTheSameEnemies() {
        Level normal = normal(3);
        Level easy = director.buildLevel(3, Difficulty.EASY);

        Assert.assertEquals(normal.getEnemies(), easy.getEnemies());
        Assert.assertEquals(Math.round(normal.getAmmo() * MvcGameConfig.EASY_AMMO_FACTOR), easy.getAmmo());
        Assert.assertEquals("Level 3 - Easy", easy.getName());
    }

    @Test
    public void hardLevelHasMoreEnemiesAndLessAmmoPerEnemy() {
        Level normal = normal(3);
        Level hard = director.buildLevel(3, Difficulty.HARD);

        Assert.assertEquals(normal.getEnemies().size() + MvcGameConfig.HARD_EXTRA_ENEMIES, hard.getEnemies().size());
        long defaultAmmo = (long) hard.getEnemies().size() * MvcGameConfig.AMMO_PER_ENEMY;
        Assert.assertEquals(Math.round(defaultAmmo * MvcGameConfig.HARD_AMMO_FACTOR), hard.getAmmo());
        Assert.assertEquals("Level 3 - Hard", hard.getName());
    }

    @Test
    public void bossLevelHasOneBossAndAnEscort() {
        Level level = normal(MvcGameConfig.BOSS_LEVEL_EVERY);

        Assert.assertEquals(1, count(level, EnemyType.BOSS));
        Assert.assertEquals(MvcGameConfig.BOSS_LEVEL_ESCORT, count(level, EnemyType.ENEMY0));
        Assert.assertEquals(0, count(normal(MvcGameConfig.BOSS_LEVEL_EVERY - 1), EnemyType.BOSS));
    }

    @Test
    public void tightLevelStacksWithTheDifficulty() {
        Level hardTight = director.buildLevel(MvcGameConfig.TIGHT_LEVEL_EVERY, Difficulty.HARD);
        long defaultAmmo = (long) hardTight.getEnemies().size() * MvcGameConfig.AMMO_PER_ENEMY;

        // hard first (x0.8), then tight (x0.6)
        long expected = Math.round(Math.round(defaultAmmo * MvcGameConfig.HARD_AMMO_FACTOR) * MvcGameConfig.TIGHT_LEVEL_AMMO_FACTOR);
        Assert.assertEquals(expected, hardTight.getAmmo());
    }

    @Test
    public void directorCanBeUsedAgainAfterADecoratedLevel() {
        director.buildLevel(3, Difficulty.HARD);

        Level plain = normal(3);

        Assert.assertEquals(Difficulty.NORMAL, plain.getDifficulty());
        Assert.assertEquals(plain.getEnemies().size() * MvcGameConfig.AMMO_PER_ENEMY, plain.getAmmo());
    }
}

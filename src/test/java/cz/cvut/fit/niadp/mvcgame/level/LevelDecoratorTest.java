package cz.cvut.fit.niadp.mvcgame.level;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Assert;
import org.junit.Test;

public class LevelDecoratorTest {

    private ILevelBuilder plainWithThreeEnemies() {
        return new LevelBuilder().setNumber(2).addEnemies(EnemyType.ENEMY0, 3);
    }

    @Test
    public void ammoScaleChangesTheDefaultAmmo() {
        Level level = new AmmoScaleDecorator(plainWithThreeEnemies(), 2).build();

        Assert.assertEquals(3 * MvcGameConfig.AMMO_PER_ENEMY * 2, level.getAmmo());
        // everything else is as the wrapped builder made it
        Assert.assertEquals(3, level.getEnemies().size());
        Assert.assertEquals(2, level.getNumber());
    }

    @Test
    public void ammoScaleAlsoScalesAnExplicitAmmo() {
        Level level = new AmmoScaleDecorator(plainWithThreeEnemies().setAmmo(10), 0.5).build();

        Assert.assertEquals(5, level.getAmmo());
    }

    @Test
    public void moreEnemiesAddsEnemiesOfThatType() {
        Level level = new MoreEnemiesDecorator(plainWithThreeEnemies(), EnemyType.ENEMY2, 2).build();

        Assert.assertEquals(5, level.getEnemies().size());
        Assert.assertEquals(2, level.getEnemies().stream().filter(e -> e.type() == EnemyType.ENEMY2).count());
        // the default ammo follows the enemy count
        Assert.assertEquals(5 * MvcGameConfig.AMMO_PER_ENEMY, level.getAmmo());
    }

    @Test
    public void decoratorsStackAndKeepDecoratingTheCallChain() {
        // the steps are called on the decorator, so a chain written through it still reaches every layer
        ILevelBuilder stacked = new AmmoScaleDecorator(
                new MoreEnemiesDecorator(new LevelBuilder(), EnemyType.ENEMY0, 1), 2);

        Level level = stacked.reset().setNumber(4).addEnemies(EnemyType.ENEMY1, 2).build();

        Assert.assertEquals(4, level.getNumber());
        Assert.assertEquals(3, level.getEnemies().size());
        Assert.assertEquals(3 * MvcGameConfig.AMMO_PER_ENEMY * 2, level.getAmmo());
    }

    @Test
    public void decoratedBuilderIsStillABuilder() {
        ILevelBuilder decorated = new MoreEnemiesDecorator(new LevelBuilder(), EnemyType.ENEMY0, 0);

        Assert.assertSame(decorated, decorated.setNumber(3));
        Assert.assertSame(decorated, decorated.setDifficulty(Difficulty.HARD));
        Assert.assertSame(decorated, decorated.setCannonPosition(1, 2));
        Assert.assertSame(decorated, decorated.addEnemy(EnemyType.ENEMY0, 10, 10));
        Assert.assertSame(decorated, decorated.addEnemies(EnemyType.ENEMY0, 1));
        Assert.assertSame(decorated, decorated.setAmmo(5));
        Assert.assertSame(decorated, decorated.reset());
    }

    @Test
    public void decoratorForwardsTheStepsToTheWrappedBuilder(@Mocked ILevelBuilder wrapped) {
        ILevelBuilder decorated = new AmmoScaleDecorator(wrapped, 2);

        decorated.setNumber(7);
        decorated.setCannonPosition(5, 6);

        new Verifications() {{
            wrapped.setNumber(7); times = 1;
            wrapped.setCannonPosition(5, 6); times = 1;
        }};
    }

    @Test
    public void difficultyIsStoredInTheLevel() {
        Level level = new LevelBuilder().setDifficulty(Difficulty.HARD).build();

        Assert.assertEquals(Difficulty.HARD, level.getDifficulty());
    }

    @Test
    public void resetGoesBackToNormalDifficulty() {
        LevelBuilder builder = new LevelBuilder();
        builder.setDifficulty(Difficulty.EASY).build();

        Assert.assertEquals(Difficulty.NORMAL, builder.build().getDifficulty());
    }
}

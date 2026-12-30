package cz.cvut.fit.niadp.mvcgame.model;

import cz.cvut.fit.niadp.mvcgame.collision.BoxCollisionDetector;
import cz.cvut.fit.niadp.mvcgame.collision.ICollisionDetector;
import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.level.Difficulty;
import cz.cvut.fit.niadp.mvcgame.level.Level;
import cz.cvut.fit.niadp.mvcgame.level.LevelBuilder;
import cz.cvut.fit.niadp.mvcgame.level.LevelDirector;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.GameObject;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;
import cz.cvut.fit.niadp.mvcgame.observer.IGameEventListener;
import cz.cvut.fit.niadp.mvcgame.sprite.DummySpriteSizeProvider;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.SimpleMovingStrategy;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Assert;
import org.junit.Test;

public class GameModelLevelTest {

    private GameModel realModel() {
        return new GameModel();
    }

    private void killAll(GameModel model) {
        model.getEnemies().forEach(e -> e.changeHp(-e.getHp()));
        model.update();
    }

    @Test
    public void poorShootingMakesTheNextLevelEasy() {
        GameModel model = realModel();
        for (int i = 0; i < MvcGameConfig.DIFFICULTY_MIN_SHOTS; i++) {
            model.cannonShoot();   // no update, so nothing is hit
        }

        killAll(model);

        Assert.assertEquals(Difficulty.EASY, model.getCurrentLevel().getDifficulty());
        Assert.assertEquals("Level 2 - Easy", model.getCurrentLevel().getName());
    }

    @Test
    public void goodShootingMakesTheNextLevelHard(@Mocked ICollisionDetector detector) {
        new Expectations() {{
            detector.collides((GameObject) any, (GameObject) any);
            result = true;
        }};
        GameModel model = new GameModel(new SimpleMovingStrategy(), detector,
                new DummySpriteSizeProvider(new Size(1, 1)), new LevelDirector(new LevelBuilder()));
        for (int i = 0; i < MvcGameConfig.DIFFICULTY_MIN_SHOTS; i++) {
            model.cannonShoot();
        }
        model.update();   // every missile hits

        model.startLevel(2);

        Assert.assertEquals(Difficulty.HARD, model.getCurrentLevel().getDifficulty());
    }

    @Test
    public void firstLevelIsNormalBecauseNothingWasShotYet() {
        Assert.assertEquals(Difficulty.NORMAL, realModel().getCurrentLevel().getDifficulty());
    }

    @Test
    public void restartAfterPoorShootingGivesAnEasierLevel() {
        GameModel model = realModel();
        for (int i = 0; i < MvcGameConfig.DIFFICULTY_MIN_SHOTS; i++) {
            model.cannonShoot();
        }

        model.restartLevel();

        Assert.assertEquals(1, model.getCurrentLevel().getNumber());
        Assert.assertEquals(Difficulty.EASY, model.getCurrentLevel().getDifficulty());
    }

    @Test
    public void infoPanelShowsTheDifficultyInTheLevelName() {
        GameModel model = realModel();
        for (int i = 0; i < MvcGameConfig.DIFFICULTY_MIN_SHOTS; i++) {
            model.cannonShoot();
        }
        model.restartLevel();

        Assert.assertEquals("Level 1 - Easy", model.getActivePanel().getLines().get(0));
    }

    @Test
    public void modelStartsWithLevelOne() {
        GameModel model = realModel();

        Assert.assertEquals(1, model.getCurrentLevel().getNumber());
        Assert.assertEquals(model.getCurrentLevel().getEnemies().size(), model.getEnemies().size());
    }

    @Test
    public void levelPlacesCannonAndGivesAmmo() {
        GameModel model = realModel();
        Level level = model.getCurrentLevel();

        Assert.assertEquals(level.getCannonPosition().getX(), model.getCannonPosition().getX());
        Assert.assertEquals(level.getCannonPosition().getY(), model.getCannonPosition().getY());
        // the model only reads the ammo through shooting: spend all of it, the next shot gives nothing
        for (int i = 0; i < level.getAmmo(); i++) {
            model.cannonShoot();
        }
        int missiles = model.getMissiles().size();
        model.cannonShoot();
        Assert.assertEquals(level.getAmmo(), missiles);
        Assert.assertEquals(missiles, model.getMissiles().size());
    }

    @Test
    public void killingAllEnemiesStartsNextLevel() {
        GameModel model = realModel();

        killAll(model);

        Assert.assertEquals(2, model.getCurrentLevel().getNumber());
        Assert.assertEquals(model.getCurrentLevel().getEnemies().size(), model.getEnemies().size());
        Assert.assertTrue(model.getEnemies().stream().allMatch(e -> e.isAlive()));
    }

    @Test
    public void missilesDoNotFlyIntoTheNextLevel() {
        GameModel model = realModel();
        model.cannonShoot();
        Assert.assertFalse(model.getMissiles().isEmpty());

        killAll(model);

        Assert.assertEquals(2, model.getCurrentLevel().getNumber());
        Assert.assertTrue(model.getMissiles().isEmpty());
    }

    @Test
    public void levelsKeepComingForever() {
        GameModel model = realModel();

        for (int i = 0; i < 30; i++) {
            killAll(model);
        }

        Assert.assertEquals(31, model.getCurrentLevel().getNumber());
        Assert.assertFalse(model.getEnemies().isEmpty());
    }

    @Test
    public void enemiesLeavingTheScreenDoNotStartNextLevel() {
        GameModel model = realModel();
        model.getEnemies().forEach(e -> e.getPosition().setX(-5));

        model.update();

        Assert.assertEquals(1, model.getCurrentLevel().getNumber());
        Assert.assertTrue(model.getEnemies().isEmpty());
    }

    @Test
    public void snapshotBringsBackLevelAndAmmo() {
        GameModel model = realModel();
        model.cannonShoot();
        Object snapshot = model.createSnapshot();
        Level levelOne = model.getCurrentLevel();

        killAll(model);
        Assert.assertEquals(2, model.getCurrentLevel().getNumber());
        model.restoreSnapshot(snapshot);

        Assert.assertSame(levelOne, model.getCurrentLevel());
        Assert.assertEquals(levelOne.getEnemies().size(), model.getEnemies().size());
        // one shot was spent before the snapshot: exactly ammo - 1 more shots are possible
        model.getMissiles().clear();
        for (int i = 0; i < levelOne.getAmmo(); i++) {
            model.cannonShoot();
        }
        Assert.assertEquals(levelOne.getAmmo() - 1, model.getMissiles().size());
    }

    @Test
    public void modelAsksDirectorForTheNextLevelNumber(@Mocked LevelDirector mockedDirector) {
        Level one = new LevelBuilder().setNumber(1).addEnemy(EnemyType.ENEMY0, 1000, 500).build();
        Level two = new LevelBuilder().setNumber(2).addEnemy(EnemyType.ENEMY0, 900, 500).build();
        new Expectations() {{
            mockedDirector.buildLevel(1, Difficulty.NORMAL);
            result = one;
            mockedDirector.buildLevel(2, Difficulty.NORMAL);
            result = two;
        }};
        GameModel model = new GameModel(new SimpleMovingStrategy(), new BoxCollisionDetector(),
                new DummySpriteSizeProvider(new Size(1, 1)), mockedDirector);

        killAll(model);

        Assert.assertSame(two, model.getCurrentLevel());
        Assert.assertEquals(900, model.getEnemies().iterator().next().getPosition().getX());
    }

    @Test
    public void startingALevelFiresEvent(@Mocked IGameEventListener listener) {
        GameModel model = realModel();
        model.registerEventListener(listener);

        model.startLevel(4);

        new Verifications() {{
            listener.onLevelStarted(model.getCurrentLevel());
            times = 1;
        }};
    }
}

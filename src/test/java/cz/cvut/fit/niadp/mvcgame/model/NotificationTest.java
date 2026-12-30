package cz.cvut.fit.niadp.mvcgame.model;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.panels.NotificationPanel;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

public class NotificationTest {

    private List<String> notification(GameModel model) {
        return model.getGameObjects().stream()
                .filter(NotificationPanel.class::isInstance)
                .map(NotificationPanel.class::cast)
                .findFirst()
                .orElseThrow()
                .getLines();
    }

    @Test
    public void firstLevelNameIsShownAtTheStart() {
        Assert.assertEquals(List.of("Level 1"), notification(new GameModel()));
    }

    @Test
    public void savingAndLoadingShowMessages() {
        GameModel model = new GameModel();

        Object snapshot = model.createSnapshot();
        Assert.assertEquals(List.of("Game saved"), notification(model));

        model.restoreSnapshot(snapshot);
        Assert.assertEquals(List.of("Game loaded"), notification(model));
    }

    @Test
    public void maxPowerShowsMessage() {
        GameModel model = new GameModel();
        for (int i = 0; i < MvcGameConfig.POWER_MAX - MvcGameConfig.INIT_POWER; i++) {
            model.cannonPowerUp();
        }
        Assert.assertEquals(List.of("Max power reached"), notification(model));
    }

    @Test
    public void minPowerShowsMessage() {
        GameModel model = new GameModel();
        for (int i = 0; i < MvcGameConfig.INIT_POWER - MvcGameConfig.POWER_MIN; i++) {
            model.cannonPowerDown();
        }
        Assert.assertEquals(List.of("Min power reached"), notification(model));
    }

    @Test
    public void killingTheLastEnemyShowsMessageAndNextLevel() {
        GameModel model = new GameModel();
        model.getEnemies().forEach(e -> e.changeHp(-e.getHp()));

        model.update();

        Assert.assertEquals(List.of("All enemies killed", "Level 2"), notification(model));
    }

    @Test
    public void levelNameAloneIsShownWhenNoEnemiesWereKilled() {
        GameModel model = new GameModel();
        model.startLevel(7);

        Assert.assertEquals(List.of("Level 7"), notification(model));
    }

    @Test
    public void clearedMessageDoesNotLeakIntoALaterLevelStart() {
        GameModel model = new GameModel();
        model.getEnemies().forEach(e -> e.changeHp(-e.getHp()));
        model.update();

        model.startLevel(1);

        Assert.assertEquals(List.of("Level 1"), notification(model));
    }

    @Test
    public void enemiesLeavingTheScreenShowGameOverNotKilledMessage() {
        GameModel model = new GameModel();
        model.getEnemies().forEach(e -> e.getPosition().setX(-5));

        model.update();

        Assert.assertTrue(model.getEnemies().isEmpty());
        // they were not killed, so no "All enemies killed"
        Assert.assertEquals(List.of("Game over: enemies escaped", "Press R to restart level"), notification(model));
    }

    @Test
    public void messageDisappearsAfterTheTimeout() {
        GameModel model = new GameModel();
        model.createSnapshot();

        for (int i = 0; i < MvcGameConfig.NOTIFICATION_TICKS - 1; i++) {
            model.update();
        }
        Assert.assertFalse(notification(model).isEmpty());

        model.update();
        Assert.assertTrue(notification(model).isEmpty());
    }

    @Test
    public void newMessageReplacesTheOldOneAndRestartsTheTimer() {
        GameModel model = new GameModel();
        Object snapshot = model.createSnapshot();
        for (int i = 0; i < MvcGameConfig.NOTIFICATION_TICKS - 10; i++) {
            model.update();
        }

        model.restoreSnapshot(snapshot);
        Assert.assertEquals(List.of("Game loaded"), notification(model));

        // the old timer would have run out by now
        for (int i = 0; i < MvcGameConfig.NOTIFICATION_TICKS - 1; i++) {
            model.update();
        }
        Assert.assertEquals(List.of("Game loaded"), notification(model));
    }
}

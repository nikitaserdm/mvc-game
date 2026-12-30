package cz.cvut.fit.niadp.mvcgame.model;

import cz.cvut.fit.niadp.mvcgame.command.RestartLevelCommand;
import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.config.MvcGameKeys;
import cz.cvut.fit.niadp.mvcgame.controller.GameController;
import cz.cvut.fit.niadp.mvcgame.level.Level;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.panels.NotificationPanel;
import cz.cvut.fit.niadp.mvcgame.observer.GameOverReason;
import cz.cvut.fit.niadp.mvcgame.observer.IGameEventListener;
import cz.cvut.fit.niadp.mvcgame.proxy.IGameModel;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class GameOverTest {

    @Mocked
    private IGameModel mockedModel;

    // spends all ammo, then removes the missiles
    private void spendAllAmmo(GameModel model) {
        int ammo = model.getCurrentLevel().getAmmo();
        for (int i = 0; i < ammo; i++) {
            model.cannonShoot();
        }
        model.getMissiles().clear();
    }

    @Test
    public void noAmmoAndNoMissilesIsGameOver() {
        GameModel model = new GameModel();
        spendAllAmmo(model);
        Assert.assertFalse(model.isGameOver());

        model.update();

        Assert.assertTrue(model.isGameOver());
    }

    @Test
    public void flyingMissileKeepsTheGameGoing() {
        GameModel model = new GameModel();
        // all ammo is fired but the missiles are still in the air
        for (int i = 0; i < model.getCurrentLevel().getAmmo(); i++) {
            model.cannonShoot();
        }

        model.update();

        Assert.assertFalse(model.getMissiles().isEmpty());
        Assert.assertFalse(model.isGameOver());
    }

    @Test
    public void shootingAfterGameOverShowsTheGameOverMessageAgain() {
        GameModel model = new GameModel();
        spendAllAmmo(model);
        model.update();
        // the message runs out, then the player tries to shoot
        for (int i = 0; i < MvcGameConfig.NOTIFICATION_TICKS; i++) {
            model.update();
        }
        Assert.assertTrue(notificationLines(model).isEmpty());

        model.cannonShoot();

        Assert.assertEquals(List.of("Game over: out of ammo", "Press R to restart level"), notificationLines(model));
    }

    @Test
    public void lastMissileShowsNoMessageUntilGameOver() {
        GameModel model = new GameModel();
        for (int i = 0; i < model.getCurrentLevel().getAmmo() - 1; i++) {
            model.cannonShoot();
        }
        model.createSnapshot();   // replaces the start message with "Game saved"

        model.cannonShoot();

        Assert.assertEquals(List.of("Game saved"), notificationLines(model));
    }

    @Test
    public void shootingBeforeGameOverShowsNoReminder() {
        GameModel model = new GameModel();
        model.createSnapshot();

        model.cannonShoot();

        Assert.assertEquals(List.of("Game saved"), notificationLines(model));
    }

    private List<String> notificationLines(GameModel model) {
        return model.getGameObjects().stream()
                .filter(NotificationPanel.class::isInstance)
                .map(NotificationPanel.class::cast)
                .findFirst().orElseThrow().getLines();
    }

    @Test
    public void gameOverIsReportedOnlyOnce() {
        GameModel model = new GameModel();
        List<GameOverReason> reasons = new ArrayList<>();
        model.registerEventListener(new IGameEventListener() {
            @Override
            public void onGameOver(GameOverReason reason) { reasons.add(reason); }
        });
        spendAllAmmo(model);

        model.update();
        model.update();
        model.update();

        Assert.assertEquals(List.of(GameOverReason.OUT_OF_AMMO), reasons);
    }

    @Test
    public void escapedEnemiesAreGameOver() {
        GameModel model = new GameModel();
        List<GameOverReason> reasons = new ArrayList<>();
        model.registerEventListener(new IGameEventListener() {
            @Override
            public void onGameOver(GameOverReason reason) { reasons.add(reason); }
        });
        model.getEnemies().forEach(e -> e.getPosition().setX(-5));

        model.update();

        Assert.assertEquals(List.of(GameOverReason.ENEMIES_ESCAPED), reasons);
    }

    @Test
    public void winningTheLevelIsNotGameOver() {
        GameModel model = new GameModel();
        model.getEnemies().forEach(e -> e.changeHp(-e.getHp()));

        model.update();

        Assert.assertFalse(model.isGameOver());
        Assert.assertEquals(2, model.getCurrentLevel().getNumber());
    }

    @Test
    public void restartGivesTheSameLevelWithFullAmmoAndFreshEnemies() {
        GameModel model = new GameModel();
        Level level = model.getCurrentLevel();
        spendAllAmmo(model);
        model.getEnemies().iterator().next().changeHp(-0.5);
        model.update();
        Assert.assertTrue(model.isGameOver());

        model.restartLevel();

        Assert.assertFalse(model.isGameOver());
        Assert.assertEquals(level.getNumber(), model.getCurrentLevel().getNumber());
        Assert.assertEquals(level.getEnemies().size(), model.getEnemies().size());
        Assert.assertTrue(model.getEnemies().stream().allMatch(e -> e.getHp() == e.getMaxHp()));
        model.cannonShoot();
        Assert.assertEquals(1, model.getMissiles().size());
    }

    @Test
    public void restartKeepsTheScoreAndClearsMissiles() {
        GameModel model = new GameModel();
        model.cannonShoot();
        Assert.assertEquals(1, model.getMissiles().size());

        model.restartLevel();

        Assert.assertTrue(model.getMissiles().isEmpty());
        // the shot stays in the stats
        Assert.assertTrue(model.getActivePanel().getLines().contains("Shots fired: 1"));
    }

    @Test
    public void restartAfterGameOverCanBeLostAgain() {
        GameModel model = new GameModel();
        spendAllAmmo(model);
        model.update();
        model.restartLevel();
        spendAllAmmo(model);

        model.update();

        Assert.assertTrue(model.isGameOver());
    }

    @Test
    public void restartKeyRegistersRestartCommand() {
        new GameController(mockedModel).processPressedKeys(new ArrayList<>(List.of(MvcGameKeys.RESTART_LEVEL_KEY)));

        new Verifications() {{
            mockedModel.registerCommand((RestartLevelCommand) any);
            times = 1;
        }};
    }

    @Test
    public void restartCommandCannotBeUndone() {
        Assert.assertFalse(new RestartLevelCommand(mockedModel).isUndoable());
    }
}

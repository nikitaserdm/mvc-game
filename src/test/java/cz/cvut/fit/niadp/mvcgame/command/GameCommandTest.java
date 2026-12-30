package cz.cvut.fit.niadp.mvcgame.command;

import cz.cvut.fit.niadp.mvcgame.model.GameModel;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractPanel;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.panels.ControlsPanel;
import cz.cvut.fit.niadp.mvcgame.proxy.IGameModel;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

public class GameCommandTest {

    @Mocked
    private IGameModel mockedModel;

    private void run(GameModel model, AbstractGameCommand command) {
        model.registerCommand(command);
        model.update();
    }

    private AbstractPanel activePanel(GameModel model) {
        return model.getActivePanel();
    }

    @Test
    public void undoRestoresAim() {
        GameModel model = new GameModel();
        run(model, new AimCannonUpCommand(model));
        run(model, new AimCannonDownCommand(model));
        run(model, new AimCannonDownCommand(model));

        model.undoLastCommand();
        model.undoLastCommand();
        model.undoLastCommand();

        List<String> lines = activePanel(model).getLines();
        Assert.assertTrue(lines.contains("Angle: 0 deg"));
    }

    @Test
    public void undoRestoresPower() {
        GameModel model = new GameModel();
        run(model, new CannonPowerUpCommand(model));
        run(model, new CannonPowerUpCommand(model));
        run(model, new CannonPowerDownCommand(model));

        model.undoLastCommand();

        Assert.assertTrue(activePanel(model).getLines().contains("Power: 12"));
    }

    @Test
    public void undoRestoresShootingMode() {
        GameModel model = new GameModel();
        String before = activePanel(model).getLines().toString();
        run(model, new ToggleShootingModeCommand(model));
        Assert.assertNotEquals(before, activePanel(model).getLines().toString());

        model.undoLastCommand();

        Assert.assertEquals(before, activePanel(model).getLines().toString());
    }

    @Test
    public void undoRestoresMovingStrategy() {
        GameModel model = new GameModel();
        String before = model.getMovingStrategy().getName();
        run(model, new ToggleMovingStrategyCommand(model));
        Assert.assertNotEquals(before, model.getMovingStrategy().getName());

        model.undoLastCommand();

        Assert.assertEquals(before, model.getMovingStrategy().getName());
        // the stats panel follows the restored strategy
        Assert.assertTrue(activePanel(model).getLines().contains("Moving strategy: " + before));
    }

    @Test
    public void shootCannotBeUndone() {
        GameModel model = new GameModel();
        run(model, new AimCannonUpCommand(model));
        run(model, new CannonShootCommand(model));
        Assert.assertEquals(1, model.getMissiles().size());

        // the only undoable step is the aim, the shot stays
        model.undoLastCommand();
        model.undoLastCommand();

        Assert.assertEquals(1, model.getMissiles().size());
        Assert.assertTrue(activePanel(model).getLines().contains("Angle: 0 deg"));
    }

    @Test
    public void nextPanelCannotBeUndone() {
        GameModel model = new GameModel();
        run(model, new NextPanelCommand(model));
        Assert.assertTrue(activePanel(model) instanceof ControlsPanel);

        model.undoLastCommand();

        Assert.assertTrue(activePanel(model) instanceof ControlsPanel);
    }

    @Test
    public void undoableFlags() {
        Assert.assertTrue(new AimCannonUpCommand(mockedModel).isUndoable());
        Assert.assertFalse(new CannonShootCommand(mockedModel).isUndoable());
        Assert.assertFalse(new NextPanelCommand(mockedModel).isUndoable());
    }

    // mocked model, so we only check which model method a command calls and when it takes a snapshot
    @Test
    public void commandsCallTheModel() {
        new CannonPowerUpCommand(mockedModel).doExecute();
        new CannonShootCommand(mockedModel).doExecute();

        new Verifications() {{
            mockedModel.cannonPowerUp(); times = 1;
            mockedModel.cannonShoot(); times = 1;
            // only the undoable command takes a snapshot
            mockedModel.createMemento(); times = 1;
        }};
    }
}

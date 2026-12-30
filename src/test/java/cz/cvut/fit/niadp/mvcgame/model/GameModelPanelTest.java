package cz.cvut.fit.niadp.mvcgame.model;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractPanel;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.panels.ControlsPanel;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.panels.GameInfoPanel;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.panels.NotificationPanel;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

public class GameModelPanelTest {

    // the model draws exactly one panel at a time
    private AbstractPanel activePanel(GameModel model) {
        return model.getActivePanel();
    }

    @Test
    public void startsWithGameInfoPanel() {
        Assert.assertTrue(activePanel(new GameModel()) instanceof GameInfoPanel);
    }

    @Test
    public void nextPanelCyclesAndWrapsAround() {
        GameModel model = new GameModel();

        model.nextPanel();
        Assert.assertTrue(activePanel(model) instanceof ControlsPanel);

        model.nextPanel();
        Assert.assertTrue(activePanel(model) instanceof GameInfoPanel);
    }

    @Test
    public void onlyOnePanelIsInGameObjects() {
        GameModel model = new GameModel();

        // the notification panel is always there, but it is not one of the cycling panels
        long panels = model.getGameObjects().stream()
                .filter(AbstractPanel.class::isInstance)
                .filter(o -> !(o instanceof NotificationPanel))
                .count();

        Assert.assertEquals(1, panels);
    }

    @Test
    public void gameInfoShowsShotsAndMissilesAfterShooting() {
        GameModel model = new GameModel();
        model.cannonShoot();

        List<String> lines = activePanel(model).getLines();

        Assert.assertTrue(lines.contains("Shots fired: 1"));
        Assert.assertTrue(lines.contains("Missiles: 1"));
    }

    @Test
    public void gameInfoShowsAimAndMovingStrategy() {
        GameModel model = new GameModel();
        model.aimCannonUp();
        model.toggleMovingStrategy();

        List<String> lines = activePanel(model).getLines();

        // default test strategy is Simple, the next one in the cycle is Random
        Assert.assertTrue(lines.contains("Moving strategy: Random"));
        Assert.assertTrue(lines.contains("Angle: 10 deg"));
    }

    @Test
    public void gameInfoStartsWithLevelNameAndShowsAmmo() {
        GameModel model = new GameModel();
        int ammo = model.getCurrentLevel().getAmmo();

        List<String> lines = activePanel(model).getLines();

        Assert.assertEquals("Level 1", lines.get(0));
        Assert.assertTrue(lines.contains("Ammo: " + ammo));
    }

    @Test
    public void gameInfoAmmoDropsWithEachMissile() {
        GameModel model = new GameModel();
        int ammo = model.getCurrentLevel().getAmmo();
        model.cannonShoot();

        Assert.assertTrue(activePanel(model).getLines().contains("Ammo: " + (ammo - 1)));
    }

    @Test
    public void gameInfoShowsTheNewLevelName() {
        GameModel model = new GameModel();
        model.startLevel(3);

        Assert.assertEquals("Level 3", activePanel(model).getLines().get(0));
    }

    @Test
    public void panelHeightIsComputedFromLineCount() {
        AbstractPanel panel = activePanel(new GameModel());
        int expected = panel.getLines().size() * MvcGameConfig.PANEL_LINE_HEIGHT + 2 * MvcGameConfig.PANEL_PADDING;

        Assert.assertEquals(expected, panel.getSize().height());
        Assert.assertEquals(MvcGameConfig.PANEL_WIDTH, panel.getSize().width());
    }
}

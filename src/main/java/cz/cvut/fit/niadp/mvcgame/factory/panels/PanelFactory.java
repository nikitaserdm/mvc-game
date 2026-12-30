package cz.cvut.fit.niadp.mvcgame.factory.panels;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.level.Level;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractCannon;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractMissile;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractPanel;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.panels.ControlsPanel;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.panels.GameInfoPanel;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.panels.NotificationPanel;
import cz.cvut.fit.niadp.mvcgame.model.stats.GameStats;

import java.util.Set;
import java.util.function.Supplier;

public class PanelFactory implements IPanelFactory {

    @Override
    public AbstractPanel createGameInfoPanel(GameStats stats, AbstractCannon cannon,
                                             Set<AbstractEnemy> enemies, Set<AbstractMissile> missiles,
                                             Supplier<Level> currentLevel) {
        return new GameInfoPanel(panelPosition(), stats, cannon, enemies, missiles, currentLevel);
    }

    @Override
    public AbstractPanel createControlsPanel() {
        return new ControlsPanel(panelPosition());
    }

    // top right corner, with the same margin as the other panels
    @Override
    public NotificationPanel createNotificationPanel() {
        return new NotificationPanel(new Position(
                MvcGameConfig.MAX_X - MvcGameConfig.PANEL_WIDTH - MvcGameConfig.PANEL_POSITION_X,
                MvcGameConfig.PANEL_POSITION_Y));
    }

    private Position panelPosition() {
        return new Position(MvcGameConfig.PANEL_POSITION_X, MvcGameConfig.PANEL_POSITION_Y);
    }
}

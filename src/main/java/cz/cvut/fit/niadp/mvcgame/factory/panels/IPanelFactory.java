package cz.cvut.fit.niadp.mvcgame.factory.panels;

import cz.cvut.fit.niadp.mvcgame.level.Level;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractCannon;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractMissile;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractPanel;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.panels.NotificationPanel;
import cz.cvut.fit.niadp.mvcgame.model.stats.GameStats;

import java.util.Set;
import java.util.function.Supplier;

public interface IPanelFactory {
    AbstractPanel createGameInfoPanel(GameStats stats, AbstractCannon cannon,
                                      Set<AbstractEnemy> enemies, Set<AbstractMissile> missiles,
                                      Supplier<Level> currentLevel);
    AbstractPanel createControlsPanel();
    NotificationPanel createNotificationPanel();
}

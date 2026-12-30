package cz.cvut.fit.niadp.mvcgame.model.gameObjects.panels;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.config.MvcGameKeys;
import cz.cvut.fit.niadp.mvcgame.level.Level;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractPanel;
import cz.cvut.fit.niadp.mvcgame.observer.GameOverReason;
import cz.cvut.fit.niadp.mvcgame.observer.IGameEventListener;

import java.util.List;

// short message in the top right corner; a new message replaces the old one and restarts the timer
public class NotificationPanel extends AbstractPanel implements IGameEventListener {

    private List<String> message = List.of();
    private int ticksLeft = 0;
    // set when all enemies are dead, the next level start then shows both messages together
    private boolean levelCleared = false;

    public NotificationPanel(Position position) {
        super(position);
    }

    public void show(String... lines) {
        message = List.of(lines);
        ticksLeft = MvcGameConfig.NOTIFICATION_TICKS;
    }

    // called once per game update
    public void update() {
        if (ticksLeft > 0) {
            ticksLeft--;
        }
    }

    public boolean isVisible() {
        return ticksLeft > 0;
    }

    // no lines when there is nothing to show, the drawer skips such a panel
    @Override
    public List<String> getLines() {
        return isVisible() ? message : List.of();
    }

    // game events
    @Override
    public void onSnapshotSaved() {
        show("Game saved");
    }

    @Override
    public void onSnapshotLoaded() {
        show("Game loaded");
    }

    @Override
    public void onPowerLimitReached(boolean max) {
        show(max ? "Max power reached" : "Min power reached");
    }

    @Override
    public void onAllEnemiesKilled() {
        show("All enemies killed");
        levelCleared = true;
    }

    @Override
    public void onLevelStarted(Level level) {
        // the next level starts in the same update as the last kill, so one message carries both
        if (levelCleared) {
            show("All enemies killed", level.getName());
        } else {
            show(level.getName());
        }
        levelCleared = false;
    }

    @Override
    public void onGameOver(GameOverReason reason) {
        String why = reason == GameOverReason.OUT_OF_AMMO ? "Game over: out of ammo" : "Game over: enemies escaped";
        show(why, "Press " + MvcGameKeys.RESTART_LEVEL_KEY + " to restart level");
    }
}

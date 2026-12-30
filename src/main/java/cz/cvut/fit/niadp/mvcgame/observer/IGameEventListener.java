package cz.cvut.fit.niadp.mvcgame.observer;

import cz.cvut.fit.niadp.mvcgame.level.Level;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.IMovingStrategy;

// tells what exactly happened in the game (IObserver only says "something changed")
// every method is empty by default, a listener overrides only the events it cares about
public interface IGameEventListener {
    default void onMissileFired() {}
    default void onEnemyHit() {}
    default void onEnemyKilled() {}
    default void onAllEnemiesKilled() {}
    default void onMovingStrategyChanged(IMovingStrategy strategy) {}
    default void onPowerLimitReached(boolean max) {}
    default void onSnapshotSaved() {}
    default void onSnapshotLoaded() {}
    default void onLevelStarted(Level level) {}
    // the level cannot be won any more, the player has to restart it;
    // fired again when the player shoots after that, as a reminder
    default void onGameOver(GameOverReason reason) {}
}

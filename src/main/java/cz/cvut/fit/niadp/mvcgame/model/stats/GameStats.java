package cz.cvut.fit.niadp.mvcgame.model.stats;

import cz.cvut.fit.niadp.mvcgame.observer.IGameEventListener;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.IMovingStrategy;

// counts what happened in the game, it listens to the model's events
public class GameStats implements IGameEventListener {
    private int shotsFired;
    private int hits;
    private int kills;
    private String movingStrategyName = "-";

    // event listener methods
    @Override
    public void onMissileFired() {
        shotsFired++;
    }

    @Override
    public void onEnemyHit() {
        hits++;
    }

    @Override
    public void onEnemyKilled() {
        kills++;
    }

    @Override
    public void onMovingStrategyChanged(IMovingStrategy strategy) {
        movingStrategyName = strategy.getName();
    }

    // snapshot of the counters, used by the model's full snapshot
    public record Snapshot(int shotsFired, int hits, int kills) {}

    public Snapshot createSnapshot() {
        return new Snapshot(shotsFired, hits, kills);
    }

    public void restoreSnapshot(Snapshot snapshot) {
        shotsFired = snapshot.shotsFired();
        hits = snapshot.hits();
        kills = snapshot.kills();
    }

    // getters for the stats
    public int getShotsFired() {
        return shotsFired;
    }

    public int getHits() {
        return hits;
    }

    // score is the number of killed enemies
    public int getScore() {
        return kills;
    }

    // hits per fired missile, 0 to 1
    public double getAccuracy() {
        return shotsFired == 0 ? 0 : (double) hits / shotsFired;
    }

    public String getMovingStrategyName() {
        return movingStrategyName;
    }
}

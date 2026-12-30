package cz.cvut.fit.niadp.mvcgame.model.gameObjects.panels;

import cz.cvut.fit.niadp.mvcgame.level.Level;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractCannon;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractMissile;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractPanel;
import cz.cvut.fit.niadp.mvcgame.model.stats.GameStats;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class GameInfoPanel extends AbstractPanel {
    private final GameStats stats;
    private final AbstractCannon cannon;
    // read-only live views of the model's sets
    private final Set<AbstractEnemy> enemies;
    private final Set<AbstractMissile> missiles;
    // the model owns the level, the panel only asks for it
    private final Supplier<Level> currentLevel;

    public GameInfoPanel(Position position, GameStats stats, AbstractCannon cannon,
                         Set<AbstractEnemy> enemies, Set<AbstractMissile> missiles,
                         Supplier<Level> currentLevel) {
        super(position);
        this.currentLevel = currentLevel;
        this.stats = stats;
        this.cannon = cannon;
        this.enemies = enemies;
        this.missiles = missiles;
    }

    @Override
    public List<String> getLines() {
        // aiming up lowers the angle, so it is negated to show up as positive; shown as 0..359
        long angleDegrees = Math.floorMod(Math.round(-Math.toDegrees(cannon.getAngle())), 360L);
        return List.of(
                currentLevel.get().getName(),
                "Score: " + stats.getScore(),
                "Shots fired: " + stats.getShotsFired(),
                "Accuracy: " + Math.round(stats.getAccuracy() * 100) + " %",
                "Angle: " + angleDegrees + " deg",
                "Power: " + cannon.getPower(),
                "Ammo: " + cannon.getAmmo(),
                "Shooting mode: " + cannon.getShootingModeName(),
                "Moving strategy: " + stats.getMovingStrategyName(),
                "Enemies: " + enemies.size(),
                "Missiles: " + missiles.size()
        );
    }
}

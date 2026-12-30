package cz.cvut.fit.niadp.mvcgame.level;

import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;

// one enemy of a level: what and where (plain numbers, because Position is mutable)
public record EnemySpawn(EnemyType type, int x, int y) {
    public Position toPosition() {
        return new Position(x, y);
    }
}

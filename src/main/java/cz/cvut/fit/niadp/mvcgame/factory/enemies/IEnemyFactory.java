package cz.cvut.fit.niadp.mvcgame.factory.enemies;

import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;

public interface IEnemyFactory {
    AbstractEnemy createEnemy(EnemyType type, Position position);
}

package cz.cvut.fit.niadp.mvcgame.sprite;

import cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects.ExplosionType;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;

// gives the model sprite sizes without depending on the graphics library
public interface ISpriteSizeProvider {
    Size getCannonSize();
    Size getMissileSize();
    Size getEnemySize(EnemyType type);
    Size getEffectSize(ExplosionType type);
    Size getArmorIconSize();
}

package cz.cvut.fit.niadp.mvcgame.factory.effects;

import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects.Explosion;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects.ExplosionType;

public interface IEffectFactory {
    // the effect is centred on the given point
    Explosion createExplosion(ExplosionType type, Position center);
}

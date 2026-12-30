package cz.cvut.fit.niadp.mvcgame.factory.familyA;

import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractCannon;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractMissile;

public interface IGameObjectsFactory {
    AbstractCannon createCannon();
    AbstractMissile createMissile(double initAngle, int initVelocity);
}

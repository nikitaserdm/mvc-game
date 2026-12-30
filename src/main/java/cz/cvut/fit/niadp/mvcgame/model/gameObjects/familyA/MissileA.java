package cz.cvut.fit.niadp.mvcgame.model.gameObjects.familyA;

import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractMissile;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.IMovingStrategy;

public class MissileA extends AbstractMissile { 

    public MissileA(Position initPosition, Size size, double initAngle, int initVelocity, int damage, IMovingStrategy movingStrategy) {
        super(initPosition, size, initAngle, initVelocity, damage, movingStrategy);
    }

    @Override
    public AbstractMissile copy() {
        MissileA copy = new MissileA(
                new Position(position.getX(), position.getY()), size,
                getInitAngle(), getInitVelocity(), getDamage(), movingStrategy);
        copyStateTo(copy);
        return copy;
    }
}

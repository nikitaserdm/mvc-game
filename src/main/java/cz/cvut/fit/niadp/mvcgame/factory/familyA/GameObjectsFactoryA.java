package cz.cvut.fit.niadp.mvcgame.factory.familyA;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.familyA.CannonA;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.familyA.MissileA;
import cz.cvut.fit.niadp.mvcgame.proxy.IGameModel;
import cz.cvut.fit.niadp.mvcgame.sprite.ISpriteSizeProvider;

public class GameObjectsFactoryA implements IGameObjectsFactory{

    protected final IGameModel model;
    protected final ISpriteSizeProvider spriteSizes;

    public GameObjectsFactoryA(IGameModel model, ISpriteSizeProvider spriteSizes){
        this.model = model;
        this.spriteSizes = spriteSizes;
    }

    @Override
    public CannonA createCannon() {
        return new CannonA(
            new Position(MvcGameConfig.CANNON_POS_X, MvcGameConfig.CANNON_POS_Y),
            spriteSizes.getCannonSize(),
            this
        );
    }

    @Override
    public MissileA createMissile(double initAngle, int initVelocity) {
        return new MissileA(
            new Position(model.getCannonPosition().getX(), model.getCannonPosition().getY()),
            spriteSizes.getMissileSize(),
            initAngle,
            initVelocity,
            MvcGameConfig.MISSILE_DAMAGE,
            model.getMovingStrategy()
        );
    }


}

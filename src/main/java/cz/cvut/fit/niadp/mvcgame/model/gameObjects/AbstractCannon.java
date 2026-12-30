package cz.cvut.fit.niadp.mvcgame.model.gameObjects;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.factory.familyA.IGameObjectsFactory;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import cz.cvut.fit.niadp.mvcgame.state.IShootingMode;
import cz.cvut.fit.niadp.mvcgame.visitor.IVisitor;

import java.util.List;

public  abstract class AbstractCannon extends GameObject {
    protected IGameObjectsFactory gameObjectsFactory;
    protected IShootingMode shootingMode;
    protected int ammo;

    protected AbstractCannon(Position position, Size size) {
        super(position, size);
        this.ammo = MvcGameConfig.INIT_AMMO;
    }

    public abstract void moveUp();
    public abstract void moveDown();

    public abstract void aimUp();
    public abstract void aimDown();
    public abstract void powerUp();
    public abstract void powerDown();

    public abstract void toggleShootingMode();
    public abstract double getAngle();
    public abstract int getPower();
    // setters are used to restore a memento
    public abstract void setAngle(double angle);
    public abstract void setPower(int power);

    public int getAmmo() {
        return ammo;
    }
    // used to start a level and to restore a snapshot
    public void setAmmo(int ammo) {
        this.ammo = Math.max(0, ammo);
    }

    public IShootingMode getShootingMode() {
        return shootingMode;
    }
    public void setShootingMode(IShootingMode shootingMode) {
        this.shootingMode = shootingMode;
    }

    public String getShootingModeName() {
        return shootingMode.getName();
    }

    public abstract List<AbstractMissile> shoot();
    public abstract void primitiveShoot();

    public void accept(IVisitor visitor){
        visitor.visit(this);
    }
}

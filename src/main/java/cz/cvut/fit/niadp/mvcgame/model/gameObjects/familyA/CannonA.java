package cz.cvut.fit.niadp.mvcgame.model.gameObjects.familyA;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.factory.familyA.IGameObjectsFactory;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.Vector;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractCannon;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractMissile;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import cz.cvut.fit.niadp.mvcgame.state.DoubleShootingMode;
import cz.cvut.fit.niadp.mvcgame.state.SingleShootingMode;

import java.util.ArrayList;
import java.util.List;

public class CannonA extends AbstractCannon {
    
    protected double angle;
    protected int power;
    protected final List<AbstractMissile> shootingBatch;

    public CannonA(Position position, Size size, IGameObjectsFactory gameObjectsFactory){
        super(position, size);
        this.gameObjectsFactory = gameObjectsFactory;
        angle = MvcGameConfig.INIT_ANGLE;
        power = MvcGameConfig.INIT_POWER;
        this.shootingMode = new SingleShootingMode();
        shootingBatch = new ArrayList<AbstractMissile>();
    }

    public void moveUp(){
        move(new Vector(0, -1 * MvcGameConfig.MOVE_STEP));
    }

    public void moveDown(){
        
        move(new Vector(0, MvcGameConfig.MOVE_STEP));
    }
    public List<AbstractMissile> shoot(){
        shootingBatch.clear();
        shootingMode.shoot(this);
        return shootingBatch;
    }

    public void primitiveShoot(){
        // no ammo, no missile; each missile costs one
        if (ammo <= 0)
            return;
        ammo--;
        shootingBatch.add(gameObjectsFactory.createMissile(angle, power));
    }

    @Override
    public void aimUp() {
        angle = normalize(angle - MvcGameConfig.ANGLE_STEP);
    }
    @Override
    public void aimDown() {
        angle = normalize(angle + MvcGameConfig.ANGLE_STEP);
    }

    // keeps the angle in [0, 2 PI), the cannon can turn all the way around
    private static double normalize(double angle) {
        double fullTurn = 2 * Math.PI;
        double result = angle % fullTurn;
        if (result < 0)
            result += fullTurn;
        // a tiny negative value can round up to exactly a full turn
        return result >= fullTurn ? 0 : result;
    }
    @Override
    public void powerUp() {
        if (power + MvcGameConfig.POWER_STEP <= MvcGameConfig.POWER_MAX)
            power += MvcGameConfig.POWER_STEP;
    }
    @Override
    public void powerDown() {
        if (power - MvcGameConfig.POWER_STEP >= MvcGameConfig.POWER_MIN)
            power -= MvcGameConfig.POWER_STEP;
    }

    @Override
    public double getAngle() {
        return angle;
    }

    @Override
    public int getPower() {
        return power;
    }

    @Override
    public void setAngle(double angle) {
        this.angle = normalize(angle);
    }

    @Override
    public void setPower(int power) {
        this.power = power;
    }

    @Override
    public void toggleShootingMode(){
        if(shootingMode instanceof SingleShootingMode){
            shootingMode = new DoubleShootingMode();
        }else if(shootingMode instanceof DoubleShootingMode){
            shootingMode = new SingleShootingMode();
        }else {

        }
    }
    
}

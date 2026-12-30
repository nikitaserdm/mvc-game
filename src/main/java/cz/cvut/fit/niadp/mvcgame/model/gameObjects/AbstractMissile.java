package cz.cvut.fit.niadp.mvcgame.model.gameObjects;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.IMovingStrategy;
import cz.cvut.fit.niadp.mvcgame.visitor.IVisitor;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public abstract class AbstractMissile extends LifetimeLimitedGameObject {

    private final double initAngle;
    private final int initVelocity;
    private final int damage;
    protected IMovingStrategy movingStrategy;
    private final Deque<Position> trail = new ArrayDeque<>();

    protected AbstractMissile(Position initPosition, Size size, double initAngle, int initVelocity, int damage, IMovingStrategy movingStrategy) {
        super(initPosition, size);
        this.initAngle = initAngle;
        this.initVelocity = initVelocity;
        this.damage = damage;
        this.movingStrategy = movingStrategy;
    }

    public void accept(IVisitor visitor){
        visitor.visit(this);
    }

    public double getInitAngle() {
        return initAngle;
    }
    public int getInitVelocity() {
        return initVelocity;
    }

    public int getDamage() {
        return damage;
    }

    public void move(){
        // remember where we were, for the trail
        trail.addLast(new Position(position.getX(), position.getY()));
        if (trail.size() > MvcGameConfig.TRAIL_LENGTH) {
            trail.removeFirst();
        }
        movingStrategy.updatePosition(this);
    }

    // oldest position first
    public List<Position> getTrail() {
        return List.copyOf(trail);
    }

    // prototype: an independent missile in the same state
    public abstract AbstractMissile copy();

    // copies the state every missile has (trail and age) into a fresh copy
    protected void copyStateTo(AbstractMissile target) {
        trail.forEach(p -> target.trail.addLast(new Position(p.getX(), p.getY())));
        target.setAge(getAge());
    }
}

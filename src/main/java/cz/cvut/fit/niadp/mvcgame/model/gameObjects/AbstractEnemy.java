package cz.cvut.fit.niadp.mvcgame.model.gameObjects;

import cz.cvut.fit.niadp.mvcgame.defense.DefenseHandler;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import cz.cvut.fit.niadp.mvcgame.strategy.enemy.IEnemyMovingStrategy;
import cz.cvut.fit.niadp.mvcgame.visitor.IVisitor;

public abstract class AbstractEnemy extends GameObject {
    private final EnemyType type;
    private double hp;
    protected final double maxHp;
    protected final IEnemyMovingStrategy movingStrategy;
    // first handler of the defense chain, null = no shield and no armor
    protected final DefenseHandler defense;

    protected AbstractEnemy(Position position, Size size, double maxHp, EnemyType type,
                            IEnemyMovingStrategy movingStrategy, DefenseHandler defense) {
        super(position, size);
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.type = type;
        this.movingStrategy = movingStrategy;
        this.defense = defense;
    }

    @Override
    public void accept(IVisitor visitor) {
        visitor.visit(this);
    }

    public EnemyType getType() {
        return type;
    }

    public double getHp() {
        return hp;
    }

    public void changeHp(double delta) {
        hp += delta;
    }

    // a hit goes through the defense chain, only what is left hurts the enemy
    public void takeHit(double damage) {
        double rest = defense == null ? damage : defense.absorb(damage);
        changeHp(-rest);
    }

    public double getShield() {
        return defense == null ? 0 : defense.getShield();
    }

    public boolean hasArmor() {
        return defense != null && defense.hasArmor();
    }

    public double getMaxShield() {
        return defense == null ? 0 : defense.getMaxShield();
    }

    public boolean isAlive() {
        return getHp() > 0;
    }

    public void move() {
        movingStrategy.move(this);
    }

    // the strategy knows the direction
    public boolean isFacingRight() {
        return movingStrategy.isFacingRight();
    }

    public double getMaxHp() {
        return maxHp;
    }

    // prototype: an independent enemy in the same state (own position, own strategy state)
    public abstract AbstractEnemy copy();

    protected void restoreHp(double hp) {
        this.hp = hp;
    }
}

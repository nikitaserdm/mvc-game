package cz.cvut.fit.niadp.mvcgame.defense;

// absorbs damage until the shield is used up, the rest goes on
public class ShieldHandler extends DefenseHandler {
    private final double maxShield;
    private double shield;

    public ShieldHandler(double shield) {
        this(shield, shield);
    }

    private ShieldHandler(double maxShield, double shield) {
        this.maxShield = maxShield;
        this.shield = shield;
    }

    @Override
    protected double process(double damage) {
        double absorbed = Math.min(shield, damage);
        shield -= absorbed;
        return damage - absorbed;
    }

    @Override
    protected DefenseHandler copySelf() {
        return new ShieldHandler(maxShield, shield);
    }

    @Override
    protected double ownShield() { return shield; }

    @Override
    protected double ownMaxShield() { return maxShield; }
}

package cz.cvut.fit.niadp.mvcgame.defense;

// takes a fixed share of every hit, it never wears out
public class ArmorHandler extends DefenseHandler {
    private final double reduction;

    // reduction: 0.5 means half of every hit is absorbed
    public ArmorHandler(double reduction) {
        this.reduction = reduction;
    }

    @Override
    protected double process(double damage) {
        return damage * (1 - reduction);
    }

    @Override
    protected boolean ownArmor() { return true; }

    @Override
    protected DefenseHandler copySelf() {
        return new ArmorHandler(reduction);
    }
}

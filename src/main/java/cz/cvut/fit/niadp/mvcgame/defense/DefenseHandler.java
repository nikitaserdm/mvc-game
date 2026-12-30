package cz.cvut.fit.niadp.mvcgame.defense;

// Chain of Responsibility: every handler takes what it can absorb and passes the rest to the next one.
// What leaves the end of the chain is the damage the enemy's hp really takes.
public abstract class DefenseHandler {
    private DefenseHandler next;

    // returns the given handler, so a chain can be written as a.setNext(b).setNext(c)
    public DefenseHandler setNext(DefenseHandler next) {
        this.next = next;
        return next;
    }

    public final double absorb(double damage) {
        double rest = process(damage);
        return next == null || rest <= 0 ? rest : next.absorb(rest);
    }

    // the damage left after this handler
    protected abstract double process(double damage);

    // a copy of this handler with the same state, without the chain
    protected abstract DefenseHandler copySelf();

    // a copy of this handler and everything after it
    public final DefenseHandler copy() {
        DefenseHandler copy = copySelf();
        if (next != null) {
            copy.next = next.copy();
        }
        return copy;
    }

    // shield points of the whole chain, for the shield bar
    public final double getShield() {
        return ownShield() + (next == null ? 0 : next.getShield());
    }

    public final double getMaxShield() {
        return ownMaxShield() + (next == null ? 0 : next.getMaxShield());
    }

    // for the armor icon
    public final boolean hasArmor() {
        return ownArmor() || (next != null && next.hasArmor());
    }

    protected boolean ownArmor() { return false; }
    protected double ownShield() { return 0; }
    protected double ownMaxShield() { return 0; }
}

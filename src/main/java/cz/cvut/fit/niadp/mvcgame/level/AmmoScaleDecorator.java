package cz.cvut.fit.niadp.mvcgame.level;

// multiplies the ammo of the level the wrapped builder makes (the default or a set value)
public class AmmoScaleDecorator extends LevelBuilderDecorator {
    private final double factor;

    public AmmoScaleDecorator(ILevelBuilder inner, double factor) {
        super(inner);
        this.factor = factor;
    }

    @Override
    public Level build() {
        Level level = inner.build();
        return level.withAmmo((int) Math.round(level.getAmmo() * factor));
    }
}

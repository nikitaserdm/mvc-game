package cz.cvut.fit.niadp.mvcgame.factory.effects;

import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects.Explosion;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects.ExplosionType;
import cz.cvut.fit.niadp.mvcgame.sprite.ISpriteSizeProvider;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;

public class EffectFactory implements IEffectFactory {
    protected final ISpriteSizeProvider spriteSizes;

    public EffectFactory(ISpriteSizeProvider spriteSizes) {
        this.spriteSizes = spriteSizes;
    }

    @Override
    public Explosion createExplosion(ExplosionType type, Position center) {
        Size size = spriteSizes.getEffectSize(type);
        return new Explosion(
                type,
                new Position(center.getX() - size.width() / 2, center.getY() - size.height() / 2),
                size);
    }
}

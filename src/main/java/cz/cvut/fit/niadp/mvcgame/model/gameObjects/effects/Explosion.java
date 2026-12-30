package cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects;

import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.LifetimeLimitedGameObject;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import cz.cvut.fit.niadp.mvcgame.visitor.IVisitor;

// short-lived effect: a small mark where an enemy was hit, a big explosion where it died
public class Explosion extends LifetimeLimitedGameObject {

    private final ExplosionType type;

    public Explosion(ExplosionType type, Position position, Size size) {
        super(position, size);
        this.type = type;
    }

    @Override
    public void accept(IVisitor visitor) {
        visitor.visit(this);
    }

    public ExplosionType getType() {
        return type;
    }

    public boolean isExpired() {
        return getAge() > type.getLifetimeMs();
    }
}

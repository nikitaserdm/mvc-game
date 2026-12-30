package cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractCannon;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.GameObject;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.IMovingStrategy;
import cz.cvut.fit.niadp.mvcgame.visitor.IVisitor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

// dotted path of the next shot, asks the current moving strategy where a missile would fly
public class TrajectoryPreview extends GameObject {

    private final AbstractCannon cannon;
    private final Supplier<IMovingStrategy> movingStrategy;

    // size = missile size, used to put the dots on the missile's centre
    public TrajectoryPreview(AbstractCannon cannon, Supplier<IMovingStrategy> movingStrategy, Size missileSize) {
        super(cannon.getPosition(), missileSize);
        this.cannon = cannon;
        this.movingStrategy = movingStrategy;
    }

    @Override
    public void accept(IVisitor visitor) {
        visitor.visit(this);
    }

    // computed from the current aim each time it is asked for
    public List<Position> getPoints() {
        List<Position> predicted = movingStrategy.get()
                .predictTrajectory(cannon.getPosition(), cannon.getAngle(), cannon.getPower());
        List<Position> points = new ArrayList<>();
        for (int i = MvcGameConfig.PREVIEW_POINT_STEP - 1; i < predicted.size(); i += MvcGameConfig.PREVIEW_POINT_STEP) {
            Position p = predicted.get(i);
            points.add(new Position(p.getX() + size.width() / 2, p.getY() + size.height() / 2));
        }
        return points;
    }
}

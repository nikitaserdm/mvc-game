package cz.cvut.fit.niadp.mvcgame.strategy.missile;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.GameModel;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.Vector;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractMissile;

import java.util.ArrayList;
import java.util.List;

public class SimpleMovingStrategy implements IMovingStrategy{

    @Override
    public void updatePosition(AbstractMissile missile) {
        missile.move(new Vector(MvcGameConfig.MOVE_STEP, 0));
    }

    // a straight line to the right, the angle is ignored just like in updatePosition
    @Override
    public List<Position> predictTrajectory(Position start, double angle, int velocity) {
        List<Position> points = new ArrayList<>();
        Position current = new Position(start.getX(), start.getY());
        current.add(new Vector(MvcGameConfig.MOVE_STEP, 0));
        while (current.isInBounds()) {
            points.add(new Position(current.getX(), current.getY()));
            current.add(new Vector(MvcGameConfig.MOVE_STEP, 0));
        }
        return points;
    }

    @Override
    public IMovingStrategy getNextStrategy(GameModel model) {
        return model.getNextMovingStrategy(this);
    }

    @Override
    public String getName() {
        return "Simple";
    }
}

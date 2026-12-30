package cz.cvut.fit.niadp.mvcgame.strategy.missile;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.GameModel;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.Vector;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractMissile;

import java.util.ArrayList;
import java.util.List;

public class RealMovingStrategy implements IMovingStrategy {

    @Override
    public void updatePosition(AbstractMissile missile) {
        missile.move(displacement(missile.getInitAngle(), missile.getInitVelocity(), missile.getAge()));
    }

    // same formula as updatePosition, so the preview matches the real flight
    @Override
    public List<Position> predictTrajectory(Position start, double angle, int velocity) {
        List<Position> points = new ArrayList<>();
        Position current = new Position(start.getX(), start.getY());
        for (int frame = 1; frame <= MvcGameConfig.PREDICTION_MAX_FRAMES; frame++) {
            current.add(displacement(angle, velocity, (long) frame * MvcGameConfig.FRAME_TIME_MS));
            if (!current.isInBounds()) {
                break;
            }
            points.add(new Position(current.getX(), current.getY()));
        }
        return points;
    }

    // the vector added to the position in one frame, for a missile of the given age (ms)
    private Vector displacement(double angle, int velocity, long age) {
        long time = age / MvcGameConfig.MAGIC_TIME_CONST;
        int dX = (int) (MvcGameConfig.PHYSICS_SCALE
            * velocity * time * Math.cos(angle));
        int dY = (int) (MvcGameConfig.PHYSICS_SCALE
            * (velocity * time * Math.sin(angle)
            + 0.5 * MvcGameConfig.GRAVITY * Math.pow(time, 2)));
        return new Vector(dX, dY);
    }

    @Override
    public IMovingStrategy getNextStrategy(GameModel model) {
        return model.getNextMovingStrategy(this);
    }

    @Override
    public String getName() {
        return "Real";
    }
}

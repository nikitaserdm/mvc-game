package cz.cvut.fit.niadp.mvcgame.strategy.missile;

import cz.cvut.fit.niadp.mvcgame.model.GameModel;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractMissile;

import java.util.List;

public interface IMovingStrategy {
    public void updatePosition(AbstractMissile missile);

    // positions (per frame) a missile would visit, until it leaves the playfield; empty if not predictable
    public List<Position> predictTrajectory(Position start, double angle, int velocity);

    public IMovingStrategy getNextStrategy(GameModel model);

    public String getName();
}

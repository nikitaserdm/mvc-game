package cz.cvut.fit.niadp.mvcgame.strategy.missile;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.GameModel;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.Vector;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractMissile;

import java.util.List;
import java.util.Random;

public class RandomMovingStrategy implements IMovingStrategy {

    private final Random random;

    public RandomMovingStrategy(){
        this.random = new Random();
    }

    @Override
    public void updatePosition(AbstractMissile missile) {
        missile.move(
            new Vector(
                random.nextInt(-MvcGameConfig.MOVE_STEP, 2* MvcGameConfig.MOVE_STEP),
                random.nextInt(-MvcGameConfig.MOVE_STEP, MvcGameConfig.MOVE_STEP))
        );
    }

    // the path is random, so there is nothing to preview
    @Override
    public List<Position> predictTrajectory(Position start, double angle, int velocity) {
        return List.of();
    }

    @Override
    public IMovingStrategy getNextStrategy(GameModel model) {
        return model.getNextMovingStrategy(this);
    }

    @Override
    public String getName() {
        return "Random";
    }
}

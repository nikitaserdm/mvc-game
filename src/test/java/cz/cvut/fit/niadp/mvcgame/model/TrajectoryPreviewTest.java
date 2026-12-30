package cz.cvut.fit.niadp.mvcgame.model;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractMissile;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects.TrajectoryPreview;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.RandomMovingStrategy;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.RealMovingStrategy;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.SimpleMovingStrategy;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

public class TrajectoryPreviewTest {

    private TrajectoryPreview previewOf(GameModel model) {
        return model.getGameObjects().stream()
                .filter(TrajectoryPreview.class::isInstance)
                .map(TrajectoryPreview.class::cast)
                .findFirst()
                .orElseThrow();
    }

    @Test
    public void modelAlwaysContainsPreview() {
        Assert.assertNotNull(previewOf(new GameModel()));
    }

    @Test
    public void simplePredictionIsStraightLineUntilScreenEdge() {
        Position start = new Position(500, 360);

        List<Position> points = new SimpleMovingStrategy().predictTrajectory(start, 0, 10);

        Assert.assertFalse(points.isEmpty());
        Assert.assertEquals(start.getX() + MvcGameConfig.MOVE_STEP, points.get(0).getX());
        for (Position p : points) {
            Assert.assertEquals(360, p.getY());
            Assert.assertTrue(p.isInBounds());
        }
        Assert.assertTrue(points.get(points.size() - 1).getX() + MvcGameConfig.MOVE_STEP > MvcGameConfig.MAX_X);
    }

    @Test
    public void randomPredictionIsEmpty() {
        Assert.assertTrue(new RandomMovingStrategy().predictTrajectory(new Position(500, 360), 0, 10).isEmpty());
    }

    @Test
    public void realPredictionStaysInBoundsAndFallsDown() {
        List<Position> points = new RealMovingStrategy().predictTrajectory(new Position(500, 360), 0, 10);

        Assert.assertFalse(points.isEmpty());
        points.forEach(p -> Assert.assertTrue(p.isInBounds()));
        Assert.assertTrue(points.get(points.size() - 1).getY() > points.get(0).getY());
    }

    @Test
    public void previewFollowsTheAim() {
        GameModel model = new GameModel();
        model.toggleMovingStrategy();
        model.toggleMovingStrategy();   // Simple -> Random -> Real
        TrajectoryPreview preview = previewOf(model);
        List<Position> before = preview.getPoints();

        model.aimCannonUp();
        List<Position> after = preview.getPoints();

        Assert.assertFalse(before.isEmpty());
        // the first frames do not move yet (time is 0), so compare the end of the path
        Assert.assertNotEquals(before.get(before.size() - 1).getY(), after.get(after.size() - 1).getY());
    }

    @Test
    public void previewIsEmptyForRandomStrategy() {
        GameModel model = new GameModel();
        model.toggleMovingStrategy();   // Simple -> Random

        Assert.assertTrue(previewOf(model).getPoints().isEmpty());
    }

    @Test
    public void missileTrailGrowsAndIsCapped() {
        GameModel model = new GameModel();
        model.cannonShoot();
        AbstractMissile missile = model.getMissiles().iterator().next();
        Assert.assertTrue(missile.getTrail().isEmpty());

        missile.move();
        Assert.assertEquals(1, missile.getTrail().size());

        for (int i = 0; i < 3 * MvcGameConfig.TRAIL_LENGTH; i++) {
            missile.move();
        }
        Assert.assertEquals(MvcGameConfig.TRAIL_LENGTH, missile.getTrail().size());
    }
}

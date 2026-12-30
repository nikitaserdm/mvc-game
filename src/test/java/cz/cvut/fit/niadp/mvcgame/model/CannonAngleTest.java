package cz.cvut.fit.niadp.mvcgame.model;

import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractPanel;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.RealMovingStrategy;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

public class CannonAngleTest {

    private String angleLine(GameModel model) {
        AbstractPanel panel = model.getActivePanel();
        return panel.getLines().stream().filter(l -> l.startsWith("Angle")).findFirst().orElseThrow();
    }

    @Test
    public void aimingDownFromZeroWrapsTo350() {
        GameModel model = new GameModel();
        model.aimCannonDown();
        Assert.assertEquals("Angle: 350 deg", angleLine(model));
    }

    @Test
    public void aimingUpPastFullTurnWrapsAround() {
        GameModel model = new GameModel();
        for (int i = 0; i < 37; i++) {
            model.aimCannonUp();
        }
        // 37 steps of 10 degrees is one full turn and 10 degrees
        Assert.assertEquals("Angle: 10 deg", angleLine(model));
    }

    @Test
    public void fullTurnShowsZero() {
        GameModel model = new GameModel();
        for (int i = 0; i < 36; i++) {
            model.aimCannonDown();
        }
        Assert.assertEquals("Angle: 0 deg", angleLine(model));
    }

    @Test
    public void shownAngleStaysBetween0And359() {
        GameModel model = new GameModel();
        for (int i = 0; i < 100; i++) {
            model.aimCannonUp();
            int shown = Integer.parseInt(angleLine(model).replaceAll("\\D", ""));
            Assert.assertTrue("shown " + shown, shown >= 0 && shown <= 359);
        }
    }

    @Test
    public void realStrategyFliesLeftWhenAimedBackwards() {
        // 180 degrees: the preview path goes to the left of the cannon
        List<Position> points = new RealMovingStrategy().predictTrajectory(new Position(500, 360), Math.PI, 10);

        Assert.assertFalse(points.isEmpty());
        Assert.assertTrue(points.get(points.size() - 1).getX() < 500);
    }
}

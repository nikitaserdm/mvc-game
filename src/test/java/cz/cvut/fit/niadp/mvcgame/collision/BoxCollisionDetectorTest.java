package cz.cvut.fit.niadp.mvcgame.collision;

import org.junit.Assert;
import org.junit.Test;

import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.GameObject;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.familyA.MissileA;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.SimpleMovingStrategy;

public class BoxCollisionDetectorTest {
    private final ICollisionDetector detector = new BoxCollisionDetector();

    // any game object will do, a missile is the easiest to create
    private GameObject box(int x, int y, int width, int height) {
        return new MissileA(new Position(x, y), new Size(width, height), 0, 0, 1, new SimpleMovingStrategy());
    }

    @Test
    public void overlappingBoxesCollide() {
        Assert.assertTrue(detector.collides(box(0, 0, 10, 10), box(5, 5, 10, 10)));
    }

    @Test
    public void separatedBoxesDoNotCollide() {
        Assert.assertFalse(detector.collides(box(0, 0, 10, 10), box(50, 50, 10, 10)));
    }

    @Test
    public void boxesOverlappingOnlyOnOneAxisDoNotCollide() {
        // same x range, but far apart on y
        Assert.assertFalse(detector.collides(box(0, 0, 10, 10), box(0, 50, 10, 10)));
    }

    @Test
    public void touchingEdgesDoNotCollide() {
        Assert.assertFalse(detector.collides(box(0, 0, 10, 10), box(10, 0, 10, 10)));
    }

    @Test
    public void boxInsideAnotherBoxCollides() {
        Assert.assertTrue(detector.collides(box(0, 0, 100, 100), box(40, 40, 5, 5)));
    }

    @Test
    public void collisionIsSymmetric() {
        GameObject a = box(0, 0, 10, 10);
        GameObject b = box(5, 5, 10, 10);
        Assert.assertEquals(detector.collides(a, b), detector.collides(b, a));
    }
}

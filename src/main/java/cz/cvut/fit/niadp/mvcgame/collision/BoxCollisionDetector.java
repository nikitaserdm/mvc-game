package cz.cvut.fit.niadp.mvcgame.collision;

import cz.cvut.fit.niadp.mvcgame.model.gameObjects.GameObject;

// two boxes collide when they overlap on both axes (touching edges don't count)
public class BoxCollisionDetector implements ICollisionDetector {

    @Override
    public boolean collides(GameObject a, GameObject b) {
        int aLeft = a.getPosition().getX();
        int aTop = a.getPosition().getY();
        int aRight = aLeft + a.getSize().width();
        int aBottom = aTop + a.getSize().height();

        int bLeft = b.getPosition().getX();
        int bTop = b.getPosition().getY();
        int bRight = bLeft + b.getSize().width();
        int bBottom = bTop + b.getSize().height();

        return aLeft < bRight && bLeft < aRight
            && aTop < bBottom && bTop < aBottom;
    }
}

package cz.cvut.fit.niadp.mvcgame.collision;

import cz.cvut.fit.niadp.mvcgame.model.gameObjects.GameObject;

public interface ICollisionDetector {
    boolean collides(GameObject a, GameObject b);
}

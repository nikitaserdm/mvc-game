package cz.cvut.fit.niadp.mvcgame.visitor;

import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractCannon;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractMissile;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractPanel;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects.Explosion;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects.TrajectoryPreview;

public interface IVisitor {
    void visit(AbstractCannon cannon);
    void visit(AbstractMissile missile);
    void visit(AbstractEnemy abstractEnemy);
    void visit(AbstractPanel panel);
    void visit(TrajectoryPreview preview);
    void visit(Explosion explosion);
}

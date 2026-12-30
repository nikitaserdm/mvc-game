package cz.cvut.fit.niadp.mvcgame.proxy;

import cz.cvut.fit.niadp.mvcgame.command.AbstractGameCommand;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractMissile;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.GameObject;
import cz.cvut.fit.niadp.mvcgame.observer.IObservable;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.IMovingStrategy;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.RandomMovingStrategy;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.RealMovingStrategy;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.SimpleMovingStrategy;

import java.util.Set;

public interface IGameModel extends IObservable {
    void update();
    Position getCannonPosition();
    void moveCannonUp();
    void moveCannonDown();
    void cannonShoot();
    void aimCannonUp();
    void aimCannonDown();
    void cannonPowerUp();
    void cannonPowerDown();
    Set<AbstractMissile> getMissiles();
    Set<GameObject> getGameObjects();
    IMovingStrategy getMovingStrategy();
    void toggleMovingStrategy();
    IMovingStrategy getNextMovingStrategy(SimpleMovingStrategy strategy);
    IMovingStrategy getNextMovingStrategy(RandomMovingStrategy strategy);
    IMovingStrategy getNextMovingStrategy(RealMovingStrategy strategy);
    void toggleShootingMode();
    void nextPanel();
    void restartLevel();
    Object createMemento();
    void setMemento(Object memento);
    // full game state (enemies, missiles, stats too), not used by commands
    Object createSnapshot();
    void restoreSnapshot(Object snapshot);
    void registerCommand(AbstractGameCommand command);
    void undoLastCommand();
}

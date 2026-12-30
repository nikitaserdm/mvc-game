package cz.cvut.fit.niadp.mvcgame.memento;

import cz.cvut.fit.niadp.mvcgame.model.GameModel;
import org.junit.Assert;
import org.junit.Test;

public class CareTakerTest {

    @Test
    public void snapshotCanBeRestoredRepeatedly() {
        GameModel model = new GameModel();
        CareTaker careTaker = CareTaker.getInstance();
        careTaker.setModel(model);
        careTaker.createMemento();

        model.cannonShoot();
        careTaker.restoreMemento();
        Assert.assertTrue(model.getMissiles().isEmpty());

        model.cannonShoot();
        careTaker.restoreMemento();
        Assert.assertTrue(model.getMissiles().isEmpty());
    }
}

package cz.cvut.fit.niadp.mvcgame.model;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.factory.familyA.IGameObjectsFactory;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractCannon;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractMissile;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.familyA.CannonA;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class CannonAmmoTest {
    private AbstractCannon cannon;

    @Before
    public void setUp() {
        // the factory returns null: only the number of missiles matters here
        IGameObjectsFactory factory = new IGameObjectsFactory() {
            public AbstractCannon createCannon() { return null; }
            public AbstractMissile createMissile(double angle, int velocity) { return null; }
        };
        cannon = new CannonA(new Position(0, 0), new Size(1, 1), factory);
    }

    @Test
    public void newCannonHasDefaultAmmo() {
        Assert.assertEquals(MvcGameConfig.INIT_AMMO, cannon.getAmmo());
    }

    @Test
    public void singleShotCostsOneAmmo() {
        cannon.setAmmo(5);

        Assert.assertEquals(1, cannon.shoot().size());
        Assert.assertEquals(4, cannon.getAmmo());
    }

    @Test
    public void doubleShotCostsTwoAmmo() {
        cannon.setAmmo(5);
        cannon.toggleShootingMode();

        Assert.assertEquals(2, cannon.shoot().size());
        Assert.assertEquals(3, cannon.getAmmo());
    }

    @Test
    public void noAmmoMeansNoMissile() {
        cannon.setAmmo(0);

        Assert.assertTrue(cannon.shoot().isEmpty());
        Assert.assertEquals(0, cannon.getAmmo());
    }

    @Test
    public void doubleShotWithOneAmmoFiresOneMissile() {
        cannon.setAmmo(1);
        cannon.toggleShootingMode();

        Assert.assertEquals(1, cannon.shoot().size());
        Assert.assertEquals(0, cannon.getAmmo());
    }

    @Test
    public void negativeAmmoIsClampedToZero() {
        cannon.setAmmo(-3);

        Assert.assertEquals(0, cannon.getAmmo());
    }
}

package cz.cvut.fit.niadp.mvcgame.defense;

import org.junit.Assert;
import org.junit.Test;

public class DefenseChainTest {
    private static final double DELTA = 0.0001;

    @Test
    public void shieldAbsorbsDamageUntilUsedUp() {
        DefenseHandler shield = new ShieldHandler(2);

        Assert.assertEquals(0, shield.absorb(1), DELTA);
        Assert.assertEquals(1, shield.getShield(), DELTA);
        // 1 point left in the shield, the other 0.5 goes through
        Assert.assertEquals(0.5, shield.absorb(1.5), DELTA);
        Assert.assertEquals(0, shield.getShield(), DELTA);
        Assert.assertEquals(1, shield.absorb(1), DELTA);
    }

    @Test
    public void armorAbsorbsAShareOfEveryHitForever() {
        DefenseHandler armor = new ArmorHandler(0.5);

        for (int i = 0; i < 5; i++) {
            Assert.assertEquals(0.5, armor.absorb(1), DELTA);
        }
    }

    @Test
    public void chainPassesTheRestToTheNextHandler() {
        DefenseHandler shield = new ShieldHandler(1);
        shield.setNext(new ArmorHandler(0.5));

        // shield takes 1 of 3, armor halves the remaining 2
        Assert.assertEquals(1, shield.absorb(3), DELTA);
    }

    @Test
    public void orderOfHandlersMatters() {
        DefenseHandler shieldFirst = new ShieldHandler(1);
        shieldFirst.setNext(new ArmorHandler(0.5));
        DefenseHandler armorFirst = new ArmorHandler(0.5);
        armorFirst.setNext(new ShieldHandler(1));

        // shield first: (3 - 1) * 0.5 = 1; armor first: 3 * 0.5 - 1 = 0.5
        Assert.assertEquals(1, shieldFirst.absorb(3), DELTA);
        Assert.assertEquals(0.5, armorFirst.absorb(3), DELTA);
    }

    @Test
    public void nothingIsPassedOnWhenEverythingWasAbsorbed() {
        DefenseHandler shield = new ShieldHandler(5);
        shield.setNext(new ArmorHandler(0));

        Assert.assertEquals(0, shield.absorb(2), DELTA);
    }

    @Test
    public void shieldOfTheWholeChainIsSummed() {
        DefenseHandler first = new ShieldHandler(2);
        first.setNext(new ArmorHandler(0.5)).setNext(new ShieldHandler(3));

        Assert.assertEquals(5, first.getMaxShield(), DELTA);
        first.absorb(1);
        Assert.assertEquals(4, first.getShield(), DELTA);
        Assert.assertEquals(5, first.getMaxShield(), DELTA);
    }

    @Test
    public void copyKeepsTheStateAndIsIndependent() {
        DefenseHandler original = new ShieldHandler(3);
        original.setNext(new ArmorHandler(0.5));
        original.absorb(1);

        DefenseHandler copy = original.copy();
        copy.absorb(2);

        Assert.assertEquals(0, copy.getShield(), DELTA);
        Assert.assertEquals(2, original.getShield(), DELTA);
        Assert.assertEquals(3, copy.getMaxShield(), DELTA);
        // the copy keeps the armor behind the shield
        Assert.assertEquals(0.5, copy.absorb(1), DELTA);
    }

    @Test
    public void armorIsFoundAnywhereInTheChain() {
        DefenseHandler shield = new ShieldHandler(1);
        Assert.assertFalse(shield.hasArmor());

        shield.setNext(new ArmorHandler(0.5));

        Assert.assertTrue(shield.hasArmor());
        Assert.assertTrue(shield.copy().hasArmor());
    }
}

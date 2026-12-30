package cz.cvut.fit.niadp.mvcgame.level;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import org.junit.Assert;
import org.junit.Test;

public class DifficultyTest {

    @Test
    public void tooFewShotsMeansNormal() {
        int few = MvcGameConfig.DIFFICULTY_MIN_SHOTS - 1;

        Assert.assertEquals(Difficulty.NORMAL, Difficulty.forAccuracy(few, 1.0));
        Assert.assertEquals(Difficulty.NORMAL, Difficulty.forAccuracy(few, 0.0));
    }

    @Test
    public void goodAimMeansHard() {
        int shots = MvcGameConfig.DIFFICULTY_MIN_SHOTS;

        Assert.assertEquals(Difficulty.HARD, Difficulty.forAccuracy(shots, MvcGameConfig.HARD_ACCURACY));
        Assert.assertEquals(Difficulty.HARD, Difficulty.forAccuracy(shots, 1.0));
    }

    @Test
    public void poorAimMeansEasy() {
        int shots = MvcGameConfig.DIFFICULTY_MIN_SHOTS;

        Assert.assertEquals(Difficulty.EASY, Difficulty.forAccuracy(shots, MvcGameConfig.EASY_ACCURACY));
        Assert.assertEquals(Difficulty.EASY, Difficulty.forAccuracy(shots, 0.0));
    }

    @Test
    public void inBetweenIsNormal() {
        double middle = (MvcGameConfig.EASY_ACCURACY + MvcGameConfig.HARD_ACCURACY) / 2;

        Assert.assertEquals(Difficulty.NORMAL, Difficulty.forAccuracy(20, middle));
    }
}

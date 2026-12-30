package cz.cvut.fit.niadp.mvcgame.level;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;

public enum Difficulty {
    EASY("Easy"),
    NORMAL("Normal"),
    HARD("Hard");

    private final String label;

    Difficulty(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    // dynamic difficulty: a player who hits a lot gets harder levels, one who misses a lot gets easier ones
    public static Difficulty forAccuracy(int shotsFired, double accuracy) {
        if (shotsFired < MvcGameConfig.DIFFICULTY_MIN_SHOTS) {
            return NORMAL;
        }
        if (accuracy >= MvcGameConfig.HARD_ACCURACY) {
            return HARD;
        }
        if (accuracy <= MvcGameConfig.EASY_ACCURACY) {
            return EASY;
        }
        return NORMAL;
    }
}

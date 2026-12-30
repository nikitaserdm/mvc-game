package cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;

// HIT: the enemy survived the hit (small mark), KILL: the enemy died (big explosion)
public enum ExplosionType {
    HIT(MvcGameConfig.HIT_EFFECT_LIFETIME_MS),
    KILL(MvcGameConfig.EXPLOSION_LIFETIME_MS);

    private final long lifetimeMs;

    ExplosionType(long lifetimeMs) {
        this.lifetimeMs = lifetimeMs;
    }

    public long getLifetimeMs() {
        return lifetimeMs;
    }
}

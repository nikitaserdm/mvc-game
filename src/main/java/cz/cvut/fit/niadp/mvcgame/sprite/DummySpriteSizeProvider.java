package cz.cvut.fit.niadp.mvcgame.sprite;

import cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects.ExplosionType;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;

// same size for every sprite, for tests
public class DummySpriteSizeProvider implements ISpriteSizeProvider {
    private final Size size;

    public DummySpriteSizeProvider(Size size) {
        this.size = size;
    }

    @Override
    public Size getCannonSize() {
        return size;
    }

    @Override
    public Size getMissileSize() {
        return size;
    }

    @Override
    public Size getEnemySize(EnemyType type) {
        return size;
    }

    @Override
    public Size getEffectSize(ExplosionType type) {
        return size;
    }

    @Override
    public Size getArmorIconSize() {
        return size;
    }
}

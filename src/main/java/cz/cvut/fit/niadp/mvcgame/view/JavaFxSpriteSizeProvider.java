package cz.cvut.fit.niadp.mvcgame.view;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameResources;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects.ExplosionType;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;
import cz.cvut.fit.niadp.mvcgame.sprite.ISpriteSizeProvider;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import javafx.scene.image.Image;

import java.util.HashMap;
import java.util.Map;

public class JavaFxSpriteSizeProvider implements ISpriteSizeProvider {
    private final Map<String, Size> cache = new HashMap<>();

    private JavaFxSpriteSizeProvider() {}

    private static class SingletonHolder {
        private static final JavaFxSpriteSizeProvider INSTANCE = new JavaFxSpriteSizeProvider();
    }

    public static JavaFxSpriteSizeProvider getInstance() {
        return SingletonHolder.INSTANCE;
    }

    @Override
    public Size getCannonSize() {
        return getSize(MvcGameResources.CANNON_RESOURCE);
    }

    @Override
    public Size getMissileSize() {
        return getSize(MvcGameResources.MISSILE_RESOURCE);
    }

    @Override
    public Size getEnemySize(EnemyType type) {
        return getSize(MvcGameResources.ENEMY_RESOURCE_DEFAULT.get(type));
    }

    @Override
    public Size getEffectSize(ExplosionType type) {
        return getSize(MvcGameResources.EXPLOSION_RESOURCE_DEFAULT.get(type));
    }

    @Override
    public Size getArmorIconSize() {
        return getSize(MvcGameResources.ARMOR_ICON_RESOURCE);
    }

    private Size getSize(String resource) {
        return cache.computeIfAbsent(resource, this::load);
    }

    private Size load(String resource) {
        Image image = new Image(resource);
        if (image.isError()) {
            throw new IllegalStateException("Cannot load sprite " + resource, image.getException());
        }
        return new Size((int) Math.round(image.getWidth()), (int) Math.round(image.getHeight()));
    }
}

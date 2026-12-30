package cz.cvut.fit.niadp.mvcgame.config;

import cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects.ExplosionType;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;

import java.util.Map;

public class MvcGameResources {
    public static final String CANNON_RESOURCE = "images/cannon.png";
    public static final String MISSILE_RESOURCE = "images/missile.png";
    public static final String ARMOR_ICON_RESOURCE = "images/armor.png";
    public static final String BACKGROUND_RESOURCE = "images/back.jpg";
    public static final Map<ExplosionType, String> EXPLOSION_RESOURCE_DEFAULT = Map.of(
        ExplosionType.HIT, "images/hit.png",
        ExplosionType.KILL, "images/exploision.png"
    );

    public static final Map<EnemyType, String> ENEMY_RESOURCE_DEFAULT = Map.of(
        EnemyType.ENEMY0, "images/enemy0.png",
        EnemyType.ENEMY1, "images/enemy1.png",
        EnemyType.ENEMY2, "images/enemy2.png",
        // placeholders until the sprites exist
        EnemyType.ENEMY3, "images/enemy2.png",
        EnemyType.ENEMY4, "images/enemy2.png",
        EnemyType.ENEMY5, "images/enemy2.png",
        EnemyType.BOSS, "images/enemy2.png"
    );
}

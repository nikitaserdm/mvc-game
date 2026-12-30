package cz.cvut.fit.niadp.mvcgame.factory.enemies;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.defense.ArmorHandler;
import cz.cvut.fit.niadp.mvcgame.defense.DefenseHandler;
import cz.cvut.fit.niadp.mvcgame.defense.ShieldHandler;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractEnemy;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.Enemy;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.enemies.EnemyType;
import cz.cvut.fit.niadp.mvcgame.proxy.IGameModel;
import cz.cvut.fit.niadp.mvcgame.sprite.ISpriteSizeProvider;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import cz.cvut.fit.niadp.mvcgame.strategy.enemy.*;

public class EnemyFactory implements IEnemyFactory {
    protected final IGameModel model;
    protected final ISpriteSizeProvider spriteSizes;
    private static final double ENEMY0_HP = 3;
    private static final double ENEMY1_HP = 1;
    private static final double ENEMY2_HP = 3;

    public EnemyFactory(IGameModel model, ISpriteSizeProvider spriteSizes) {
        this.model = model;
        this.spriteSizes = spriteSizes;
    }

    @Override
    public AbstractEnemy createEnemy(EnemyType type, Position position) {
        Size size = spriteSizes.getEnemySize(type);
        return switch (type) {
            case ENEMY0 -> new Enemy(position, size, ENEMY0_HP, type, new StaticMovingStrategy());
            // a new chain for every enemy, the shield is used up per enemy
            case ENEMY1 -> new Enemy(position, size, ENEMY1_HP, type, new ZigZagMovingStrategy(),
                    new ShieldHandler(MvcGameConfig.ENEMY1_SHIELD));
            case ENEMY2 -> new Enemy(position, size, ENEMY2_HP, type, new StraightMovingStrategy(),
                    new ArmorHandler(MvcGameConfig.ENEMY2_ARMOR));
            case ENEMY3 -> new Enemy(position, size, MvcGameConfig.ENEMY3_HP, type, new StraightMovingStrategy());
            case ENEMY4 -> new Enemy(position, size, ENEMY1_HP, type, new VerticalMovingStrategy(),
                    new ShieldHandler(MvcGameConfig.ENEMY4_SHIELD));
            case ENEMY5 -> new Enemy(position, size, ENEMY2_HP, type, new SineMovingStrategy(),
                    chain(new ArmorHandler(MvcGameConfig.ENEMY5_ARMOR), new ShieldHandler(MvcGameConfig.ENEMY5_SHIELD)));
            case BOSS -> new Enemy(position, size, MvcGameConfig.BOSS_HP, type, new DiagonalMovingStrategy(),
                    chain(new ArmorHandler(MvcGameConfig.BOSS_ARMOR), new ShieldHandler(MvcGameConfig.BOSS_SHIELD)));
        };
    }

    // links the handlers in the given order, returns the first one
    private static DefenseHandler chain(DefenseHandler first, DefenseHandler second) {
        first.setNext(second);
        return first;
    }
}

package cz.cvut.fit.niadp.mvcgame.visitor;

import cz.cvut.fit.niadp.mvcgame.bridge.IGameGraphics;
import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.config.MvcGameResources;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.*;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects.Explosion;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects.TrajectoryPreview;
import cz.cvut.fit.niadp.mvcgame.sprite.ISpriteSizeProvider;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;

import java.util.List;

public class GameDrawer implements IVisitor {
    protected IGameGraphics gameGraphics;
    // the armor icon is placed by its real size
    private final ISpriteSizeProvider spriteSizes;

    public GameDrawer(ISpriteSizeProvider spriteSizes) {
        this.spriteSizes = spriteSizes;
    }

    public void setGraphicsContext(IGameGraphics gameGraphics) {
        this.gameGraphics = gameGraphics;
    }

    @Override
    public void visit(AbstractCannon cannon) {
        drawGameObject(cannon, MvcGameResources.CANNON_RESOURCE);
    }

    @Override
    public void visit(AbstractMissile missile) {
        drawTrail(missile);
        drawGameObject(missile, MvcGameResources.MISSILE_RESOURCE);
    }

    @Override
    public void visit(Explosion explosion) {
        // draw effect based on type
        drawGameObject(explosion, MvcGameResources.EXPLOSION_RESOURCE_DEFAULT.get(explosion.getType()));
    }

    @Override
    public void visit(TrajectoryPreview preview) {
        if (gameGraphics == null)
            return;

        for (Position point : preview.getPoints()) {
            gameGraphics.drawFilledCircle(point, MvcGameConfig.PREVIEW_DOT_RADIUS, MvcGameConfig.PREVIEW_COLOR);
        }
    }

    @Override
    public void visit(AbstractEnemy enemy) {
        // draw sprite based on enemy type
        String sprite = MvcGameResources.ENEMY_RESOURCE_DEFAULT.get(enemy.getType());
        if (gameGraphics != null) {
            if (enemy.isFacingRight()) {
                gameGraphics.drawImageFlipped(sprite, enemy.getPosition());
            } else {
                gameGraphics.drawImage(sprite, enemy.getPosition());
            }
        }
        drawHpBar(enemy);
        drawShieldBar(enemy);
        drawArmorIcon(enemy);
    }

    @Override
    public void visit(AbstractPanel panel) {
        drawPanel(panel);
    }

    // helper methods
    protected void drawGameObject(GameObject gameObject, String resource) {
        if (gameGraphics != null)
            gameGraphics.drawImage(resource, gameObject.getPosition());
    }

    // dots on the missile's centre, smaller the older they are
    protected void drawTrail(AbstractMissile missile) {
        if (gameGraphics == null)
            return;

        List<Position> trail = missile.getTrail();
        for (int i = 0; i < trail.size(); i++) {
            Position center = new Position(
                    trail.get(i).getX() + missile.getSize().width() / 2,
                    trail.get(i).getY() + missile.getSize().height() / 2);
            int radius = Math.max(1, MvcGameConfig.TRAIL_MAX_RADIUS * (i + 1) / trail.size());
            gameGraphics.drawFilledCircle(center, radius, MvcGameConfig.TRAIL_COLOR);
        }
    }

    protected void drawHpBar(AbstractEnemy enemy) {
        if (gameGraphics == null)
            return;

        Position leftTop = new Position(
                enemy.getPosition().getX(),
                enemy.getPosition().getY() - MvcGameConfig.HP_BAR_OFFSET_Y - MvcGameConfig.HP_BAR_HEIGHT);
        Position rightBottom = new Position(
                leftTop.getX() + MvcGameConfig.HP_BAR_WIDTH,
                leftTop.getY() + MvcGameConfig.HP_BAR_HEIGHT);

        double fraction = enemy.getMaxHp() > 0 ? enemy.getHp() / enemy.getMaxHp() : 0;
        fraction = Math.max(0, Math.min(1, fraction));
        int filledWidth = (int) Math.round(MvcGameConfig.HP_BAR_WIDTH * fraction);

        // background, then the remaining hp, then the outline
        gameGraphics.drawFilledRectangle(leftTop, rightBottom, MvcGameConfig.HP_BAR_BACKGROUND);
        gameGraphics.drawFilledRectangle(
                leftTop,
                new Position(leftTop.getX() + filledWidth, rightBottom.getY()),
                MvcGameConfig.HP_BAR_FILL);
        gameGraphics.drawRectangle(leftTop, rightBottom);
    }

    // armored enemies get an icon right of the hp bar, its centre on the middle of the bar
    protected void drawArmorIcon(AbstractEnemy enemy) {
        if (gameGraphics == null || !enemy.hasArmor())
            return;

        Size icon = spriteSizes.getArmorIconSize();
        int barCenterY = enemy.getPosition().getY() - MvcGameConfig.HP_BAR_OFFSET_Y - MvcGameConfig.HP_BAR_HEIGHT / 2;
        gameGraphics.drawImage(MvcGameResources.ARMOR_ICON_RESOURCE, new Position(
                enemy.getPosition().getX() + MvcGameConfig.HP_BAR_WIDTH,
                barCenterY - icon.height() / 2));
    }

    // only enemies with a shield get one, it sits right above the hp bar
    protected void drawShieldBar(AbstractEnemy enemy) {
        if (gameGraphics == null || enemy.getMaxShield() <= 0)
            return;

        Position leftTop = new Position(
                enemy.getPosition().getX(),
                enemy.getPosition().getY() - MvcGameConfig.HP_BAR_OFFSET_Y - 2 * MvcGameConfig.HP_BAR_HEIGHT);
        Position rightBottom = new Position(
                leftTop.getX() + MvcGameConfig.HP_BAR_WIDTH,
                leftTop.getY() + MvcGameConfig.HP_BAR_HEIGHT);

        double fraction = Math.max(0, Math.min(1, enemy.getShield() / enemy.getMaxShield()));
        int filledWidth = (int) Math.round(MvcGameConfig.HP_BAR_WIDTH * fraction);

        gameGraphics.drawFilledRectangle(leftTop, rightBottom, MvcGameConfig.SHIELD_BAR_BACKGROUND);
        gameGraphics.drawFilledRectangle(
                leftTop,
                new Position(leftTop.getX() + filledWidth, rightBottom.getY()),
                MvcGameConfig.SHIELD_BAR_FILL);
        gameGraphics.drawRectangle(leftTop, rightBottom);
    }

    private void drawPanel(AbstractPanel panel) {
        if (gameGraphics == null)
            return;

        // a panel with no lines (an expired notification) is not drawn
        if (panel.getLines().isEmpty())
            return;

        Position leftTop = panel.getPosition();
        Size size = panel.getSize();
        Position rightBottom = new Position(leftTop.getX() + size.width(), leftTop.getY() + size.height());
        gameGraphics.drawFilledRectangle(leftTop, rightBottom, MvcGameConfig.PANEL_BACKGROUND);
        gameGraphics.drawRectangle(leftTop, rightBottom);

        // draw the text lines
        List<String> lines = panel.getLines();
        for (int i = 0; i < lines.size(); i++) {
            Position textPosition = new Position(
                    leftTop.getX() + MvcGameConfig.PANEL_PADDING,
                    leftTop.getY() + MvcGameConfig.PANEL_PADDING + (i + 1) * MvcGameConfig.PANEL_LINE_HEIGHT);
            gameGraphics.drawText(lines.get(i), textPosition);
        }
    }
}


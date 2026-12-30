package cz.cvut.fit.niadp.mvcgame.bridge;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

import java.util.HashMap;
import java.util.Map;

public class JavaFxGraphics  implements IGameGraphicsImplementor {
    
    private final GraphicsContext graphicsContext;
    // image cache: each sprite is loaded from disk once and reused, not reloaded on every frame
    private final Map<String, Image> images = new HashMap<>();

    public JavaFxGraphics(GraphicsContext graphicsContext) {
        this.graphicsContext = graphicsContext;
    }

    @Override
    public void drawImage(String path, Position position) {
        Image image = images.computeIfAbsent(path, Image::new);
        graphicsContext.drawImage(image, position.getX(), position.getY());
    }

    @Override
    public void drawImageFlipped(String path, Position position) {
        Image image = images.computeIfAbsent(path, Image::new);
        // a negative width mirrors the image, so start at the right edge
        graphicsContext.drawImage(image, position.getX() + image.getWidth(), position.getY(),
                -image.getWidth(), image.getHeight());
    }

    @Override
    public void drawText(String text, Position position) {
        graphicsContext.fillText(text, position.getX(), position.getY());
    }

    @Override
    public void drawLine(Position startPosition, Position endPosition) {
        graphicsContext.strokeLine(startPosition.getX(), startPosition.getY(), endPosition.getX(), endPosition.getY());
    }

    @Override
    public void fillRectangle(Position leftTop, Position rightBottom, GameColor color) {
        Paint previousFill = graphicsContext.getFill();
        graphicsContext.setFill(toJavaFxColor(color));
        graphicsContext.fillRect(leftTop.getX(), leftTop.getY(),
            rightBottom.getX() - leftTop.getX(), rightBottom.getY() - leftTop.getY());
        // restore, so later drawText calls keep their colour
        graphicsContext.setFill(previousFill);
    }

    @Override
    public void fillCircle(Position center, int radius, GameColor color) {
        Paint previousFill = graphicsContext.getFill();
        graphicsContext.setFill(toJavaFxColor(color));
        graphicsContext.fillOval(center.getX() - radius, center.getY() - radius, 2 * radius, 2 * radius);
        graphicsContext.setFill(previousFill);
    }

    private Color toJavaFxColor(GameColor color) {
        return switch (color) {
            case RED -> Color.RED;
            case GREEN -> Color.GREEN;
            case LIGHT_GRAY -> Color.LIGHTGRAY;
            case DARK_GRAY -> Color.DARKGRAY;
            case ORANGE -> Color.ORANGE;
            case BLUE -> Color.DODGERBLUE;
        };
    }

    @Override
    public void clear() {
        graphicsContext.clearRect(MvcGameConfig.MIN_X, MvcGameConfig.MIN_Y, MvcGameConfig.MAX_X, MvcGameConfig.MAX_Y);
    }

}

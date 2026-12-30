package cz.cvut.fit.niadp.mvcgame.bridge;

import cz.cvut.fit.niadp.mvcgame.model.Position;

public interface IGameGraphics {
    void drawImage(String path, Position position);

    // the image mirrored left to right
    void drawImageFlipped(String path, Position position);
    void drawText(String text, Position position);
    void drawRectangle(Position leftTop, Position rightBottom);
    void clear();
    void drawFilledRectangle(Position leftTop, Position rightBottom, GameColor fill);
    void drawFilledCircle(Position center, int radius, GameColor fill);
}

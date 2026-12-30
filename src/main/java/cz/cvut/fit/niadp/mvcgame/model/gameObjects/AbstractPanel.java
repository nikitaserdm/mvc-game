package cz.cvut.fit.niadp.mvcgame.model.gameObjects;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import cz.cvut.fit.niadp.mvcgame.visitor.IVisitor;

import java.util.List;

public abstract class AbstractPanel extends GameObject {

    protected AbstractPanel(Position position) {
        super(position, new Size(MvcGameConfig.PANEL_WIDTH, 0));
    }

    @Override
    public void accept(IVisitor visitor) {
        visitor.visit(this);
    }

    // the height depends on how many lines the panel has right now
    @Override
    public Size getSize() {
        int height = getLines().size() * MvcGameConfig.PANEL_LINE_HEIGHT + 2 * MvcGameConfig.PANEL_PADDING;
        return new Size(MvcGameConfig.PANEL_WIDTH, height);
    }

    // the text is built from current data each time it is asked for
    public abstract List<String> getLines();
}

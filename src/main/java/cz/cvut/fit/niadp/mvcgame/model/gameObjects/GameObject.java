package cz.cvut.fit.niadp.mvcgame.model.gameObjects;

import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.Vector;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import cz.cvut.fit.niadp.mvcgame.visitor.IVisitable;

public abstract class GameObject implements IVisitable {
    protected Position position;
    protected final Size size;

    protected GameObject(Position position, Size size) {
        this.position = position;
        this.size = size;
    }

    public void move(Vector vector){
        position.add(vector);
    }

    public Position getPosition(){
        return position;
    }

    public Size getSize(){
        return size;
    }

    // the middle of the sprite
    public Position getCenter(){
        return new Position(position.getX() + getSize().width() / 2, position.getY() + getSize().height() / 2);
    }

    public boolean isInBonds(){
        return getPosition().isInBounds();
    }

}

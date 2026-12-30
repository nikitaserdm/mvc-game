package cz.cvut.fit.niadp.mvcgame.model;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;

public class Position {
    private int dimX = 0;
	private int dimY = 0;
	
	public Position() {
	}

	public Position(int posX, int posY) {
		this.dimX = posX;
		this.dimY = posY;
	}

	public int getX() {
		return dimX;
	}
    
    public int getY() {
		return dimY;
	}
    
    public void setY(int y) {
		this.dimY = y;
	}
    
    public void setX(int x) {
		this.dimX = x;
	}

	public boolean isInBounds() {
		return dimX <= MvcGameConfig.MAX_X && dimX >= MvcGameConfig.MIN_X
			&& dimY <= MvcGameConfig.MAX_Y && dimY >= MvcGameConfig.MIN_Y;
	}

	public void add(Vector vector){
        setX(getX() + vector.getDX());
        setY(getY() + vector.getDY());
    }
}
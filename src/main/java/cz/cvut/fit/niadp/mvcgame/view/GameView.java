package cz.cvut.fit.niadp.mvcgame.view;

import cz.cvut.fit.niadp.mvcgame.bridge.IGameGraphics;
import cz.cvut.fit.niadp.mvcgame.config.MvcGameResources;
import cz.cvut.fit.niadp.mvcgame.controller.GameController;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.observer.IObserver;
import cz.cvut.fit.niadp.mvcgame.proxy.IGameModel;
import cz.cvut.fit.niadp.mvcgame.visitor.GameDrawer;

public class GameView implements IObserver{
    private final IGameModel model;
    private final GameController controller;
    private IGameGraphics gameGraphics;
    protected GameDrawer gameDrawer;

    public GameView(IGameModel model){
        this.model = model;
        this.controller = new GameController(model);
        this.model.registerObserver(this);
        this.gameDrawer = new GameDrawer(JavaFxSpriteSizeProvider.getInstance());
    }

    public GameController getController(){
        return controller;
    }

    public void render() {
        if(gameGraphics != null) {
            gameGraphics.clear();
            // Background first, so it is always under the game objects
            gameGraphics.drawImage(MvcGameResources.BACKGROUND_RESOURCE, new Position(0, 0));
            model.getGameObjects().forEach(gameObject -> gameObject.accept(gameDrawer));
        }
    }

    public void setGraphicsContext(IGameGraphics gameGraphics){
        this.gameGraphics = gameGraphics;
        this.gameDrawer.setGraphicsContext(gameGraphics);
        this.render();
    }

    @Override
    public void update(){
        render();
    }
}

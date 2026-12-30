package cz.cvut.fit.niadp.mvcgame;

import cz.cvut.fit.niadp.mvcgame.bridge.IGameGraphics;
import cz.cvut.fit.niadp.mvcgame.collision.BoxCollisionDetector;
import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.controller.GameController;
import cz.cvut.fit.niadp.mvcgame.level.LevelBuilder;
import cz.cvut.fit.niadp.mvcgame.level.LevelDirector;
import cz.cvut.fit.niadp.mvcgame.memento.CareTaker;
import cz.cvut.fit.niadp.mvcgame.model.GameModel;
import cz.cvut.fit.niadp.mvcgame.proxy.GameModelProxy;
import cz.cvut.fit.niadp.mvcgame.proxy.IGameModel;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.RealMovingStrategy;
import cz.cvut.fit.niadp.mvcgame.view.GameView;
import cz.cvut.fit.niadp.mvcgame.view.JavaFxSpriteSizeProvider;

import java.util.List;

public class MvcGame {
    private IGameModel model;
    private GameController controller;
    private GameView view;

    public void init() {
        model = new GameModelProxy(new GameModel(new RealMovingStrategy(), new BoxCollisionDetector(), JavaFxSpriteSizeProvider.getInstance(),
                new LevelDirector(new LevelBuilder())));
        view = new GameView(model);
        controller = view.getController();
        CareTaker.getInstance().setModel(model);
    }

    // controller method to process pressed keys
    public void processPressedKeys(List<String> pressedKeysCodes) {
        controller.processPressedKeys(pressedKeysCodes);
    }

    // getters and setters
    public String getWindowTitle() {
        return "The NI-ADP MvcGame";
    }

    public int getWindowWidth() {
        return MvcGameConfig.MAX_X;
    }

    public int getWindowHeight() {
        return MvcGameConfig.MAX_Y;
    }

    public void setGraphicsContext(IGameGraphics gameGraphics) {
        view.setGraphicsContext(gameGraphics);
    }
}
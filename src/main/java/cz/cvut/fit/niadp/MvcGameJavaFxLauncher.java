package cz.cvut.fit.niadp;

import cz.cvut.fit.niadp.mvcgame.MvcGame;
import cz.cvut.fit.niadp.mvcgame.bridge.GameGraphics;
import cz.cvut.fit.niadp.mvcgame.bridge.IGameGraphics;
import cz.cvut.fit.niadp.mvcgame.bridge.JavaFxGraphics;
import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.config.MvcGameKeys;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.ArrayList;

public class MvcGameJavaFxLauncher extends Application {

    private static final MvcGame theMvcGame = new MvcGame();
    // space taken by the window's title bar, it is not part of the scene
    private static final int WINDOW_TITLE_BAR_HEIGHT = 40;

    @Override
    public void init() {
        theMvcGame.init();
    }

    @Override
    public void start(Stage stage) {
        String winTitle = theMvcGame.getWindowTitle();
        int winWidth = theMvcGame.getWindowWidth();
        int winHeigth = theMvcGame.getWindowHeight();
        stage.setTitle( winTitle );
        boolean fullscreen = MvcGameConfig.FULLSCREEN;
        Rectangle2D area = fullscreen ? Screen.getPrimary().getBounds() : getWindowedArea();
        // scale the drawing to fit the area, game coordinates stay the same
        double scale = Math.min(area.getWidth() / winWidth, area.getHeight() / winHeigth);
        if (!fullscreen) {
            // a normal window is never scaled up
            scale = Math.min(1.0, scale);
        }
        Group root = new Group();
        root.getTransforms().add(new Scale(scale, scale, 0, 0));
        Scene theScene;
        if (fullscreen) {
            // borderless window over the whole screen, game (0, 0) is the top-left corner of the display
            stage.initStyle(StageStyle.UNDECORATED);
            stage.setX(area.getMinX());
            stage.setY(area.getMinY());
            theScene = new Scene( root, area.getWidth(), area.getHeight(), Color.BLACK );
        } else {
            theScene = new Scene( root, winWidth * scale, winHeigth * scale, Color.BLACK );
        }
        stage.setScene( theScene );
        // the canvas is transparent, so the playfield needs its own background
        root.getChildren().add( new Rectangle( winWidth, winHeigth, Color.WHITE ) );
        Canvas canvas = new Canvas( winWidth, winHeigth );
        root.getChildren().add( canvas );
        GraphicsContext gc = canvas.getGraphicsContext2D();
        IGameGraphics gameGraphics = new GameGraphics(new JavaFxGraphics(gc));
        ArrayList<String> pressedKeysCodes = new ArrayList<>();
        theScene.setOnKeyPressed(
                e -> {
                    String code = keyCode(e);
                    // only add once... prevent duplicates
                    if (!pressedKeysCodes.contains(code))
                        pressedKeysCodes.add(code);
                }
        );
        theScene.setOnKeyReleased(
                e -> {
                    String code = keyCode(e);
                    pressedKeysCodes.remove( code );
                }
        );
        // the game-loop
        theMvcGame.setGraphicsContext(gameGraphics);
        new AnimationTimer() {
            public void handle(long currentNanoTime) {
                theMvcGame.processPressedKeys(pressedKeysCodes);
                //theMvcGame.update();
                //theMvcGame.render(gc);
            }
        }.start();
        stage.show();
    }

    // key name, with the "CTRL+" prefix when Ctrl is held (so Ctrl+S and S are different keys)
    private static String keyCode(KeyEvent e) {
        String code = e.getCode().toString();
        return e.isControlDown() ? MvcGameKeys.CTRL_PREFIX + code : code;
    }

    // space a normal window can use: the screen without the taskbar and the window's title bar
    private Rectangle2D getWindowedArea() {
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        return new Rectangle2D(screen.getMinX(), screen.getMinY(),
                screen.getWidth(), screen.getHeight() - WINDOW_TITLE_BAR_HEIGHT);
    }

    public static void main(String[] args) {
        launch();
    }

}
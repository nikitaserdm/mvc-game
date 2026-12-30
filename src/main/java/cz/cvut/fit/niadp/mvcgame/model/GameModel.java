package cz.cvut.fit.niadp.mvcgame.model;

import cz.cvut.fit.niadp.mvcgame.collision.BoxCollisionDetector;
import cz.cvut.fit.niadp.mvcgame.collision.ICollisionDetector;
import cz.cvut.fit.niadp.mvcgame.command.AbstractGameCommand;
import cz.cvut.fit.niadp.mvcgame.config.MvcGameConfig;
import cz.cvut.fit.niadp.mvcgame.factory.effects.EffectFactory;
import cz.cvut.fit.niadp.mvcgame.factory.effects.IEffectFactory;
import cz.cvut.fit.niadp.mvcgame.factory.enemies.EnemyFactory;
import cz.cvut.fit.niadp.mvcgame.factory.enemies.IEnemyFactory;
import cz.cvut.fit.niadp.mvcgame.factory.familyA.GameObjectsFactoryA;
import cz.cvut.fit.niadp.mvcgame.factory.familyA.IGameObjectsFactory;
import cz.cvut.fit.niadp.mvcgame.factory.panels.IPanelFactory;
import cz.cvut.fit.niadp.mvcgame.factory.panels.PanelFactory;
import cz.cvut.fit.niadp.mvcgame.level.Difficulty;
import cz.cvut.fit.niadp.mvcgame.level.Level;
import cz.cvut.fit.niadp.mvcgame.level.LevelBuilder;
import cz.cvut.fit.niadp.mvcgame.level.LevelDirector;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.*;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects.Explosion;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects.ExplosionType;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.effects.TrajectoryPreview;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.panels.NotificationPanel;
import cz.cvut.fit.niadp.mvcgame.model.stats.GameStats;
import cz.cvut.fit.niadp.mvcgame.observer.GameOverReason;
import cz.cvut.fit.niadp.mvcgame.observer.IGameEventListener;
import cz.cvut.fit.niadp.mvcgame.observer.IObserver;
import cz.cvut.fit.niadp.mvcgame.proxy.IGameModel;
import cz.cvut.fit.niadp.mvcgame.sprite.DummySpriteSizeProvider;
import cz.cvut.fit.niadp.mvcgame.sprite.ISpriteSizeProvider;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;
import cz.cvut.fit.niadp.mvcgame.state.IShootingMode;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.IMovingStrategy;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.RandomMovingStrategy;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.RealMovingStrategy;
import cz.cvut.fit.niadp.mvcgame.strategy.missile.SimpleMovingStrategy;

import java.util.*;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Consumer;

public class GameModel implements IGameModel{
    // game objects
    private final AbstractCannon cannon;
    private final Set<AbstractMissile> missiles;
    private final Set<AbstractEnemy> enemies;
    private final TrajectoryPreview trajectoryPreview;
    // hit effects, purely visual
    private final Set<Explosion> explosions;

    // panels
    private final List<AbstractPanel> panels;
    private int activePanelIndex = 0;
    // not in the list above (P does not cycle to it), it is always drawn on top
    private final NotificationPanel notificationPanel;

    // factories
    private IGameObjectsFactory factory;
    private IEnemyFactory enemyFactory;
    private IEffectFactory effectFactory;
    private IPanelFactory panelFactory;

    // injected dependencies
    private final ICollisionDetector collisionDetector;
    private final LevelDirector levelDirector;

    // the level being played, it holds the number and the name
    private Level currentLevel;
    // why the level is lost, null while it is not; cleared when a level starts
    private GameOverReason gameOverReason;

    // strategy pattern
    protected IMovingStrategy movingStrategy;

    // observer pattern
    private final Set<IObserver> observers;
    private final List<IGameEventListener> eventListeners;
    private final GameStats gameStats;

    // command pattern
    protected final Queue<AbstractGameCommand> unexecutedCommands;
    protected final Stack<AbstractGameCommand> executedCommands;

    // default constructor, for testing purposes
    public GameModel(){
        this(
                new SimpleMovingStrategy(),
                new BoxCollisionDetector(),
                new DummySpriteSizeProvider(new Size(1, 1)),
                new LevelDirector(new LevelBuilder()));
    }

    // constructor with dependency injection
    public GameModel(IMovingStrategy movingStrategy, ICollisionDetector collisionDetector, ISpriteSizeProvider spriteSizes, LevelDirector levelDirector){
        // injections
        this.movingStrategy = movingStrategy;
        this.collisionDetector = collisionDetector;
        this.levelDirector = levelDirector;

        // factories
        factory = new GameObjectsFactoryA(this, spriteSizes);
        enemyFactory = new EnemyFactory(this, spriteSizes);
        effectFactory = new EffectFactory(spriteSizes);
        panelFactory = new PanelFactory();

        // observer pattern, gameStats listen to the model's events
        observers = new HashSet<>();
        eventListeners = new ArrayList<>();
        gameStats = new GameStats();
        registerEventListener(gameStats);
        fireEvent(listener -> listener.onMovingStrategyChanged(this.movingStrategy));

        // game objects
        cannon = factory.createCannon();
        enemies = new HashSet<>();
        missiles = new HashSet<>();
        explosions = new HashSet<>();
        trajectoryPreview = new TrajectoryPreview(cannon, () -> this.movingStrategy, spriteSizes.getMissileSize());

        // panels, they read the stats and the game objects
        panels = new ArrayList<>();
        panels.add(panelFactory.createGameInfoPanel(
                gameStats, cannon, Collections.unmodifiableSet(enemies), Collections.unmodifiableSet(missiles),
                this::getCurrentLevel));
        panels.add(panelFactory.createControlsPanel());
        // notification listens to the model's events
        notificationPanel = panelFactory.createNotificationPanel();
        registerEventListener(notificationPanel);

        // command pattern
        unexecutedCommands = new LinkedBlockingQueue<>();
        executedCommands = new Stack<>();

        // everything above must exist first, the level fills the cannon and the enemies
        startLevel(1);
    }

    // levels
    public Level getCurrentLevel() {
        return currentLevel;
    }

    // replaces the enemies, places the cannon and gives it the level's ammo
    public void startLevel(int number) {
        // missiles and effects of the old level must not fly into the new one (the kill explosion may finish, it is only visual)
        missiles.clear();
        explosions.clear();
        // dynamic difficulty: how the player shot so far decides how hard the new level is
        Difficulty difficulty = Difficulty.forAccuracy(gameStats.getShotsFired(), gameStats.getAccuracy());
        Level level = levelDirector.buildLevel(number, difficulty);
        currentLevel = level;
        Position cannonPosition = level.getCannonPosition();
        cannon.getPosition().setX(cannonPosition.getX());
        cannon.getPosition().setY(cannonPosition.getY());
        cannon.setAmmo(level.getAmmo());
        enemies.clear();
        level.getEnemies().forEach(spawn -> enemies.add(enemyFactory.createEnemy(spawn.type(), spawn.toPosition())));
        // undo must not jump back into the previous level
        executedCommands.clear();
        gameOverReason = null;
        fireEvent(listener -> listener.onLevelStarted(level));
        notifyObservers();
    }

    // R key: the same level again with fresh enemies and ammo, the stats stay
    @Override
    public void restartLevel() {
        explosions.clear();
        startLevel(currentLevel.getNumber());
    }

    // the level is lost when the ammo is gone and nothing is flying, or when no enemy is left to hit
    private void checkGameOver() {
        if (isGameOver()) {
            return;
        }
        if (enemies.isEmpty()) {
            // a normal win already started the next level, so an empty set here means they got away
            endGame(GameOverReason.ENEMIES_ESCAPED);
        } else if (cannon.getAmmo() == 0 && missiles.isEmpty()) {
            endGame(GameOverReason.OUT_OF_AMMO);
        }
    }

    private void endGame(GameOverReason reason) {
        gameOverReason = reason;
        fireEvent(listener -> listener.onGameOver(reason));
    }

    public boolean isGameOver() {
        return gameOverReason != null;
    }

    public void update() {
        notificationPanel.update();
        moveMissiles();
        moveEnemies();
        checkCollisions();
        destroyEnemies();
        checkGameOver();
        destroyExplosions();
        executeCommands();
        notifyObservers();
    }

    // game events
    public void registerEventListener(IGameEventListener listener) {
        eventListeners.add(listener);
    }

    private void fireEvent(Consumer<IGameEventListener> event) {
        eventListeners.forEach(event);
    }

    // panels
    public AbstractPanel getActivePanel() {
        return panels.get(activePanelIndex);
    }

    @Override
    public void nextPanel() {
        activePanelIndex = (activePanelIndex + 1) % panels.size();
        notifyObservers();
    }

    // collision detection
    private void checkCollisions(){
        List<AbstractMissile> missilesToRemove = new ArrayList<>();
        for(AbstractMissile missile : missiles){
            for(AbstractEnemy enemy : enemies){
                if(collisionDetector.collides(missile, enemy)){
                    missilesToRemove.add(missile);
                    boolean wasAlive = enemy.isAlive();
                    // the missile's damage is negative in the config, a hit is a positive amount
                    enemy.takeHit(-missile.getDamage());
                    fireEvent(IGameEventListener::onEnemyHit);
                    // enemy stays in the set until destroyEnemies, so only the killing hit counts
                    if (wasAlive && !enemy.isAlive()) {
                        fireEvent(IGameEventListener::onEnemyKilled);
                        // a kill: big explosion on the enemy
                        explosions.add(effectFactory.createExplosion(ExplosionType.KILL, enemy.getCenter()));
                    } else if (enemy.isAlive()) {
                        // enemy survived: small mark where the missile hit
                        explosions.add(effectFactory.createExplosion(ExplosionType.HIT, missile.getCenter()));
                    }
                    // a hit on an enemy that is already dead (same frame) shows nothing new
                    // break loop for this missile, as it can only hit one enemy at a time
                    // todo: maybe add a misile type that can pierce through enemies, but for now, just break
                    break;
                }
            }
        }
        missilesToRemove.forEach(missiles::remove);
    }

    // explosions
    protected void destroyExplosions(){
        explosions.removeIf(Explosion::isExpired);
    }

    // command pattern
    private void executeCommands(){
        while (!unexecutedCommands.isEmpty()) {
            AbstractGameCommand command = unexecutedCommands.poll().doExecute();
            if (command.isUndoable()) {
                executedCommands.push(command);
            }
        }
    }

    // missiles
    protected void moveMissiles(){
        missiles.forEach(AbstractMissile::move);
        destroyMissiles();
    }
    protected void destroyMissiles(){
        missiles.stream().filter(missile ->
            !missile.isInBonds()
        )
        .toList().forEach(missiles::remove);
    }
    public Set<AbstractMissile> getMissiles(){
        return missiles;
    }

    public IMovingStrategy getMovingStrategy(){
        return movingStrategy;
    }
    public void toggleMovingStrategy(){
        movingStrategy = movingStrategy.getNextStrategy(this);
        fireEvent(listener -> listener.onMovingStrategyChanged(movingStrategy));
    }
    public IMovingStrategy getNextMovingStrategy(SimpleMovingStrategy strategy){ return new RandomMovingStrategy(); }
    public IMovingStrategy getNextMovingStrategy(RandomMovingStrategy strategy){ return new RealMovingStrategy(); }
    public IMovingStrategy getNextMovingStrategy(RealMovingStrategy strategy){ return new SimpleMovingStrategy();}

    // enemies
    protected void moveEnemies(){
        enemies.forEach(AbstractEnemy::move);
    }

    protected void destroyEnemies(){
        boolean killedAny = enemies.stream().anyMatch(enemy -> !enemy.isAlive());
        enemies.stream().filter(enemy ->
            // remove dead enemies
            !enemy.isAlive()
            // remove out of bounds enemies
            || !enemy.isInBonds()
        )
        .toList().forEach(enemies::remove);
        // enemies that only left the screen do not count
        if (killedAny && enemies.isEmpty()) {
            fireEvent(IGameEventListener::onAllEnemiesKilled);
            // levels never end
            startLevel(currentLevel.getNumber() + 1);
        }
    }
    public Set<AbstractEnemy> getEnemies(){ return enemies; }

    // cannon
    public Position getCannonPosition(){
        return cannon.getPosition();
    }

    public void moveCannonUp(){
        cannon.moveUp();
        notifyObservers();
    }
    public void moveCannonDown(){
        cannon.moveDown();
        notifyObservers();
    }

    public void aimCannonUp() {
        cannon.aimUp();
        notifyObservers();
    }
    public void aimCannonDown() {
        cannon.aimDown();
        notifyObservers();
    }
    public void cannonPowerUp() {
        cannon.powerUp();
        if (cannon.getPower() >= MvcGameConfig.POWER_MAX) {
            fireEvent(listener -> listener.onPowerLimitReached(true));
        }
        notifyObservers();
    }
    public void cannonPowerDown() {
        cannon.powerDown();
        if (cannon.getPower() <= MvcGameConfig.POWER_MIN) {
            fireEvent(listener -> listener.onPowerLimitReached(false));
        }
        notifyObservers();
    }

    public void cannonShoot(){
        List<AbstractMissile> newMissiles = cannon.shoot();
        missiles.addAll(newMissiles);
        newMissiles.forEach(missile -> fireEvent(IGameEventListener::onMissileFired));
        // a shot after game over only reminds the player (same event, the message is shown again)
        if (isGameOver()) {
            fireEvent(listener -> listener.onGameOver(gameOverReason));
        }
        notifyObservers();
    }
    public void toggleShootingMode(){
        cannon.toggleShootingMode();
    }


    // game objects
    public Set<GameObject> getGameObjects(){
        var gameObjects = new HashSet<GameObject>(missiles);
        gameObjects.add(cannon);
        gameObjects.addAll(enemies);
        gameObjects.addAll(explosions);
        // todo: the preview is always on, add a toggle (key + flag) if we want to disable it
        gameObjects.add(trajectoryPreview);
        gameObjects.add(getActivePanel());
        gameObjects.add(notificationPanel);
        return gameObjects;
    }

    // observer pattern
    @Override
    public void registerObserver(IObserver observer) {
        observers.add(observer);
    }

    @Override
    public void unregisterObserver(IObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
       observers.forEach(IObserver::update);
    }

    // memento pattern
    private static class Memento{
        private int cannonPositionX;
        private int cannonPositionY;
        private double cannonAngle;
        private int cannonPower;
        // shooting modes and moving strategies are replaced, not changed, so keeping the reference is enough
        private IShootingMode shootingMode;
        private IMovingStrategy movingStrategy;
        // game snapshot
    }
    public Object createMemento(){
        Memento gameModelSnapshot = new Memento();
        gameModelSnapshot.cannonPositionX = cannon.getPosition().getX();
        gameModelSnapshot.cannonPositionY = cannon.getPosition().getY();
        gameModelSnapshot.cannonAngle = cannon.getAngle();
        gameModelSnapshot.cannonPower = cannon.getPower();
        gameModelSnapshot.shootingMode = cannon.getShootingMode();
        gameModelSnapshot.movingStrategy = movingStrategy;
        return gameModelSnapshot;
    }
    public void setMemento(Object memento){
        Memento gameModelSnapshot = (Memento)memento;
        cannon.getPosition().setX(gameModelSnapshot.cannonPositionX);
        cannon.getPosition().setY(gameModelSnapshot.cannonPositionY);
        cannon.setAngle(gameModelSnapshot.cannonAngle);
        cannon.setPower(gameModelSnapshot.cannonPower);
        cannon.setShootingMode(gameModelSnapshot.shootingMode);
        movingStrategy = gameModelSnapshot.movingStrategy;
        // keep the stats in sync with the restored strategy
        fireEvent(listener -> listener.onMovingStrategyChanged(movingStrategy));
    }

    // full snapshot (S/X keys): the memento above plus enemies, missiles and stats
    private record MissileState(AbstractMissile copy, long age) {}

    private static class Snapshot {
        private Memento base;
        private List<AbstractEnemy> enemies;
        private List<MissileState> missiles;
        private GameStats.Snapshot stats;
        // the level is immutable, so the reference is enough
        private Level level;
        private int ammo;
    }
    @Override
    public Object createSnapshot(){
        Snapshot snapshot = new Snapshot();
        snapshot.base = (Memento) createMemento();
        // copies, so later changes in the game do not touch the snapshot
        snapshot.enemies = enemies.stream().map(AbstractEnemy::copy).toList();
        snapshot.missiles = missiles.stream().map(m -> new MissileState(m.copy(), m.getAge())).toList();
        snapshot.stats = gameStats.createSnapshot();
        snapshot.level = currentLevel;
        snapshot.ammo = cannon.getAmmo();
        fireEvent(IGameEventListener::onSnapshotSaved);
        return snapshot;
    }
    @Override
    public void restoreSnapshot(Object snapshotObject){
        Snapshot snapshot = (Snapshot) snapshotObject;
        gameStats.restoreSnapshot(snapshot.stats);
        currentLevel = snapshot.level;
        cannon.setAmmo(snapshot.ammo);
        // the next update checks the restored state again
        gameOverReason = null;
        // the sets are kept (the panels read them), only the content is replaced
        enemies.clear();
        snapshot.enemies.forEach(e -> enemies.add(e.copy()));
        // explosions are only visual, they are not saved
        explosions.clear();
        missiles.clear();
        snapshot.missiles.forEach(state -> {
            AbstractMissile missile = state.copy().copy();
            // the copy keeps counting from the saved age, not from the time it was saved
            missile.setAge(state.age());
            missiles.add(missile);
        });
        // cannon and strategy last, it also sends the strategy event
        setMemento(snapshot.base);
        fireEvent(IGameEventListener::onSnapshotLoaded);
        notifyObservers();
    }

    // command pattern
    @Override
    public void registerCommand(AbstractGameCommand command) {
        unexecutedCommands.add(command);
    }

    @Override
    public void undoLastCommand() {
        if(!executedCommands.isEmpty()){
            executedCommands.pop().unExecute();
            notifyObservers();
        }
    }
}

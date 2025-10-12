package ru.mipt.bit.platformer;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.GridPoint2;


import static com.badlogic.gdx.Input.Keys.*;
import static com.badlogic.gdx.math.MathUtils.isEqual;
import static ru.mipt.bit.platformer.util.GdxGameUtils.*;

public class GameDesktopLauncher implements ApplicationListener {

    private Batch batch;

    private Field field;

    private MovableEntity tank;
    private EntityRenderer tankRenderer;

    private Entity tree;
    private EntityRenderer treeRenderer;

    private static final float TANK_MOVEMENT_SPEED = 0.4f;
    private static final GridPoint2 TREE_POSITION = new GridPoint2(1, 3);
    private static final GridPoint2 TANK_START_POSITION = new GridPoint2(1, 1);

    private InputHandler inputHandler;

    @Override
    public void create() {
        batch = new SpriteBatch();

        field = new Field("level.tmx", batch);

        tank = new MovableEntity(TANK_START_POSITION, TANK_MOVEMENT_SPEED);
        tankRenderer = new EntityRenderer(tank, "images/tank_blue.png");

        tree = new Entity(TREE_POSITION);
        treeRenderer = new EntityRenderer(tree, "images/greenTree.png");
        moveRectangleAtTileCenter(field.getGroundLayer(), treeRenderer.getRectangle(), tree.getCoordinates());

        inputHandler = new InputHandler();
        inputHandler.bindKey(() -> handleTankMovement(Direction.UP), W, UP);
        inputHandler.bindKey(() -> handleTankMovement(Direction.DOWN), S, DOWN);
        inputHandler.bindKey(() -> handleTankMovement(Direction.LEFT), A, LEFT);
        inputHandler.bindKey(() -> handleTankMovement(Direction.RIGHT), D, RIGHT);

    }

    @Override
    public void render() {
        ClearScreen();

        inputHandler.handleInput();

        // get time passed since the last render
        float deltaTime = Gdx.graphics.getDeltaTime();

        tank.continueMovementProgress(deltaTime);

        // calculate interpolated player screen coordinates
        tankRenderer.updatePosition(field.getTileMovement(), tank.getDestinationCoordinates(), tank.getMovementProgress());

        // render each tile of the level
        field.render();

        // start recording all drawing commands
        batch.begin();

        // render player
        tankRenderer.render(batch);

        // render tree obstacle
        treeRenderer.render(batch);

        // submit all drawing requests
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        // do not react to window resizing
    }

    @Override
    public void pause() {
        // game doesn't get paused
    }

    @Override
    public void resume() {
        // game doesn't get paused
    }

    @Override
    public void dispose() {
        // dispose of all the native resources (classes which implement com.badlogic.gdx.utils.Disposable)
        treeRenderer.dispose();
        tankRenderer.dispose();
        field.dispose();
        batch.dispose();
    }

    private void handleTankMovement(Direction direction) {
        if (!tank.willCollide(direction, tree)) {
            tank.move(direction);
        }
    }

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        // level width: 10 tiles x 128px, height: 8 tiles x 128px
        config.setWindowedMode(1280, 1024);
        new Lwjgl3Application(new GameDesktopLauncher(), config);
    }
}

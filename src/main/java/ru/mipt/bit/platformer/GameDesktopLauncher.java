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

    private Entity tank;
    private EntityRenderer tankRenderer;
    private GridPoint2 tankDestinationCoordinates;
    private float tankMovementProgress = 1f;

    private Entity tree;
    private EntityRenderer treeRenderer;

    private static final float MOVEMENT_SPEED = 0.4f;

    private InputHandler inputHandler;

    @Override
    public void create() {
        batch = new SpriteBatch();

        field = new Field("level.tmx", batch);

        tankDestinationCoordinates = new GridPoint2(1, 1);
        tank = new Entity();
        tank.setCoordinates(tankDestinationCoordinates.cpy());
        tankRenderer = new EntityRenderer(tank, "images/tank_blue.png");

        tree = new Entity();
        tree.setCoordinates(1, 3);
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

        // calculate interpolated player screen coordinates
        field.getTileMovement().moveRectangleBetweenTileCenters(tankRenderer.getRectangle(), tank.getCoordinates(), tankDestinationCoordinates, tankMovementProgress);

        // get time passed since the last render
        float deltaTime = Gdx.graphics.getDeltaTime();

        tankMovementProgress = continueProgress(tankMovementProgress, deltaTime, MOVEMENT_SPEED);
        if (isEqual(tankMovementProgress, 1f)) {
            // record that the player has reached his/her destination
            tank.setCoordinates(tankDestinationCoordinates);
        }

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
        if (isEqual(tankMovementProgress, 1f)) {
            if (!tree.getCoordinates().equals(tank.getCoordinates().cpy().add(direction.getVector()))) {
                tankDestinationCoordinates.add(direction.getVector());
                tankMovementProgress = 0f;
            }
            tank.setRotation(direction.getRotation());
        }
    }

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        // level width: 10 tiles x 128px, height: 8 tiles x 128px
        config.setWindowedMode(1280, 1024);
        new Lwjgl3Application(new GameDesktopLauncher(), config);
    }
}

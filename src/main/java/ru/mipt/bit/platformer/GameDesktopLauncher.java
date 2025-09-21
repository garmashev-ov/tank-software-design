package ru.mipt.bit.platformer;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.GridPoint2;

import java.util.ArrayList;
import java.util.List;

import static com.badlogic.gdx.Input.Keys.*;
import static com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT;
import static com.badlogic.gdx.math.MathUtils.isEqual;
import static ru.mipt.bit.platformer.util.GdxGameUtils.*;

public class GameDesktopLauncher implements ApplicationListener {

    private Batch batch;

    private Field field;

    private Entity tank;
    private GridPoint2 tankDestinationCoordinates;
    private float tankMovementProgress = 1f;

    private Entity tree;

    private static final float MOVEMENT_SPEED = 0.4f;
    private List<Movement> movements;

    @Override
    public void create() {
        batch = new SpriteBatch();

        field = new Field("level.tmx", batch);

        tankDestinationCoordinates = new GridPoint2(1, 1);
        tank = new Entity("images/tank_blue.png");
        tank.setCoordinates(tankDestinationCoordinates.cpy());

        tree = new Entity("images/greenTree.png");
        tree.setCoordinates(1, 3);

        movements = new ArrayList<>();
        movements.add(new Movement(new GridPoint2(0, 1), 90f, UP, W));
        movements.add(new Movement(new GridPoint2(-1, 0), -180f, LEFT, A));
        movements.add(new Movement(new GridPoint2(0, -1), -90f, DOWN, S));
        movements.add(new Movement(new GridPoint2(1, 0), 0f, RIGHT, D));

        moveRectangleAtTileCenter(field.getGroundLayer(), tree.getRectangle(), tree.getCoordinates());
    }

    @Override
    public void render() {
        // clear the screen
        Gdx.gl.glClearColor(0f, 0f, 0.2f, 1f);
        Gdx.gl.glClear(GL_COLOR_BUFFER_BIT);

        // get time passed since the last render
        float deltaTime = Gdx.graphics.getDeltaTime();

        for (Movement movement : movements) {
            if (movement.isTriggered() && isEqual(tankMovementProgress, 1f)) {
                if (!tree.getCoordinates().equals(tank.getCoordinates().cpy().add(movement.getDeltaCoordinates()))) {
                    tankDestinationCoordinates.add(movement.getDeltaCoordinates());
                    tankMovementProgress = 0f;
                }
                tank.setRotation(movement.getRotation());
            }
        }

        // calculate interpolated player screen coordinates
        field.getTileMovement().moveRectangleBetweenTileCenters(tank.getRectangle(), tank.getCoordinates(), tankDestinationCoordinates, tankMovementProgress);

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
        tank.render(batch);

        // render tree obstacle
        tree.render(batch);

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
        tree.dispose();
        tank.dispose();
        field.dispose();
        batch.dispose();
    }

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        // level width: 10 tiles x 128px, height: 8 tiles x 128px
        config.setWindowedMode(1280, 1024);
        new Lwjgl3Application(new GameDesktopLauncher(), config);
    }
}

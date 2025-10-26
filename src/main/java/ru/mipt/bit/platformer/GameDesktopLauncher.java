package ru.mipt.bit.platformer;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.map_creator.IMapCreator;
import ru.mipt.bit.platformer.map_creator.MapCreatorFromFile;
import ru.mipt.bit.platformer.map_creator.MapObjectsTypes;
import ru.mipt.bit.platformer.map_creator.RandomMapCreator;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.badlogic.gdx.Input.Keys.*;
import static com.badlogic.gdx.math.MathUtils.isEqual;
import static ru.mipt.bit.platformer.util.GdxGameUtils.*;

public class GameDesktopLauncher implements ApplicationListener {

    private Batch batch;

    private Field field;

    private MovableEntity tank;
    private EntityRenderer tankRenderer;

    private List<Entity> trees;
    private List<EntityRenderer> treeRenderers;

    private static final float TANK_MOVEMENT_SPEED = 2f;
    private static final int TREES_COUNT = 15;

    private static final int LEVEL_TILES_WIDTH = 10;
    private static final int LEVEL_TILES_HEIGHT = 8;
    private static final int TILE_SIZE = 128;

    private InputHandler inputHandler;

    private List<List<MapObjectsTypes>> CreateRandomMap() {
        Map<MapObjectsTypes, Integer> mapObjectsCount = new HashMap<>();
        mapObjectsCount.put(MapObjectsTypes.Tree, TREES_COUNT);
        mapObjectsCount.put(MapObjectsTypes.Tank, 1);
        IMapCreator mapCreator = new RandomMapCreator(LEVEL_TILES_WIDTH, LEVEL_TILES_HEIGHT, mapObjectsCount);
        return mapCreator.CreateMap();
    }

    private List<List<MapObjectsTypes>> CreateMapFromFile() {
        IMapCreator mapCreator = new MapCreatorFromFile("src/main/resources/level_map.txt");
        return mapCreator.CreateMap();
    }

    private void initializeEntities(final List<List<MapObjectsTypes>> map) {
        trees = new ArrayList<>();
        treeRenderers = new ArrayList<>();

        for (int i = 0; i < map.size(); ++i) {
            for (int j = 0; j < map.get(i).size(); ++j) {
                MapObjectsTypes type = map.get(i).get(j);
                if (type == MapObjectsTypes.Tank) {
                    tank = new MovableEntity(new GridPoint2(j, i), TANK_MOVEMENT_SPEED);
                    tankRenderer = new EntityRenderer(tank, "images/tank_blue.png");
                } else if (type == MapObjectsTypes.Tree) {
                    Entity tree = new Entity(new GridPoint2(j, i));
                    EntityRenderer renderer = new EntityRenderer(tree, "images/greenTree.png");
                    moveRectangleAtTileCenter(field.getGroundLayer(), renderer.getRectangle(), tree.getCoordinates());
                    trees.add(tree);
                    treeRenderers.add(renderer);
                }
            }
        }
    }

    @Override
    public void create() {
        batch = new SpriteBatch();

        field = new Field("level.tmx", batch);

        final List<List<MapObjectsTypes>> map = CreateRandomMap();
        initializeEntities(map);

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
        for (EntityRenderer tree : treeRenderers) {
            tree.render(batch);
        }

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
        for (EntityRenderer treeRenderer : treeRenderers) {
            treeRenderer.dispose();
        }
        tankRenderer.dispose();
        field.dispose();
        batch.dispose();
    }

    private void handleTankMovement(Direction direction) {
        for (Entity tree : trees) {
            if (tank.willCollide(direction, tree)) {
                return;
            }
        }
        tank.move(direction);
    }

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setWindowedMode(TILE_SIZE * LEVEL_TILES_WIDTH, TILE_SIZE * LEVEL_TILES_HEIGHT);
        new Lwjgl3Application(new GameDesktopLauncher(), config);
    }
}

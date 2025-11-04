package ru.mipt.bit.platformer;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.tank_manager.AITankController;
import ru.mipt.bit.platformer.tank_manager.MoveCommand;
import ru.mipt.bit.platformer.tank_manager.TankManager;
import ru.mipt.bit.platformer.map_creator.IMapCreator;
import ru.mipt.bit.platformer.map_creator.MapCreatorFromFile;
import ru.mipt.bit.platformer.map_creator.MapObjectsTypes;
import ru.mipt.bit.platformer.map_creator.RandomMapCreator;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.badlogic.gdx.Input.Keys.*;
import static ru.mipt.bit.platformer.util.GdxGameUtils.*;

public class GameDesktopLauncher implements ApplicationListener {

    private Batch batch;

    private Field field;

    private MovableEntity playerTank;

    private List<MovableEntity> allTanks;
    private List<EntityRenderer> tankRenderers;
    private List<AITankController> aiControllers;

    private List<EntityRenderer> treeRenderers;

    private TankManager tankManager;

    private static final float TANK_MOVEMENT_SPEED = 2f;
    private static final int TREES_COUNT = 15;
    private static final int TOTAL_TANKS_COUNT = 5;

    private static final int LEVEL_TILES_WIDTH = 10;
    private static final int LEVEL_TILES_HEIGHT = 8;
    private static final int TILE_SIZE = 128;

    private InputHandler inputHandler;

    private List<List<MapObjectsTypes>> CreateRandomMap() {
        Map<MapObjectsTypes, Integer> mapObjectsCount = new HashMap<>();
        mapObjectsCount.put(MapObjectsTypes.Tree, TREES_COUNT);
        mapObjectsCount.put(MapObjectsTypes.Tank, TOTAL_TANKS_COUNT);
        IMapCreator mapCreator = new RandomMapCreator(LEVEL_TILES_WIDTH, LEVEL_TILES_HEIGHT, mapObjectsCount);
        return mapCreator.CreateMap();
    }

    private List<List<MapObjectsTypes>> CreateMapFromFile() {
        IMapCreator mapCreator = new MapCreatorFromFile("src/main/resources/level_map.txt");
        return mapCreator.CreateMap();
    }

    private void initializeEntities(final List<List<MapObjectsTypes>> map) {
        List<Entity> trees = new ArrayList<>();
        treeRenderers = new ArrayList<>();
        allTanks = new ArrayList<>();
        tankRenderers = new ArrayList<>();
        aiControllers = new ArrayList<>();

        List<GridPoint2> tankPositions = new ArrayList<>();

        for (int i = 0; i < map.size(); ++i) {
            for (int j = 0; j < map.get(i).size(); ++j) {
                MapObjectsTypes type = map.get(i).get(j);
                if (type == MapObjectsTypes.Tank) {
                    tankPositions.add(new GridPoint2(j, i));
                } else if (type == MapObjectsTypes.Tree) {
                    Entity tree = new Entity(new GridPoint2(j, i));
                    EntityRenderer renderer = new EntityRenderer(tree, "images/greenTree.png");
                    moveRectangleAtTileCenter(field.getGroundLayer(), renderer.getRectangle(), tree.getCoordinates());
                    trees.add(tree);
                    treeRenderers.add(renderer);
                }
            }
        }

        tankManager = new TankManager(LEVEL_TILES_WIDTH, LEVEL_TILES_HEIGHT, trees);

        boolean isFirstTank = true;
        for (GridPoint2 position : tankPositions) {
            MovableEntity tank = new MovableEntity(position, TANK_MOVEMENT_SPEED);
            allTanks.add(tank);
            tankManager.addTank(tank);

            if (isFirstTank) {
                playerTank = tank;
                EntityRenderer renderer = new EntityRenderer(tank, "images/tank_blue.png");
                tankRenderers.add(renderer);
                isFirstTank = false;
            } else {
                EntityRenderer renderer = new EntityRenderer(tank, "images/tank_red.png");
                tankRenderers.add(renderer);
                aiControllers.add(new AITankController(tank, tankManager));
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

        tankManager.updateAllTanks(deltaTime);

        for (AITankController aiController : aiControllers) {
            aiController.tryMove();
        }

        for (int i = 0; i < allTanks.size(); i++) {
            MovableEntity tank = allTanks.get(i);
            EntityRenderer renderer = tankRenderers.get(i);
            renderer.updatePosition(field.getTileMovement(), tank.getDestinationCoordinates(), tank.getMovementProgress());
        }

        // render each tile of the level
        field.render();

        // start recording all drawing commands
        batch.begin();

        // render all tanks
        for (EntityRenderer renderer : tankRenderers) {
            renderer.render(batch);
        }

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
        for (EntityRenderer tankRenderer : tankRenderers) {
            tankRenderer.dispose();
        }
        field.dispose();
        batch.dispose();
    }

    private void handleTankMovement(Direction direction) {
        MoveCommand command = new MoveCommand(playerTank, direction, tankManager);
        command.execute();
    }

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setWindowedMode(TILE_SIZE * LEVEL_TILES_WIDTH, TILE_SIZE * LEVEL_TILES_HEIGHT);
        new Lwjgl3Application(new GameDesktopLauncher(), config);
    }
}

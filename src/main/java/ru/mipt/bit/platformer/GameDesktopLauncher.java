package ru.mipt.bit.platformer;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.health.HealthProvider;
import ru.mipt.bit.platformer.renderer.EntityRenderer;
import ru.mipt.bit.platformer.renderer.HealthBarRendererDecorator;
import ru.mipt.bit.platformer.renderer.IRenderer;
import ru.mipt.bit.platformer.tank_manager.AITankController;
import ru.mipt.bit.platformer.tank_manager.MoveCommand;
import ru.mipt.bit.platformer.tank_manager.TankManager;
import ru.mipt.bit.platformer.map_creator.IMapCreator;
import ru.mipt.bit.platformer.map_creator.MapCreatorFromFile;
import ru.mipt.bit.platformer.map_creator.MapObjectsTypes;
import ru.mipt.bit.platformer.map_creator.RandomMapCreator;


import java.util.*;

import static com.badlogic.gdx.Input.Keys.*;
import static ru.mipt.bit.platformer.util.GdxGameUtils.*;

public class GameDesktopLauncher implements ApplicationListener {

    private Batch batch;

    private Field field;

    private MovableEntity playerTank;

    private List<MovableEntity> allTanks;
    private List<IRenderer> tankRenderers;
    private List<AITankController> aiControllers;

    private List<EntityRenderer> treeRenderers;

    private TankManager tankManager;
    private HealthProvider healthProvider;

    private InputHandler inputHandler;

    private List<List<MapObjectsTypes>> CreateRandomMap() {
        Map<MapObjectsTypes, Integer> mapObjectsCount = new HashMap<>();
        mapObjectsCount.put(MapObjectsTypes.Tree, GameConfig.TREES_COUNT);
        mapObjectsCount.put(MapObjectsTypes.Tank, GameConfig.TOTAL_TANKS_COUNT);
        IMapCreator mapCreator = new RandomMapCreator(GameConfig.LEVEL_TILES_WIDTH, GameConfig.LEVEL_TILES_HEIGHT, mapObjectsCount);
        return mapCreator.CreateMap();
    }

    @SuppressWarnings("unused")
    private List<List<MapObjectsTypes>> CreateMapFromFile() {
        IMapCreator mapCreator = new MapCreatorFromFile(GameConfig.LEVEL_MAP_PATH);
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
                    EntityRenderer renderer = new EntityRenderer(tree, GameConfig.TREE_TEXTURE_PATH);
                    moveRectangleAtTileCenter(field.getGroundLayer(), renderer.getRectangle(), tree.getCoordinates());
                    trees.add(tree);
                    treeRenderers.add(renderer);
                }
            }
        }

        tankManager = new TankManager(GameConfig.LEVEL_TILES_WIDTH, GameConfig.LEVEL_TILES_HEIGHT, trees);
        Random random = new Random();

        boolean isFirstTank = true;
        for (GridPoint2 position : tankPositions) {
            MovableEntity tank = new MovableEntity(position, GameConfig.TANK_MOVEMENT_SPEED);
            allTanks.add(tank);
            tankManager.addTank(tank);

            healthProvider.registerEntity(tank, GameConfig.MAX_TANK_HEALTH);
            int initialHealth = GameConfig.MIN_TANK_HEALTH + random.nextInt(GameConfig.MAX_TANK_HEALTH - GameConfig.MIN_TANK_HEALTH);
            healthProvider.getHealth(tank).setHealth(initialHealth);

            IRenderer renderer;
            if (isFirstTank) {
                playerTank = tank;
                renderer = new EntityRenderer(tank, GameConfig.PLAYER_TANK_TEXTURE_PATH);
                renderer = new HealthBarRendererDecorator(renderer, tank, healthProvider);
                isFirstTank = false;
            } else {
                renderer = new EntityRenderer(tank, GameConfig.OTHER_TANK_TEXTURE_PATH);
                renderer = new HealthBarRendererDecorator(renderer, tank, healthProvider);
                aiControllers.add(new AITankController(tank, tankManager));
            }

            tankRenderers.add(renderer);
        }
    }

    @Override
    public void create() {
        batch = new SpriteBatch();
        healthProvider = new HealthProvider();

        field = new Field(GameConfig.FIELD_PATH, batch);

        final List<List<MapObjectsTypes>> map = CreateRandomMap();
        initializeEntities(map);

        inputHandler = new InputHandler();
        inputHandler.bindKey(() -> handleTankMovement(Direction.UP), InputHandler.PressType.WHEN_PRESSED, W, UP);
        inputHandler.bindKey(() -> handleTankMovement(Direction.DOWN), InputHandler.PressType.WHEN_PRESSED, S, DOWN);
        inputHandler.bindKey(() -> handleTankMovement(Direction.LEFT), InputHandler.PressType.WHEN_PRESSED, A, LEFT);
        inputHandler.bindKey(() -> handleTankMovement(Direction.RIGHT), InputHandler.PressType.WHEN_PRESSED, D, RIGHT);

        inputHandler.bindKey(() -> healthProvider.setIsShowHealth(!healthProvider.getIsShowHealth()), InputHandler.PressType.WITH_RELEASE, L);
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
            IRenderer renderer = tankRenderers.get(i);
            renderer.updatePosition(field.getTileMovement(), tank.getDestinationCoordinates(), tank.getMovementProgress());
        }

        // render each tile of the level
        field.render();

        // start recording all drawing commands
        batch.begin();

        // render all tanks
        for (IRenderer renderer : tankRenderers) {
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
        for (IRenderer tankRenderer : tankRenderers) {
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
        config.setWindowedMode(GameConfig.TILE_SIZE * GameConfig.LEVEL_TILES_WIDTH, GameConfig.TILE_SIZE * GameConfig.LEVEL_TILES_HEIGHT);
        new Lwjgl3Application(new GameDesktopLauncher(), config);
    }
}

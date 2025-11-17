package ru.mipt.bit.platformer;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import ru.mipt.bit.platformer.graphics.GameGraphicsLevel;
import ru.mipt.bit.platformer.health.HealthProvider;
import ru.mipt.bit.platformer.game_logic.GameLogicLevel;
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
    private GameLogicLevel logicLevel;
    private GameGraphicsLevel graphicsLevel;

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

    @Override
    public void create() {
        batch = new SpriteBatch();
        healthProvider = new HealthProvider();
        field = new Field(GameConfig.FIELD_PATH, batch);
        graphicsLevel = new GameGraphicsLevel(field, batch, healthProvider);

        final List<List<MapObjectsTypes>> map = CreateRandomMap();
        logicLevel = new GameLogicLevel(GameConfig.LEVEL_TILES_WIDTH, GameConfig.LEVEL_TILES_HEIGHT, map, healthProvider);
        logicLevel.subscribe(graphicsLevel);
        graphicsLevel.initializeRenderers(logicLevel.getTanks(), logicLevel.getObstacles(), logicLevel.getBullets());

        inputHandler = new InputHandler();
        inputHandler.bindKey(() -> logicLevel.handleTankMovement(Direction.UP), InputHandler.PressType.WHEN_PRESSED, W, UP);
        inputHandler.bindKey(() -> logicLevel.handleTankMovement(Direction.DOWN), InputHandler.PressType.WHEN_PRESSED, S, DOWN);
        inputHandler.bindKey(() -> logicLevel.handleTankMovement(Direction.LEFT), InputHandler.PressType.WHEN_PRESSED, A, LEFT);
        inputHandler.bindKey(() -> logicLevel.handleTankMovement(Direction.RIGHT), InputHandler.PressType.WHEN_PRESSED, D, RIGHT);

        inputHandler.bindKey(logicLevel::handleShoot, InputHandler.PressType.WITH_RELEASE, SPACE);

        inputHandler.bindKey(() -> healthProvider.setIsShowHealth(!healthProvider.getIsShowHealth()), InputHandler.PressType.WITH_RELEASE, L);
    }

    @Override
    public void render() {
        ClearScreen();

        inputHandler.handleInput();

        float deltaTime = Gdx.graphics.getDeltaTime();
        logicLevel.tick(deltaTime);

        graphicsLevel.render();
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
        if (graphicsLevel != null) {
            graphicsLevel.dispose();
        }
        if (field != null) {
            field.dispose();
        }
        if (batch != null) {
            batch.dispose();
        }
    }


    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setWindowedMode(GameConfig.TILE_SIZE * GameConfig.LEVEL_TILES_WIDTH, GameConfig.TILE_SIZE * GameConfig.LEVEL_TILES_HEIGHT);
        new Lwjgl3Application(new GameDesktopLauncher(), config);
    }
}

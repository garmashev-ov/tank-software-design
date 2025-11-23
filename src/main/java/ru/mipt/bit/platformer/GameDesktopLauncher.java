package ru.mipt.bit.platformer;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.g2d.Batch;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import ru.mipt.bit.platformer.game_objects.Direction;
import ru.mipt.bit.platformer.game_objects.Field;
import ru.mipt.bit.platformer.graphics.GameGraphicsLevel;
import ru.mipt.bit.platformer.health.HealthProvider;
import ru.mipt.bit.platformer.game_logic.GameLogicLevel;
import ru.mipt.bit.platformer.map_creator.IMapCreator;
import ru.mipt.bit.platformer.map_creator.MapCreatorFromFile;
import ru.mipt.bit.platformer.map_creator.MapObjectsTypes;


import java.util.*;

import static com.badlogic.gdx.Input.Keys.*;
import static ru.mipt.bit.platformer.util.GdxGameUtils.*;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class GameDesktopLauncher implements ApplicationListener {

    @Autowired
    @Lazy
    private Batch batch;

    @Autowired
    @Lazy
    private Field field;

    @Autowired
    private GameLogicLevel logicLevel;
    @Autowired
    private GameGraphicsLevel graphicsLevel;

    @Autowired
    private HealthProvider healthProvider;
    @Autowired
    private InputHandler inputHandler;

    public GameDesktopLauncher() {
    }

    @SuppressWarnings("unused")
    private List<List<MapObjectsTypes>> CreateMapFromFile() {
        IMapCreator mapCreator = new MapCreatorFromFile(GameConfig.LEVEL_MAP_PATH);
        return mapCreator.CreateMap();
    }

    @Override
    public void create() {
        logicLevel.subscribe(graphicsLevel);
        graphicsLevel.initializeRenderers(logicLevel.getTanks(), logicLevel.getObstacles(), logicLevel.getBullets());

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

        ApplicationContext context = new AnnotationConfigApplicationContext(SpringConfiguration.class);
        GameDesktopLauncher launcher = context.getBean(GameDesktopLauncher.class);

        new Lwjgl3Application(launcher, config);
    }
}

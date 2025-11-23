package ru.mipt.bit.platformer;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import ru.mipt.bit.platformer.game_logic.GameLogicLevel;
import ru.mipt.bit.platformer.game_objects.Field;
import ru.mipt.bit.platformer.health.HealthProvider;
import ru.mipt.bit.platformer.map_creator.IMapCreator;
import ru.mipt.bit.platformer.map_creator.MapObjectsTypes;
import ru.mipt.bit.platformer.map_creator.RandomMapCreator;
import ru.mipt.bit.platformer.game_logic.CollisionManager;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import static ru.mipt.bit.platformer.map_creator.MapObjectsTypes.Tank;
import static ru.mipt.bit.platformer.map_creator.MapObjectsTypes.Tree;

@Configuration
@ComponentScan(basePackages = "ru.mipt.bit.platformer")
public class SpringConfiguration {

    @Bean
    public CollisionManager collisionManager() {
        return new CollisionManager(GameConfig.LEVEL_TILES_WIDTH, GameConfig.LEVEL_TILES_HEIGHT);
    }

    @Bean
    public Random random() {
        return new Random(GameConfig.RANDOM_SEED);
    }

    @Bean
    public IMapCreator mapCreator() {
        Map<MapObjectsTypes, Integer> mapObjectsCount = new HashMap<>();
        mapObjectsCount.put(Tree, GameConfig.TREES_COUNT);
        mapObjectsCount.put(Tank, GameConfig.TOTAL_TANKS_COUNT);
        return new RandomMapCreator(GameConfig.LEVEL_TILES_WIDTH, GameConfig.LEVEL_TILES_HEIGHT, mapObjectsCount);
    }

    @Bean
    public GameLogicLevel gameLogicLevel(IMapCreator mapCreator, HealthProvider healthProvider, CollisionManager collisionManager, ApplicationContext context, Random random) {
        return new GameLogicLevel(GameConfig.LEVEL_TILES_WIDTH, GameConfig.LEVEL_TILES_HEIGHT, mapCreator, healthProvider, collisionManager, context, random);
    }

    @Bean
    @Lazy
    public Batch batch() {
        return new SpriteBatch();
    }

    @Bean
    @Lazy
    public Field field(Batch batch) {
        return new Field(GameConfig.FIELD_PATH, batch);
    }
}

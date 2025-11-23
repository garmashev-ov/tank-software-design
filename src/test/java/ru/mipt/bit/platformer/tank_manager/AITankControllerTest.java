package ru.mipt.bit.platformer.tank_manager;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import ru.mipt.bit.platformer.game_objects.Direction;
import ru.mipt.bit.platformer.game_objects.Entity;
import ru.mipt.bit.platformer.game_objects.MovableEntity;
import ru.mipt.bit.platformer.game_objects.Tank;
import ru.mipt.bit.platformer.game_logic.AITankController;
import ru.mipt.bit.platformer.game_logic.CollisionManager;
import ru.mipt.bit.platformer.GameConfig;
import ru.mipt.bit.platformer.game_logic.GameLogicLevel;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AITankControllerTest {

    private CollisionManager collisionManager;
    private Tank tank;
    private AITankController aiController;
    private GameLogicLevel mockLogicLevel;
    private Random random;

    private static final float MOVEMENT_SPEED = 1f;
    private static final float TIME_TO_MOVE = (1f + 0.001f) / MOVEMENT_SPEED;
    private static final int LEVEL_WIDTH = GameConfig.LEVEL_TILES_WIDTH;
    private static final int LEVEL_HEIGHT = GameConfig.LEVEL_TILES_HEIGHT;

    @Configuration
    static class TestConfig {
        @Bean
        public CollisionManager collisionManager() {
            return new CollisionManager(LEVEL_WIDTH, LEVEL_HEIGHT);
        }

        @Bean
        @Scope("prototype")
        public AITankController aiTankController(CollisionManager collisionManager, Random random) {
            return new AITankController(collisionManager, random);
        }

        @Bean
        public Random random() {
            return new Random();
        }
    }

    @BeforeEach
    void setUp() {
        ApplicationContext context = new AnnotationConfigApplicationContext(TestConfig.class);
        collisionManager = context.getBean(CollisionManager.class);
        random = context.getBean(Random.class);
        aiController = context.getBean(AITankController.class);
        mockLogicLevel = mock(GameLogicLevel.class);
        doReturn(true).when(mockLogicLevel).isWithinBounds(any());

        tank = new Tank(new GridPoint2(5, 5), MOVEMENT_SPEED);
        collisionManager.addTank(tank);
        aiController.setTank(tank);
        aiController.setLogicLevel(mockLogicLevel);
    }

    @Test
    void tryMoveShouldNotMoveWhenTankIsMoving() {
        tank.move(Direction.UP);
        GridPoint2 destinationBefore = tank.getDestinationCoordinates();
        float rotationBefore = tank.getRotation();

        aiController.tryAction();

        assertEquals(destinationBefore, tank.getDestinationCoordinates());
        assertEquals(rotationBefore, tank.getRotation());
    }


    @Test
    void tryMoveShouldRespectCollisions() {

        MovableEntity obstacleTank = new MovableEntity(new GridPoint2(5, 6), MOVEMENT_SPEED);
        collisionManager.addTank(obstacleTank);
        MovableEntity obstacleTank2 = new MovableEntity(new GridPoint2(5, 4), MOVEMENT_SPEED);
        collisionManager.addTank(obstacleTank2);
        Entity obstacle = new Entity(new GridPoint2(4, 5));
        collisionManager.addObstacle(obstacle);

        for (int i = 0; i < 1000; i++) {
            aiController.tryAction();
            // Manually update tank movement progress
            tank.continueMovementProgress(TIME_TO_MOVE);
            obstacleTank.continueMovementProgress(TIME_TO_MOVE);
            obstacleTank2.continueMovementProgress(TIME_TO_MOVE);
            assertTrue(tank.finishedMove());
            assertNotEquals(new GridPoint2(5, 6), tank.getDestinationCoordinates());
            assertNotEquals(new GridPoint2(5, 4), tank.getDestinationCoordinates());
            assertNotEquals(new GridPoint2(4, 5), tank.getDestinationCoordinates());
        }
    }
}


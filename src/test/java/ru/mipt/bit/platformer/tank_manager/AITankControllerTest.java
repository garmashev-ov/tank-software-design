package ru.mipt.bit.platformer.tank_manager;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.mipt.bit.platformer.Direction;
import ru.mipt.bit.platformer.game_objects.Entity;
import ru.mipt.bit.platformer.game_objects.MovableEntity;
import ru.mipt.bit.platformer.game_logic.AITankController;
import ru.mipt.bit.platformer.game_logic.CollisionManager;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class AITankControllerTest {

    private CollisionManager collisionManager;
    private MovableEntity tank;
    private AITankController aiController;
    private static final float MOVEMENT_SPEED = 1f;
    private static final float TIME_TO_MOVE = (1f + 0.001f) / MOVEMENT_SPEED;
    private static final int LEVEL_WIDTH = 10;
    private static final int LEVEL_HEIGHT = 8;

    @BeforeEach
    void setUp() {
        collisionManager = new CollisionManager(LEVEL_WIDTH, LEVEL_HEIGHT, new ArrayList<>());
        tank = new MovableEntity(new GridPoint2(5, 5), MOVEMENT_SPEED);
        collisionManager.addTank(tank);
        aiController = new AITankController(tank, collisionManager);
    }

    @Test
    void tryMoveShouldNotMoveWhenTankIsMoving() {
        tank.move(Direction.UP);
        GridPoint2 destinationBefore = tank.getDestinationCoordinates();
        float rotationBefore = tank.getRotation();
        
        aiController.tryMove();
        
        assertEquals(destinationBefore, tank.getDestinationCoordinates());
        assertEquals(rotationBefore, tank.getRotation());
    }

    @Test
    void tryMoveShouldMoveWhenTankIsStationary() {
        assertTrue(tank.finishedMove());
        GridPoint2 initialPosition = tank.getCoordinates();
        
        aiController.tryMove();
        assertNotEquals(tank.getDestinationCoordinates(), initialPosition);
    }

    @Test
    void tryMoveShouldNotMoveWhenOutOfBounds() {
        tank = new MovableEntity(new GridPoint2(0, 0), MOVEMENT_SPEED);
        collisionManager = new CollisionManager(LEVEL_WIDTH, LEVEL_HEIGHT, new ArrayList<>());
        collisionManager.addTank(tank);
        aiController = new AITankController(tank, collisionManager);
        
        for (int i = 0; i < 1000; i++) {
            aiController.tryMove();
            collisionManager.updateAllTanks(TIME_TO_MOVE);
            assertTrue(tank.finishedMove());
            GridPoint2 destination = tank.getDestinationCoordinates();
            assertTrue(destination.x >= 0 && destination.x < LEVEL_WIDTH);
            assertTrue(destination.y >= 0 && destination.y < LEVEL_HEIGHT);
        }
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
            aiController.tryMove();
            collisionManager.updateAllTanks(TIME_TO_MOVE);
            assertTrue(tank.finishedMove());
            assertNotEquals(new GridPoint2(5, 6), tank.getDestinationCoordinates());
            assertNotEquals(new GridPoint2(5, 4), tank.getDestinationCoordinates());
            assertNotEquals(new GridPoint2(4, 5), tank.getDestinationCoordinates());
        }
    }
}


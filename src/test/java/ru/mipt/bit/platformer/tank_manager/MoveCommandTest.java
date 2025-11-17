package ru.mipt.bit.platformer.tank_manager;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.mipt.bit.platformer.Direction;
import ru.mipt.bit.platformer.game_objects.Entity;
import ru.mipt.bit.platformer.game_objects.MovableEntity;
import ru.mipt.bit.platformer.game_logic.CollisionManager;
import ru.mipt.bit.platformer.game_logic.MoveCommand;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MoveCommandTest {

    private CollisionManager collisionManager;
    private MovableEntity tank;
    private static final float MOVEMENT_SPEED = 1f;
    private static final float TIME_TO_MOVE = (1f + 0.0001f) / MOVEMENT_SPEED;

    private static final int LEVEL_WIDTH = 10;
    private static final int LEVEL_HEIGHT = 8;

    @BeforeEach
    void setUp() {
        collisionManager = new CollisionManager(LEVEL_WIDTH, LEVEL_HEIGHT, new ArrayList<>());
        tank = new MovableEntity(new GridPoint2(2, 2), MOVEMENT_SPEED);
        collisionManager.addTank(tank);
    }

    @Test
    void executeShouldMoveTankWhenNoObstacles() {
        MoveCommand command = new MoveCommand(tank, Direction.UP, collisionManager);
        
        assertTrue(command.execute());
        assertEquals(new GridPoint2(2, 3), tank.getDestinationCoordinates());
        assertEquals(0f, tank.getMovementProgress(), 0.001f);
    }

    @Test
    void executeShouldNotMoveWhenTankIsMoving() {
        tank.move(Direction.UP);
        MoveCommand command = new MoveCommand(tank, Direction.RIGHT, collisionManager);
        
        assertFalse(command.execute());
        assertEquals(new GridPoint2(2, 3), tank.getDestinationCoordinates());
    }

    @Test
    void executeShouldNotMoveWhenOutOfBounds() {
        tank = new MovableEntity(new GridPoint2(0, 0), MOVEMENT_SPEED);
        collisionManager = new CollisionManager(LEVEL_WIDTH, LEVEL_HEIGHT, new ArrayList<>());
        collisionManager.addTank(tank);
        
        MoveCommand command = new MoveCommand(tank, Direction.DOWN, collisionManager);
        command.execute();
        assertEquals(new GridPoint2(0, 0), tank.getCoordinates());
        collisionManager.updateAllTanks(TIME_TO_MOVE);

        command = new MoveCommand(tank, Direction.LEFT, collisionManager);
        command.execute();
        assertEquals(new GridPoint2(0, 0), tank.getCoordinates());
    }

    @Test
    void executeShouldNotMoveWhenCollidingWithObstacle() {
        Entity obstacle = new Entity(new GridPoint2(2, 3));
        List<Entity> obstacles = new ArrayList<>();
        obstacles.add(obstacle);
        collisionManager = new CollisionManager(LEVEL_WIDTH, LEVEL_HEIGHT, obstacles);
        collisionManager.addTank(tank);
        
        MoveCommand command = new MoveCommand(tank, Direction.UP, collisionManager);
        command.execute();
        assertEquals(new GridPoint2(2, 2), tank.getCoordinates());
    }

    @Test
    void executeShouldNotMoveWhenCollidingWithOtherTank() {
        MovableEntity otherTank = new MovableEntity(new GridPoint2(2, 3), MOVEMENT_SPEED);
        collisionManager.addTank(otherTank);
        
        MoveCommand command = new MoveCommand(tank, Direction.UP, collisionManager);
        command.execute();
        assertEquals(new GridPoint2(2, 2), tank.getCoordinates());
    }

}


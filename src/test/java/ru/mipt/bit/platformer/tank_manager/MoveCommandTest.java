package ru.mipt.bit.platformer.tank_manager;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.mipt.bit.platformer.Direction;
import ru.mipt.bit.platformer.Entity;
import ru.mipt.bit.platformer.MovableEntity;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MoveCommandTest {

    private TankManager tankManager;
    private MovableEntity tank;
    private static final float MOVEMENT_SPEED = 1f;
    private static final float TIME_TO_MOVE = (1f + 0.0001f) / MOVEMENT_SPEED;

    private static final int LEVEL_WIDTH = 10;
    private static final int LEVEL_HEIGHT = 8;

    @BeforeEach
    void setUp() {
        tankManager = new TankManager(LEVEL_WIDTH, LEVEL_HEIGHT, new ArrayList<>());
        tank = new MovableEntity(new GridPoint2(2, 2), MOVEMENT_SPEED);
        tankManager.addTank(tank);
    }

    @Test
    void executeShouldMoveTankWhenNoObstacles() {
        MoveCommand command = new MoveCommand(tank, Direction.UP, tankManager);
        
        assertTrue(command.execute());
        assertEquals(new GridPoint2(2, 3), tank.getDestinationCoordinates());
        assertEquals(0f, tank.getMovementProgress(), 0.001f);
    }

    @Test
    void executeShouldNotMoveWhenTankIsMoving() {
        tank.move(Direction.UP);
        MoveCommand command = new MoveCommand(tank, Direction.RIGHT, tankManager);
        
        assertFalse(command.execute());
        assertEquals(new GridPoint2(2, 3), tank.getDestinationCoordinates());
    }

    @Test
    void executeShouldNotMoveWhenOutOfBounds() {
        tank = new MovableEntity(new GridPoint2(0, 0), MOVEMENT_SPEED);
        tankManager = new TankManager(LEVEL_WIDTH, LEVEL_HEIGHT, new ArrayList<>());
        tankManager.addTank(tank);
        
        MoveCommand command = new MoveCommand(tank, Direction.DOWN, tankManager);
        command.execute();
        assertEquals(new GridPoint2(0, 0), tank.getCoordinates());
        tankManager.updateAllTanks(TIME_TO_MOVE);

        command = new MoveCommand(tank, Direction.LEFT, tankManager);
        command.execute();
        assertEquals(new GridPoint2(0, 0), tank.getCoordinates());
    }

    @Test
    void executeShouldNotMoveWhenCollidingWithObstacle() {
        Entity obstacle = new Entity(new GridPoint2(2, 3));
        List<Entity> obstacles = new ArrayList<>();
        obstacles.add(obstacle);
        tankManager = new TankManager(LEVEL_WIDTH, LEVEL_HEIGHT, obstacles);
        tankManager.addTank(tank);
        
        MoveCommand command = new MoveCommand(tank, Direction.UP, tankManager);
        command.execute();
        assertEquals(new GridPoint2(2, 2), tank.getCoordinates());
    }

    @Test
    void executeShouldNotMoveWhenCollidingWithOtherTank() {
        MovableEntity otherTank = new MovableEntity(new GridPoint2(2, 3), MOVEMENT_SPEED);
        tankManager.addTank(otherTank);
        
        MoveCommand command = new MoveCommand(tank, Direction.UP, tankManager);
        command.execute();
        assertEquals(new GridPoint2(2, 2), tank.getCoordinates());
    }

}


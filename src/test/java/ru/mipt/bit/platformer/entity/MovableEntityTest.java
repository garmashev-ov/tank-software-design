package ru.mipt.bit.platformer.entity;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import ru.mipt.bit.platformer.game_objects.Direction;
import ru.mipt.bit.platformer.game_objects.Entity;
import ru.mipt.bit.platformer.game_objects.MovableEntity;

import static org.junit.jupiter.api.Assertions.*;

class MovableEntityTest {

    private MovableEntity movableEntity;
    private static final float MOVEMENT_SPEED = 0.5f;
    public static final float TIME_TO_MOVE = 1.01f / MOVEMENT_SPEED;

    @BeforeEach
    void setUp() {
        movableEntity = new MovableEntity(new GridPoint2(2, 2), MOVEMENT_SPEED);
    }

    @Test
    void constructWithInitialState() {
        assertEquals(new GridPoint2(2, 2), movableEntity.getCoordinates());
        assertEquals(new GridPoint2(2, 2), movableEntity.getDestinationCoordinates());
        assertEquals(1f, movableEntity.getMovementProgress(), 0.001f);
        assertTrue(movableEntity.finishedMove());
    }

    @Test
    void moveShouldSetDestinationAndResetProgress() {
        movableEntity.move(Direction.UP);

        assertEquals(new GridPoint2(2, 3), movableEntity.getDestinationCoordinates());
        assertEquals(0f, movableEntity.getMovementProgress(), 0.001f);
        assertEquals(90f, movableEntity.getRotation(), 0.001f);
        assertFalse(movableEntity.finishedMove());
    }

    @Test
    void continueMovementProgressShouldUpdateProgress() {
        movableEntity.move(Direction.RIGHT);

        movableEntity.continueMovementProgress(0.25f);

        assertEquals(0.25f * MOVEMENT_SPEED, movableEntity.getMovementProgress(), 0.001f);
        assertEquals(new GridPoint2(2, 2), movableEntity.getCoordinates());
        assertEquals(new GridPoint2(3, 2), movableEntity.getDestinationCoordinates());
        assertFalse(movableEntity.finishedMove());
    }

    @Test
    void continueMovementProgressShouldCompleteMovement() {
        movableEntity.move(Direction.LEFT);

        movableEntity.continueMovementProgress(2f); // More than needed to complete

        assertEquals(1f, movableEntity.getMovementProgress(), 0.001f);
        assertEquals(new GridPoint2(1, 2), movableEntity.getCoordinates());
        assertEquals(new GridPoint2(1, 2), movableEntity.getDestinationCoordinates());
        assertTrue(movableEntity.finishedMove());
    }

    @Test
    void moveShouldNotInterruptOngoingMovement() {
        movableEntity.move(Direction.UP);
        movableEntity.continueMovementProgress(TIME_TO_MOVE / 10f);

        float progressBefore = movableEntity.getMovementProgress();
        movableEntity.move(Direction.RIGHT); // This should be ignored

        assertEquals(progressBefore, movableEntity.getMovementProgress(), 0.001f);
        assertEquals(new GridPoint2(2, 3), movableEntity.getDestinationCoordinates());
    }

    @Test
    void willCollideShouldDetectCollision() {
        Entity obstacle = new Entity(new GridPoint2(2, 3));

        assertTrue(movableEntity.willCollide(Direction.UP, obstacle));
        assertFalse(movableEntity.willCollide(Direction.DOWN, obstacle));
        assertFalse(movableEntity.willCollide(Direction.LEFT, obstacle));
        assertFalse(movableEntity.willCollide(Direction.RIGHT, obstacle));
    }

    @Test
    void willCollideWithDifferentEntities() {
        Entity entityAtLeft = new Entity(new GridPoint2(1, 2));
        Entity entityAtRight = new Entity(new GridPoint2(3, 2));

        assertTrue(movableEntity.willCollide(Direction.LEFT, entityAtLeft));
        assertTrue(movableEntity.willCollide(Direction.RIGHT, entityAtRight));
        assertFalse(movableEntity.willCollide(Direction.UP, entityAtLeft));
    }

    @Test
    void movementShouldUpdateRotation() {
        movableEntity.move(Direction.DOWN);
        assertEquals(-90f, movableEntity.getRotation(), 0.001f);

        movableEntity.continueMovementProgress(TIME_TO_MOVE); // Complete movement
        movableEntity.move(Direction.LEFT);
        assertEquals(-180f, movableEntity.getRotation(), 0.001f);
    }

    @Test
    void multipleMovementsShouldWorkCorrectly() {
        // First movement
        movableEntity.move(Direction.UP);
        movableEntity.continueMovementProgress(TIME_TO_MOVE); // Complete first movement

        assertEquals(new GridPoint2(2, 3), movableEntity.getCoordinates());
        assertTrue(movableEntity.finishedMove());

        // Second movement
        movableEntity.move(Direction.RIGHT);
        movableEntity.continueMovementProgress(TIME_TO_MOVE); // Complete second movement

        assertEquals(new GridPoint2(3, 3), movableEntity.getCoordinates());
        assertTrue(movableEntity.finishedMove());
    }

    @Test
    void movementProgressClamping() {
        movableEntity.move(Direction.UP);

        // Test underflow
        movableEntity.continueMovementProgress(-1f);
        assertEquals(0f, movableEntity.getMovementProgress(), 0.001f);

        // Test overflow
        movableEntity.continueMovementProgress(TIME_TO_MOVE * 2f);
        assertEquals(1f, movableEntity.getMovementProgress(), 0.001f);
        assertEquals(new GridPoint2(2, 3), movableEntity.getCoordinates());
    }

    @Test
    void destinationCoordinatesShouldBeIndependent() {
        movableEntity.move(Direction.UP);
        GridPoint2 destination = movableEntity.getDestinationCoordinates();
        destination.set(999, 999);

        assertEquals(new GridPoint2(2, 3), movableEntity.getDestinationCoordinates(),
                "getDestinationCoordinates() should return a copy");
    }
}
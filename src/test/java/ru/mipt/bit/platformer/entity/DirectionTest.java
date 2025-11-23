package ru.mipt.bit.platformer.entity;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.mipt.bit.platformer.game_objects.Direction;

import static org.junit.jupiter.api.Assertions.*;

class DirectionTest {

    @Test
    void directionShouldHaveCorrectVectors() {
        Assertions.assertEquals(new GridPoint2(0, 1), Direction.UP.getVector());
        assertEquals(new GridPoint2(0, -1), Direction.DOWN.getVector());
        assertEquals(new GridPoint2(-1, 0), Direction.LEFT.getVector());
        assertEquals(new GridPoint2(1, 0), Direction.RIGHT.getVector());
    }

    @Test
    void directionShouldHaveCorrectRotations() {
        assertEquals(90f, Direction.UP.getRotation());
        assertEquals(-90f, Direction.DOWN.getRotation());
        assertEquals(-180f, Direction.LEFT.getRotation());
        assertEquals(0f, Direction.RIGHT.getRotation());
    }

    @Test
    void directionVectorsShouldBeImmutable() {
        GridPoint2 upVector = Direction.UP.getVector();
        upVector.set(999, 999);
        assertEquals(new GridPoint2(0, 1), Direction.UP.getVector(),
                "Direction vector should be immutable");
    }
}
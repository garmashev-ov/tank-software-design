package ru.mipt.bit.platformer.entity;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.Test;
import ru.mipt.bit.platformer.game_objects.Entity;

import static org.junit.jupiter.api.Assertions.*;

class EntityTest {

    @Test
    void construct() {
        GridPoint2 point = new GridPoint2(1, 1);
        Entity entity = new Entity(point);
        assertEquals(entity.getCoordinates(), point);

        point.add(1, 1);
        entity = new Entity(point);
        assertEquals(entity.getCoordinates(), point);
    }

    @Test
    void shouldUpdateRotation() {
        Entity entity = new Entity(new GridPoint2(1, 1));

        entity.setRotation(45f);
        assertEquals(45f, entity.getRotation(), 0.001f);

        entity.setRotation(-90f);
        assertEquals(-90f, entity.getRotation(), 0.001f);
    }

    @Test
    void settingCoordinatesShouldNotAffectOriginalGridPoint() {
        GridPoint2 originalPoint = new GridPoint2(1, 1);
        Entity entity = new Entity(originalPoint);

        originalPoint.set(5, 5);

        assertEquals(new GridPoint2(1, 1), entity.getCoordinates(),
                "Entity coordinates should not change when original GridPoint changes");
    }

    @Test
    void entityShouldHaveDefaultRotation() {
        Entity entity = new Entity(new GridPoint2(0, 0));
        assertEquals(0f, entity.getRotation(), 0.001f,
                "Entity should have default rotation of 0 degrees");
    }

    @Test
    void getCoordinatesShouldReturnCopy() {
        Entity entity = new Entity(new GridPoint2(2, 3));
        GridPoint2 coordinates = entity.getCoordinates();
        coordinates.set(10, 10);

        assertEquals(new GridPoint2(2, 3), entity.getCoordinates(),
                "getCoordinates() should return a copy");
    }
}
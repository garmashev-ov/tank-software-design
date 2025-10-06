package ru.mipt.bit.platformer;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EntityTest {

    private Entity entity;

    @BeforeEach
    void setUp() {
        entity = new Entity();
    }

    @Test
    void entityShouldHaveDefaultCoordinates() {
        assertEquals(new GridPoint2(0, 0), entity.getCoordinates());
    }

    @Test
    void shouldSetCoordinatesWithGridPoint() {
        GridPoint2 newCoordinates = new GridPoint2(5, 3);
        entity.setCoordinates(newCoordinates);

        assertEquals(newCoordinates, entity.getCoordinates());
    }

    @Test
    void shouldSetCoordinatesWithXY() {
        entity.setCoordinates(2, 7);

        assertEquals(new GridPoint2(2, 7), entity.getCoordinates());
    }

    @Test
    void shouldUpdateRotation() {
        entity.setRotation(45f);
        assertEquals(45f, entity.getRotation(), 0.001f);

        entity.setRotation(-90f);
        assertEquals(-90f, entity.getRotation(), 0.001f);
    }

    @Test
    void settingCoordinatesShouldNotAffectOriginalGridPoint() {
        GridPoint2 originalPoint = new GridPoint2(1, 1);
        entity.setCoordinates(originalPoint);

        originalPoint.set(5, 5);

        assertEquals(new GridPoint2(1, 1), entity.getCoordinates(),
                "Entity coordinates should not change when original GridPoint changes");
    }
}
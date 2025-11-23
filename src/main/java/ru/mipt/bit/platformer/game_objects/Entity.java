package ru.mipt.bit.platformer.game_objects;

import com.badlogic.gdx.math.GridPoint2;

public class Entity {

    public Entity(GridPoint2 coordinates) {
        rotation = 0f;
        this.coordinates = new GridPoint2(coordinates);
    }

    protected final GridPoint2 coordinates;

    private float rotation;

    public GridPoint2 getCoordinates() {
        return coordinates.cpy();
    }


    public float getRotation() {
        return rotation;
    }

    public void setRotation(float rotation) {
        this.rotation = rotation;
    }
}

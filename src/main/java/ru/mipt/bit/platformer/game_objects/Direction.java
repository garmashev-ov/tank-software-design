package ru.mipt.bit.platformer.game_objects;

import com.badlogic.gdx.math.GridPoint2;

public enum Direction {
    UP(new GridPoint2(0, 1), 90f),
    DOWN(new GridPoint2(0, -1), -90f),
    LEFT(new GridPoint2(-1, 0), -180f),
    RIGHT(new GridPoint2(1, 0), 0f);

    private final GridPoint2 vector;
    private final float rotation;

    Direction(GridPoint2 vector, float rotation) {
        this.vector = vector;
        this.rotation = rotation;
    }

    public GridPoint2 getVector() {
        return vector.cpy();
    }

    public float getRotation() {
        return rotation;
    }

    public static Direction getDirectionFromRotation(float rotation) {
        if (Math.abs(rotation - 90f) < 1f) {
            return Direction.UP;
        } else if (Math.abs(rotation - (-90f)) < 1f) {
            return Direction.DOWN;
        } else if (Math.abs(rotation - (-180f)) < 1f || Math.abs(rotation - 180f) < 1f) {
            return Direction.LEFT;
        } else {
            return Direction.RIGHT;
        }
    }
}
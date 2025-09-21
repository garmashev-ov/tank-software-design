package ru.mipt.bit.platformer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.GridPoint2;

import java.util.ArrayList;
import java.util.List;

public class Movement {
    private final List<Integer> triggerKeys;

    public float getRotation() {
        return rotation;
    }

    public GridPoint2 getDeltaCoordinates() {
        return deltaCoordinates;
    }

    private final float rotation;
    private final GridPoint2 deltaCoordinates;

    public Movement(GridPoint2 deltaCoordinates, float rotation, int... triggerKeys) {
        this.rotation = rotation;
        this.deltaCoordinates = deltaCoordinates;
        this.triggerKeys = new ArrayList<Integer>();

        for (int key : triggerKeys) {
            this.triggerKeys.add(key);
        }
    }

    public boolean isTriggered() {
        for (int key : triggerKeys) {
            if (Gdx.input.isKeyPressed(key)) {
                return true;
            }
        }
        return false;
    }

}

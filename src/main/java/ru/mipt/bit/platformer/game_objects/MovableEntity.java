package ru.mipt.bit.platformer.game_objects;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.Direction;

import static com.badlogic.gdx.math.MathUtils.clamp;
import static com.badlogic.gdx.math.MathUtils.isEqual;

public class MovableEntity extends Entity {

    public MovableEntity(GridPoint2 coordinates, float movementSpeed) {
        super(coordinates);
        this.movementSpeed = movementSpeed;
        destinationCoordinates = new GridPoint2(this.getCoordinates());
    }

    private float movementProgress = 1f;
    private final float movementSpeed;

    private final GridPoint2 destinationCoordinates;

    public void move(Direction direction) {
        if (finishedMove()) {
            destinationCoordinates.set(coordinates.cpy().add(direction.getVector()));
            movementProgress = 0f;
            setRotation(direction.getRotation());
        }
    }

    public void rotate(float rotation) {
        if (finishedMove()) {
            movementProgress = 0f;
            setRotation(rotation);
        }
    }

    public void continueMovementProgress(float deltaTime) {
        movementProgress = clamp(movementProgress + deltaTime * movementSpeed, 0f, 1f);
        if (finishedMove()) {
            coordinates.set(destinationCoordinates);
        }
    }

    public boolean willCollide(Direction direction, Entity otherEntity) {
        return coordinates.cpy().add(direction.getVector()).equals(otherEntity.coordinates);
    }

    public boolean finishedMove() {
        return isEqual(movementProgress, 1f);
    }

    public GridPoint2 getDestinationCoordinates() {
        return destinationCoordinates.cpy();
    }

    public float getMovementProgress() {
        return movementProgress;
    }

}

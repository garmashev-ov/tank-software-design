package ru.mipt.bit.platformer.game_objects;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.Direction;


public class Bullet extends MovableEntity {
    private final int damage;
    private final Direction direction;
    private final Entity shotBy;

    public Bullet(GridPoint2 startPosition, Direction direction, float movementSpeed, int damage, Tank shotBy) {
        super(startPosition, movementSpeed);
        this.direction = direction;
        this.damage = damage;
        this.shotBy = shotBy;
        setRotation(direction.getRotation());
        move(direction);
    }

    public Entity getShotBy() {
        return shotBy;
    }

    public int getDamage() {
        return damage;
    }

    public Direction getDirection() {
        return direction;
    }


    @Override
    public void continueMovementProgress(float deltaTime) {
        super.continueMovementProgress(deltaTime);
        if (finishedMove()) {
            move(direction);
        }
    }
}


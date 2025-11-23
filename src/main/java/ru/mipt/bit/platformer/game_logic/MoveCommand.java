package ru.mipt.bit.platformer.game_logic;

import ru.mipt.bit.platformer.game_objects.Direction;
import ru.mipt.bit.platformer.game_objects.MovableEntity;


public class MoveCommand implements Command {
    private final MovableEntity tank;
    private final Direction direction;
    private final CollisionManager collisionManager;

    public MoveCommand(MovableEntity tank, Direction direction, CollisionManager collisionManager) {
        this.tank = tank;
        this.direction = direction;
        this.collisionManager = collisionManager;
    }

    @Override
    public boolean execute() {
        if (!tank.finishedMove()) {
            return false;
        }

        if (!collisionManager.isWithinBounds(tank, direction)
                || collisionManager.wouldCollideWithObstacles(tank, direction)
                || collisionManager.wouldCollideWithTanks(tank, direction)) {
            tank.rotate(direction.getRotation());
            return true;
        }

        tank.move(direction);
        return true;
    }
}


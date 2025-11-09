package ru.mipt.bit.platformer.tank_manager;

import ru.mipt.bit.platformer.Direction;
import ru.mipt.bit.platformer.MovableEntity;


public class MoveCommand implements Command {
    private final MovableEntity tank;
    private final Direction direction;
    private final TankManager tankManager;

    public MoveCommand(MovableEntity tank, Direction direction, TankManager tankManager) {
        this.tank = tank;
        this.direction = direction;
        this.tankManager = tankManager;
    }

    @Override
    public boolean execute() {
        if (!tank.finishedMove()) {
            return false;
        }

        if (!tankManager.isWithinBounds(tank, direction)
                || tankManager.wouldCollideWithObstacles(tank, direction)
                || tankManager.wouldCollideWithTanks(tank, direction)) {
            tank.rotate(direction.getRotation());
            return true;
        }

        tank.move(direction);
        return true;
    }
}


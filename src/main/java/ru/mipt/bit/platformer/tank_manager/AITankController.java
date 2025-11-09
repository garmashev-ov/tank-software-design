package ru.mipt.bit.platformer.tank_manager;

import ru.mipt.bit.platformer.Direction;
import ru.mipt.bit.platformer.MovableEntity;

import java.util.Random;

public class AITankController {
    private final Random random;
    private final TankManager tankManager;
    private final MovableEntity tank;

    public AITankController(MovableEntity tank, TankManager tankManager) {
        this.tank = tank;
        this.tankManager = tankManager;
        this.random = new Random();
    }


    public void tryMove() {
        if (!tank.finishedMove()) {
            return;
        }

        Direction[] directions = Direction.values();
        Direction randomDirection = directions[random.nextInt(directions.length)];

        MoveCommand command = new MoveCommand(tank, randomDirection, tankManager);
        command.execute();
    }
}


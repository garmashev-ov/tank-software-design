package ru.mipt.bit.platformer.game_logic;

import ru.mipt.bit.platformer.Direction;
import ru.mipt.bit.platformer.GameConfig;
import ru.mipt.bit.platformer.game_objects.Tank;

import java.util.Random;

public class AITankController {
    private final Random random;
    private final CollisionManager collisionManager;
    private final Tank tank;
    private final GameLogicLevel logicLevel;

    public AITankController(Tank tank, CollisionManager collisionManager, GameLogicLevel logicLevel) {
        this.tank = tank;
        this.collisionManager = collisionManager;
        this.logicLevel = logicLevel;
        this.random = new Random();
    }


    public void tryMove() {
        if (!tank.finishedMove()) {
            return;
        }

        if (random.nextFloat() < GameConfig.AI_SHOOT_PROBABILITY) {
            tank.shoot(logicLevel);
        } else {
            Direction[] directions = Direction.values();
            Direction randomDirection = directions[random.nextInt(directions.length)];

            MoveCommand command = new MoveCommand(tank, randomDirection, collisionManager);
            command.execute();
        }
    }
}


package ru.mipt.bit.platformer.game_logic;

import com.badlogic.gdx.math.GridPoint2;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import ru.mipt.bit.platformer.game_objects.Direction;
import ru.mipt.bit.platformer.GameConfig;
import ru.mipt.bit.platformer.game_objects.Entity;
import ru.mipt.bit.platformer.game_objects.Tank;
import ru.mipt.bit.platformer.observer.Observer;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@Scope("prototype")
public class AITankController {
    private final Random random;
    private final CollisionManager collisionManager;
    private Tank tank;
    private GameLogicLevel logicLevel;
    private final List<Entity> enemies = new ArrayList<>();

    public AITankController(CollisionManager collisionManager, Random random) {
        this.collisionManager = collisionManager;
        this.random = random;
    }

    public void setLogicLevel(GameLogicLevel logicLevel) {
        this.logicLevel = logicLevel;
    }

    public void setTank(Tank tank) {
        this.tank = tank;
    }

    public Tank getTank() {
        return tank;
    }

    public void addEnemy(Entity enemy) {
        enemies.add(enemy);
    }

    public void removeEnemy(Entity enemy) {
        enemies.remove(enemy);
    }

    public void tryAction() {
        if (!tank.finishedMove()) {
            return;
        }

        GridPoint2 direction_vector = Direction.getDirectionFromRotation(tank.getRotation()).getVector();
        int vision_distance = 5;
        for (int i = 1; i <= vision_distance; ++i) {
            if (collisionManager.wouldCollideWithObstaclesAtPosition(direction_vector).isPresent()) {
                break;
            }
            var collision = collisionManager.wouldCollideWithTanksAtPosition(tank.getCoordinates().add(direction_vector));
            if (collision.isPresent()) {
                for (var enemy: enemies) {
                    if (collision.get().equals(enemy)) {
                        tank.shoot(logicLevel);
                        return;
                    }
                }
                break;
            }
            direction_vector.add(direction_vector);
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


package ru.mipt.bit.platformer.game_objects;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.GameConfig;
import ru.mipt.bit.platformer.game_logic.Command;
import ru.mipt.bit.platformer.game_logic.GameLogicLevel;
import ru.mipt.bit.platformer.game_logic.ShootCommand;

import java.time.Duration;
import java.time.Instant;

public class Tank extends MovableEntity {

    public Tank(GridPoint2 coordinates, float movementSpeed) {
        super(coordinates, movementSpeed);
        lastShot = Instant.now();
    }

    private Instant lastShot;


    public void shoot(GameLogicLevel logicLevel) {
        if (Duration.between(lastShot, Instant.now()).compareTo(GameConfig.TANK_SHOT_INTERVAL) <= 0) {
            return;
        }

        Command shootCommand = new ShootCommand(this, logicLevel, GameConfig.BULLET_SPEED, GameConfig.BULLET_DAMAGE);
        shootCommand.execute();

        lastShot = Instant.now();
    }
}

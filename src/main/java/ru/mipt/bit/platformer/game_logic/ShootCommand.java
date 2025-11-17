package ru.mipt.bit.platformer.game_logic;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.*;
import ru.mipt.bit.platformer.game_objects.Bullet;
import ru.mipt.bit.platformer.game_objects.Tank;


public class ShootCommand implements Command {
    private final Tank tank;
    private final GameLogicLevel logicLevel;
    private final float bulletSpeed;
    private final int bulletDamage;

    public ShootCommand(Tank tank, GameLogicLevel logicLevel, float bulletSpeed, int bulletDamage) {
        this.tank = tank;
        this.logicLevel = logicLevel;
        this.bulletSpeed = bulletSpeed;
        this.bulletDamage = bulletDamage;
    }

    @Override
    public boolean execute() {
        Direction shootDirection = getDirectionFromRotation(tank.getRotation());
        
        GridPoint2 tankPos = tank.getCoordinates();
        GridPoint2 bulletStartPos = tankPos.cpy().add(shootDirection.getVector());
        
        if (!logicLevel.isWithinBounds(bulletStartPos)) {
            return false;
        }

        if (logicLevel.wouldCollideWithObstaclesAtPosition(bulletStartPos)) {
            return false;
        }
        
        Bullet bullet = new Bullet(bulletStartPos, shootDirection, bulletSpeed, bulletDamage, tank);
        
        logicLevel.addBullet(bullet);

        return true;
    }

    private Direction getDirectionFromRotation(float rotation) {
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


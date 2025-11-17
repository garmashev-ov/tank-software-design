package ru.mipt.bit.platformer.game_logic;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.game_objects.Bullet;
import ru.mipt.bit.platformer.Direction;
import ru.mipt.bit.platformer.game_objects.Entity;
import ru.mipt.bit.platformer.game_objects.MovableEntity;

import java.util.*;


public class CollisionManager {
    private final List<MovableEntity> tanks;
    private final List<Entity> obstacles;
    private final List<Bullet> bullets;

    private final int levelWidth;
    private final int levelHeight;
    

    public CollisionManager(int levelWidth, int levelHeight) {
        this.levelWidth = levelWidth;
        this.levelHeight = levelHeight;
        this.obstacles = new ArrayList<>();
        this.tanks = new ArrayList<>();
        this.bullets = new ArrayList<>();
    }


    public void addTank(MovableEntity tank) {
        tanks.add(tank);
    }

    public void addObstacle(Entity obstacle) {
        obstacles.add(obstacle);
    }

    public void addBullet(Bullet bullet) {
        bullets.add(bullet);
    }

    public void removeTank(MovableEntity tank) {
        tanks.remove(tank);
    }

    public void removeBullet(Bullet bullet) {
        bullets.remove(bullet);
    }

    public List<MovableEntity> getTanks() {
        return Collections.unmodifiableList(tanks);
    }

    public List<Entity> getObstacles() {
        return Collections.unmodifiableList(obstacles);
    }

    public List<Bullet> getBullets() {
        return Collections.unmodifiableList(bullets);
    }

    public Optional<Entity> wouldCollideWithObstaclesAtPosition(GridPoint2 position) {
        for (Entity obstacle : obstacles) {
            if (obstacle.getCoordinates().equals(position)) {
                return Optional.of(obstacle);
            }
        }
        return Optional.empty();
    }

    public boolean wouldCollideWithTanksAtPosition(GridPoint2 position) {
        for (MovableEntity tank : tanks) {
            if (tank.getCoordinates().equals(position) || 
                (tank.getDestinationCoordinates().equals(position) && !tank.finishedMove())) {
                return true;
            }
        }
        return false;
    }

    public boolean isWithinBounds(MovableEntity tank, Direction direction) {
        GridPoint2 currentPos = tank.getCoordinates();
        GridPoint2 nextPos = currentPos.cpy().add(direction.getVector());
        return nextPos.x >= 0 && nextPos.x < levelWidth && 
               nextPos.y >= 0 && nextPos.y < levelHeight;
    }

    public boolean wouldCollideWithObstacles(MovableEntity tank, Direction direction) {
        for (Entity obstacle : obstacles) {
            if (tank.willCollide(direction, obstacle)) {
                return true;
            }
        }
        return false;
    }

    public boolean wouldCollideWithTanks(MovableEntity tank, Direction direction) {
        GridPoint2 currentPos = tank.getCoordinates();
        GridPoint2 nextPos = currentPos.cpy().add(direction.getVector());
        
        for (MovableEntity otherTank : tanks) {
            if (otherTank == tank) {
                continue;
            }
            
            if (isCellOccupiedByTank(currentPos, otherTank)) {
                return true;
            }
            
            if (isCellOccupiedByTank(nextPos, otherTank)) {
                return true;
            }
        }
        
        return false;
    }

    private boolean isCellOccupiedByTank(GridPoint2 cell, MovableEntity tank) {
        if (tank.finishedMove()) {
            return tank.getCoordinates().equals(cell);
        }
        
        GridPoint2 currentPos = tank.getCoordinates();
        GridPoint2 destinationPos = tank.getDestinationCoordinates();
        return cell.equals(currentPos) || cell.equals(destinationPos);
    }

    public Optional<Entity> checkBulletCollisions(Bullet bullet) {
        GridPoint2 bulletPos = bullet.getCoordinates();

        var obstacle = wouldCollideWithObstaclesAtPosition(bulletPos);
        if (obstacle.isPresent()) {
            return obstacle;
        }

        for (MovableEntity tank : tanks) {
            if (tank.getCoordinates().equals(bulletPos) && bullet.getShotBy() != tank) {
                return Optional.of(tank);
            }
        }

        for (Bullet otherBullet : bullets) {
            if (otherBullet != bullet && otherBullet.getCoordinates().equals(bulletPos)) {
                return Optional.of(bullet);
            }
        }

        return Optional.empty();
    }
}


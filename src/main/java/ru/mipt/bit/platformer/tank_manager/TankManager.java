package ru.mipt.bit.platformer.tank_manager;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.Direction;
import ru.mipt.bit.platformer.Entity;
import ru.mipt.bit.platformer.MovableEntity;

import java.util.*;


public class TankManager {
    private final List<MovableEntity> tanks;
    private final List<Entity> obstacles;
    private final int levelWidth;
    private final int levelHeight;
    

    public TankManager(int levelWidth, int levelHeight, List<Entity> obstacles) {
        this.levelWidth = levelWidth;
        this.levelHeight = levelHeight;
        this.obstacles = obstacles != null ? new ArrayList<>(obstacles) : new ArrayList<>();
        this.tanks = new ArrayList<>();
    }


    public void addTank(MovableEntity tank) {
        tanks.add(tank);
    }

    public void addObstacle(Entity obstacle) {
        obstacles.add(obstacle);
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

    public void updateAllTanks(float deltaTime) {
        for (MovableEntity tank : tanks) {
            tank.continueMovementProgress(deltaTime);
        }
    }
}


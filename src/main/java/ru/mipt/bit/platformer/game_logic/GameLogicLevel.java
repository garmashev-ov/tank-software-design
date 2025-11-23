package ru.mipt.bit.platformer.game_logic;

import com.badlogic.gdx.math.GridPoint2;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import ru.mipt.bit.platformer.*;
import ru.mipt.bit.platformer.game_objects.*;
import ru.mipt.bit.platformer.health.HealthProvider;
import ru.mipt.bit.platformer.map_creator.IMapCreator;
import ru.mipt.bit.platformer.map_creator.MapObjectsTypes;
import ru.mipt.bit.platformer.observer.Observable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


@Component
public class GameLogicLevel extends Observable {
    private final CollisionManager collisionManager;
    private final List<AITankController> aiControllers;
    private Tank playerTank;
    private final int levelWidth;
    private final int levelHeight;
    private final HealthProvider healthProvider;


    public GameLogicLevel(int levelWidth, int levelHeight, IMapCreator mapCreator, HealthProvider healthProvider, CollisionManager collisionManager, ApplicationContext context, Random random) {
        this.levelWidth = levelWidth;
        this.levelHeight = levelHeight;
        this.healthProvider = healthProvider;
        this.collisionManager = collisionManager;

        aiControllers = new ArrayList<>();
        playerTank = new Tank(new GridPoint2(0, 0), 0);

        final List<List<MapObjectsTypes>> map = mapCreator.CreateMap();

        List<GridPoint2> tankPositions = new ArrayList<>();

        for (int i = 0; i < map.size(); ++i) {
            for (int j = 0; j < map.get(i).size(); ++j) {
                MapObjectsTypes type = map.get(i).get(j);
                if (type == MapObjectsTypes.Tank) {
                    tankPositions.add(new GridPoint2(j, i));
                } else if (type == MapObjectsTypes.Tree) {
                    Entity tree = new Entity(new GridPoint2(j, i));
                    collisionManager.addObstacle(tree);
                }
            }
        }

        boolean isFirstTank = true;

        for (GridPoint2 position : tankPositions) {
            Tank tank = new Tank(position, GameConfig.TANK_MOVEMENT_SPEED);

            healthProvider.registerEntity(tank, GameConfig.MAX_TANK_HEALTH);
            int initialHealth = GameConfig.MIN_TANK_HEALTH + random.nextInt(GameConfig.MAX_TANK_HEALTH - GameConfig.MIN_TANK_HEALTH);
            healthProvider.getHealth(tank).setHealth(initialHealth);

            if (isFirstTank) {
                playerTank = tank;
                isFirstTank = false;
            } else {
                AITankController aiController = context.getBean(AITankController.class);
                aiController.setTank(tank);
                aiController.setLogicLevel(this);
                aiController.addEnemy(playerTank);
                aiControllers.add(aiController);
            }

            collisionManager.addTank(tank);
        }
    }

    private void updateAllTanks(float deltaTime) {
        for (MovableEntity tank : collisionManager.getTanks()) {
            tank.continueMovementProgress(deltaTime);
        }
    }


    public void addTank(MovableEntity tank) {
        collisionManager.addTank(tank);
        notifyEntityAdded(tank);
    }


    public void removeTank(MovableEntity tank) {
        collisionManager.removeTank(tank);

        for (var controller : aiControllers) {
            if (controller.getTank().equals(tank)) {
                aiControllers.remove(controller);
                break;
            }
        }

        for (var controller: aiControllers) {
            controller.removeEnemy(tank);
        }

        notifyEntityRemoved(tank);
    }

    public void addBullet(Bullet bullet) {
        collisionManager.addBullet(bullet);
        notifyEntityAdded(bullet);
    }


    private void removeBullet(Bullet bullet) {
        collisionManager.removeBullet(bullet);
        notifyEntityRemoved(bullet);
    }


    public boolean isWithinBounds(GridPoint2 position) {
        return position.x >= 0 && position.x < levelWidth && position.y >= 0 && position.y < levelHeight;
    }


    public boolean wouldCollideWithObstaclesAtPosition(GridPoint2 position) {
        return collisionManager.wouldCollideWithObstaclesAtPosition(position).isPresent();
    }

    public void tick(float deltaTime) {
        for (AITankController controller : aiControllers) {
            controller.tryAction();
        }
        updateAllTanks(deltaTime);

        processBullets(deltaTime);

        List<MovableEntity> tanksToRemove = new ArrayList<>();
        for (MovableEntity tank : collisionManager.getTanks()) {
            if (healthProvider.getHealth(tank) == null || healthProvider.getHealth(tank).getCurrentHealth() <= 0) {
                tanksToRemove.add(tank);
            }
        }

        for (MovableEntity tank : tanksToRemove) {
            removeTank(tank);
        }
    }

    private void processBullets(float deltaTime) {
        List<Bullet> bulletsToRemove = new ArrayList<>();
        for (Bullet bullet : collisionManager.getBullets()) {
            bullet.continueMovementProgress(deltaTime);

            var collision = collisionManager.checkBulletCollisions(bullet);

            if (collision.isPresent()) {
                bulletsToRemove.add(bullet);
                if (collision.get() instanceof Bullet) {
                    bulletsToRemove.add((Bullet) collision.get());
                } else if (collision.get() instanceof Tank) {
                    Tank tank = (Tank) collision.get();
                    var health = healthProvider.getHealth(tank);
                    health.setHealth(health.getCurrentHealth() - bullet.getDamage());
                }
                continue;
            }

            if (!isWithinBounds(bullet.getCoordinates())) {
                bulletsToRemove.add(bullet);
            }
        }

        for (Bullet bullet : bulletsToRemove) {
            removeBullet(bullet);
        }
    }


    public void handleTankMovement(Direction direction) {
        MoveCommand command = new MoveCommand(playerTank, direction, collisionManager);
        command.execute();
    }

    public void handleShoot() {
        if (healthProvider.getHealth(playerTank).getCurrentHealth() > 0) {
            playerTank.shoot(this);
        }
    }

    public List<MovableEntity> getTanks() {
        return collisionManager.getTanks();
    }

    public List<Entity> getObstacles() {
        return collisionManager.getObstacles();
    }

    public List<Bullet> getBullets() {
        return collisionManager.getBullets();
    }
}


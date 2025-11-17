package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.graphics.g2d.Batch;
import ru.mipt.bit.platformer.*;
import ru.mipt.bit.platformer.game_objects.Bullet;
import ru.mipt.bit.platformer.game_objects.Entity;
import ru.mipt.bit.platformer.game_objects.MovableEntity;
import ru.mipt.bit.platformer.health.HealthProvider;
import ru.mipt.bit.platformer.observer.Observer;
import ru.mipt.bit.platformer.renderer.EntityRenderer;
import ru.mipt.bit.platformer.renderer.HealthBarRendererDecorator;
import ru.mipt.bit.platformer.renderer.IRenderer;
import ru.mipt.bit.platformer.util.TileMovement;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static ru.mipt.bit.platformer.util.GdxGameUtils.moveRectangleAtTileCenter;

public class GameGraphicsLevel implements Observer {
    private final Field field;
    private final Batch batch;
    private final HealthProvider healthProvider;

    private final Map<MovableEntity, IRenderer> tankRenderers = new HashMap<>();
    private final Map<Bullet, IRenderer> bulletRenderers = new HashMap<>();
    private final List<EntityRenderer> treeRenderers = new ArrayList<>();

    private final TileMovement tankTileMovement;
    private final TileMovement bulletTileMovement;

    public GameGraphicsLevel(Field field, Batch batch, HealthProvider healthProvider) {
        this.field = field;
        this.batch = batch;
        this.healthProvider = healthProvider;
        this.tankTileMovement = field.getSmoothTileMovement();
        this.bulletTileMovement = field.getLinearTileMovement();
    }


    public void initializeRenderers(List<MovableEntity> tanks, List<Entity> trees, List<Bullet> bullets) {
        for (MovableEntity tank : tanks) {
            onEntityAdded(tank);
        }

        for (Entity tree : trees) {
            EntityRenderer renderer = new EntityRenderer(tree, GameConfig.TREE_TEXTURE_PATH);
            moveRectangleAtTileCenter(field.getGroundLayer(), renderer.getRectangle(), tree.getCoordinates());
            treeRenderers.add(renderer);
        }

        for (Bullet bullet : bullets) {
            onEntityAdded(bullet);
        }
    }

    @Override
    public void onEntityAdded(Object entity) {
        if (entity instanceof MovableEntity && !(entity instanceof Bullet)) {
            MovableEntity tank = (MovableEntity) entity;
            if (tankRenderers.isEmpty()) {
                tankRenderers.put(tank, createTankRenderer(tank, GameConfig.PLAYER_TANK_TEXTURE_PATH));
            } else {
                tankRenderers.put(tank, createTankRenderer(tank, GameConfig.OTHER_TANK_TEXTURE_PATH));
            }

        } else if (entity instanceof Bullet) {
            Bullet bullet = (Bullet) entity;
            IRenderer renderer = createBulletRenderer(bullet);
            bulletRenderers.put(bullet, renderer);
        }
    }

    @Override
    public void onEntityRemoved(Object entity) {
        if (entity instanceof MovableEntity && !(entity instanceof Bullet)) {
            MovableEntity tank = (MovableEntity) entity;
            IRenderer renderer = tankRenderers.remove(tank);
            if (renderer != null) {
                renderer.dispose();
            }
        } else if (entity instanceof Bullet) {
            Bullet bullet = (Bullet) entity;
            IRenderer renderer = bulletRenderers.remove(bullet);
            if (renderer != null) {
                renderer.dispose();
            }
        }
    }


    private IRenderer createTankRenderer(MovableEntity tank, String texturePath) {
        EntityRenderer baseRenderer = new EntityRenderer(tank, texturePath);
        return new HealthBarRendererDecorator(baseRenderer, tank, healthProvider);
    }


    private IRenderer createBulletRenderer(Bullet bullet) {
        return new EntityRenderer(bullet, GameConfig.BULLET_TEXTURE_PATH);
    }




    public void render() {
        field.render();

        batch.begin();

        for (Map.Entry<MovableEntity, IRenderer> entry : tankRenderers.entrySet()) {
            IRenderer renderer = entry.getValue();
            MovableEntity tank = entry.getKey();
            renderer.updatePosition(tankTileMovement, tank.getDestinationCoordinates(), tank.getMovementProgress());
            renderer.render(batch);
        }

        for (Map.Entry<Bullet, IRenderer> entry : bulletRenderers.entrySet()) {
            IRenderer renderer = entry.getValue();
            MovableEntity bullet = entry.getKey();
            renderer.updatePosition(bulletTileMovement, bullet.getDestinationCoordinates(), bullet.getMovementProgress());
            renderer.render(batch);
        }

        for (EntityRenderer treeRenderer : treeRenderers) {
            treeRenderer.render(batch);
        }

        batch.end();
    }

    public void dispose() {
        for (IRenderer renderer : tankRenderers.values()) {
            renderer.dispose();
        }
        for (IRenderer renderer : bulletRenderers.values()) {
            renderer.dispose();
        }
        for (EntityRenderer treeRenderer : treeRenderers) {
            treeRenderer.dispose();
        }
    }
}


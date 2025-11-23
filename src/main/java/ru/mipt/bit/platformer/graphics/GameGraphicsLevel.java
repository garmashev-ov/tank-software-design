package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.graphics.g2d.Batch;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import ru.mipt.bit.platformer.*;
import ru.mipt.bit.platformer.game_objects.Bullet;
import ru.mipt.bit.platformer.game_objects.Entity;
import ru.mipt.bit.platformer.game_objects.Field;
import ru.mipt.bit.platformer.game_objects.MovableEntity;
import ru.mipt.bit.platformer.health.HealthProvider;
import ru.mipt.bit.platformer.observer.Observer;
import ru.mipt.bit.platformer.renderer.EntityRenderer;
import ru.mipt.bit.platformer.renderer.HealthBarRendererDecorator;
import ru.mipt.bit.platformer.renderer.IRenderer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static ru.mipt.bit.platformer.util.GdxGameUtils.moveRectangleAtTileCenter;

@Component
public class GameGraphicsLevel implements Observer {
    @Autowired
    @Lazy
    private Field field;
    @Autowired
    @Lazy
    private Batch batch;
    @Autowired
    private final HealthProvider healthProvider;
    private final ApplicationContext context;

    private final Map<MovableEntity, IRenderer> tankRenderers = new HashMap<>();
    private final Map<Bullet, IRenderer> bulletRenderers = new HashMap<>();
    private final List<EntityRenderer> treeRenderers = new ArrayList<>();


    public GameGraphicsLevel(HealthProvider healthProvider, ApplicationContext context) {
        this.healthProvider = healthProvider;
        this.context = context;
    }


    public void initializeRenderers(List<MovableEntity> tanks, List<Entity> trees, List<Bullet> bullets) {
        for (MovableEntity tank : tanks) {
            onEntityAdded(tank);
        }

        for (Entity tree : trees) {
            EntityRenderer renderer = context.getBean(EntityRenderer.class, tree, GameConfig.TREE_TEXTURE_PATH);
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
        EntityRenderer baseRenderer = context.getBean(EntityRenderer.class, tank, texturePath);
        return context.getBean(HealthBarRendererDecorator.class, baseRenderer, tank, healthProvider);
    }


    private IRenderer createBulletRenderer(Bullet bullet) {
        return context.getBean(EntityRenderer.class, bullet, GameConfig.BULLET_TEXTURE_PATH);
    }


    public void render() {
        field.render();

        batch.begin();

        for (Map.Entry<MovableEntity, IRenderer> entry : tankRenderers.entrySet()) {
            IRenderer renderer = entry.getValue();
            MovableEntity tank = entry.getKey();
            renderer.updatePosition(field.getSmoothTileMovement(), tank.getDestinationCoordinates(), tank.getMovementProgress());
            renderer.render(batch);
        }

        for (Map.Entry<Bullet, IRenderer> entry : bulletRenderers.entrySet()) {
            IRenderer renderer = entry.getValue();
            MovableEntity bullet = entry.getKey();
            renderer.updatePosition(field.getLinearTileMovement(), bullet.getDestinationCoordinates(), bullet.getMovementProgress());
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


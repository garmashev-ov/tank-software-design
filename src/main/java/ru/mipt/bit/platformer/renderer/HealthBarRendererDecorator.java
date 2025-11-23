package ru.mipt.bit.platformer.renderer;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import ru.mipt.bit.platformer.game_objects.Entity;
import ru.mipt.bit.platformer.health.HealthComponent;
import ru.mipt.bit.platformer.health.HealthProvider;


@Component
@Scope("prototype")
public class HealthBarRendererDecorator extends RendererDecorator {
    private static final float HEALTH_BAR_HEIGHT = 5f;
    private static final float HEALTH_BAR_OFFSET_Y = 10f;
    private static final float HEALTH_BAR_WIDTH_RATIO = 0.8f;
    private static final float BORDER_THICKNESS = 1f;

    private final Entity entity;
    private final HealthProvider healthProvider;
    private final ShapeRenderer shapeRenderer;
    private static final Texture whitePixelTexture = createWhitePixelTexture();

    public HealthBarRendererDecorator(IRenderer wrappee, Entity entity, HealthProvider healthProvider) {
        super(wrappee);
        this.entity = entity;
        this.healthProvider = healthProvider;
        this.shapeRenderer = new ShapeRenderer();

    }

    private static Texture createWhitePixelTexture() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    @Override
    public void render(Batch batch) {
        wrappee.render(batch);
        if (healthProvider.getIsShowHealth()) {
            HealthComponent health = healthProvider.getHealth(entity);
            renderHealthBar(batch, health);
        }
    }

    private void renderHealthBar(Batch batch, HealthComponent health) {
        Rectangle rect = wrappee.getRectangle();
        float healthPercentage = health.getHealthPercentage();

        float barWidth = rect.width * HEALTH_BAR_WIDTH_RATIO;
        float barX = rect.x + (rect.width - barWidth) / 2f;
        float barY = rect.y + rect.height + HEALTH_BAR_OFFSET_Y;

        batch.setColor(Color.RED);
        batch.draw(whitePixelTexture, barX, barY, barWidth, HEALTH_BAR_HEIGHT);

        float healthWidth = barWidth * healthPercentage;
        batch.setColor(Color.GREEN);
        batch.draw(whitePixelTexture, barX, barY, healthWidth, HEALTH_BAR_HEIGHT);

        batch.setColor(Color.BLACK);
        batch.draw(whitePixelTexture, barX, barY, BORDER_THICKNESS, HEALTH_BAR_HEIGHT);
        batch.draw(whitePixelTexture, barX + barWidth, barY, BORDER_THICKNESS, HEALTH_BAR_HEIGHT);
        batch.draw(whitePixelTexture, barX, barY + HEALTH_BAR_HEIGHT, barWidth + BORDER_THICKNESS, BORDER_THICKNESS);
        batch.draw(whitePixelTexture, barX, barY, barWidth, BORDER_THICKNESS);

        batch.setColor(Color.WHITE);
    }

    @Override
    public void dispose() {
        wrappee.dispose();
        shapeRenderer.dispose();
    }
}


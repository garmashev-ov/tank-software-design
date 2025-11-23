package ru.mipt.bit.platformer.renderer;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.Rectangle;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import ru.mipt.bit.platformer.game_objects.Entity;
import ru.mipt.bit.platformer.util.TileMovement;

import static ru.mipt.bit.platformer.util.GdxGameUtils.createBoundingRectangle;
import static ru.mipt.bit.platformer.util.GdxGameUtils.drawTextureRegionUnscaled;

@Component
@Scope("prototype")
public class EntityRenderer implements IRenderer {
    private final TextureRegion texture;
    private final Rectangle rectangle;
    private final Entity entity;

    public EntityRenderer(Entity entity, String texturePath) {
        this.entity = entity;
        this.texture = new TextureRegion(new com.badlogic.gdx.graphics.Texture(texturePath));
        this.rectangle = createBoundingRectangle(texture);
    }

    public void render(Batch batch) {
        drawTextureRegionUnscaled(batch, texture, rectangle, entity.getRotation());
    }

    public void updatePosition(TileMovement tileMovement, GridPoint2 destination, float progress) {
        tileMovement.moveRectangleBetweenTileCenters(rectangle, entity.getCoordinates(), destination, progress);
    }

    public void dispose() {
        texture.getTexture().dispose();
    }

    public Rectangle getRectangle() {
        return rectangle;
    }
}
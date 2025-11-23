package ru.mipt.bit.platformer.renderer;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.Rectangle;
import ru.mipt.bit.platformer.util.TileMovement;

public class RendererDecorator implements IRenderer {
    protected final IRenderer wrappee;

    public RendererDecorator(IRenderer wrappee) {
        this.wrappee = wrappee;
    }

    @Override
    public void render(Batch batch) {
        wrappee.render(batch);
    }

    @Override
    public void updatePosition(TileMovement tileMovement, GridPoint2 destination, float progress) {
        wrappee.updatePosition(tileMovement, destination, progress);
    }

    @Override
    public void dispose() {
        wrappee.dispose();
    }

    @Override
    public Rectangle getRectangle() {
        return wrappee.getRectangle();
    }
}

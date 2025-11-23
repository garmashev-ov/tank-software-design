package ru.mipt.bit.platformer.renderer;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.Rectangle;
import ru.mipt.bit.platformer.util.TileMovement;


public interface IRenderer {
    void render(Batch batch);

    void updatePosition(TileMovement tileMovement, GridPoint2 destination, float progress);

    void dispose();

    Rectangle getRectangle();
}


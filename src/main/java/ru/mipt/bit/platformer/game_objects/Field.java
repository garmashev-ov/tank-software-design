package ru.mipt.bit.platformer.game_objects;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Interpolation;
import org.springframework.stereotype.Component;
import ru.mipt.bit.platformer.util.TileMovement;

import static ru.mipt.bit.platformer.util.GdxGameUtils.createSingleLayerMapRenderer;
import static ru.mipt.bit.platformer.util.GdxGameUtils.getSingleLayer;

@Component
public class Field {

    public Field(String level_file_path, Batch batch) {
        level = new TmxMapLoader().load(level_file_path);
        TiledMapTileLayer groundLayer = getSingleLayer(level);
        smoothTileMovement = new TileMovement(groundLayer, Interpolation.smooth);
        linearTileMovement = new TileMovement(groundLayer, Interpolation.linear);
        levelRenderer = createSingleLayerMapRenderer(level, batch);
    }

    public void render() {
        // render each tile of the level
        levelRenderer.render();
    }

    public void dispose() {
        level.dispose();
    }

    private final TiledMap level;

    private final MapRenderer levelRenderer;
    private final TileMovement smoothTileMovement;
    private final TileMovement linearTileMovement;

    public TileMovement getSmoothTileMovement() {
        return smoothTileMovement;
    }

    public TileMovement getLinearTileMovement() {
        return linearTileMovement;
    }

    public TiledMapTileLayer getGroundLayer() {
        return getSingleLayer(level);
    }
}

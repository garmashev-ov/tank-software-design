package ru.mipt.bit.platformer.map_creator;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class MapCreatorFromFile implements IMapCreator {

    public static final Map<Character, MapObjectsTypes> SymbolToType = Map.of(
            '_', MapObjectsTypes.Empty,
            'X', MapObjectsTypes.Tank,
            'T', MapObjectsTypes.Tree
    );

    private final String filePath;

    public MapCreatorFromFile(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public List<List<MapObjectsTypes>> CreateMap() {
        List<List<MapObjectsTypes>> map = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                List<MapObjectsTypes> row = new ArrayList<>();
                for (char symbol : line.toCharArray()) {
                    MapObjectsTypes cellType = SymbolToType.get(symbol);
                    if (cellType == null) {
                        throw new IllegalArgumentException("Unknown symbol in map file: '" + symbol + "'");
                    }
                    row.add(cellType);
                }
                map.add(row);
            }

        } catch (IOException e) {
            throw new RuntimeException("Failed to read map file: " + filePath, e);
        }
        validateMapDimensions(map);
        Collections.reverse(map);
        return map;
    }

    private void validateMapDimensions(List<List<MapObjectsTypes>> map) {
        if (map.isEmpty()) {
            return;
        }

        int expectedWidth = map.get(0).size();
        for (int i = 1; i < map.size(); i++) {
            if (map.get(i).size() != expectedWidth) {
                throw new IllegalStateException(
                        String.format("Inconsistent row lengths: row 0 has %d cells, row %d has %d cells",
                                expectedWidth, i, map.get(i).size())
                );
            }
        }
    }
}
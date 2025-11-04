package ru.mipt.bit.platformer.map_creator;

import java.util.*;

public class RandomMapCreator implements IMapCreator {
    final int width;
    final int height;
    final Map<MapObjectsTypes, Integer> objectsCount;

    public RandomMapCreator(int width, int height, Map<MapObjectsTypes, Integer> objectsCount) {
        this.width = width;
        this.height = height;
        this.objectsCount = objectsCount;
    }

    @Override
    public List<List<MapObjectsTypes>> CreateMap() {
        final List<MapObjectsTypes> all_objects = new ArrayList<>(height * width);

        for (Map.Entry<MapObjectsTypes, Integer> entry : objectsCount.entrySet()) {
            MapObjectsTypes objectType = entry.getKey();
            int count = entry.getValue();

            for (int i = 0; i < count; i++) {
                all_objects.add(objectType);
            }
        }

        if (all_objects.size() > height * width) {
            throw new Error("more objects than field size");
        }

        for (int i = all_objects.size(); i < height * width; ++i) {
            all_objects.add(MapObjectsTypes.Empty);
        }

        Collections.shuffle(all_objects);


        final List<List<MapObjectsTypes>> map = new ArrayList<>(height);

        for (int i = 0; i < height; ++i) {
            map.add(new ArrayList<>(width));
            for (int j = 0; j < width; ++j) {
                map.get(i).add(all_objects.get(i * width + j));
            }
        }

        return map;
    }
}

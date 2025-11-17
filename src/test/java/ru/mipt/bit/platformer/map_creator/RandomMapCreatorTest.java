package ru.mipt.bit.platformer.map_creator;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RandomMapCreatorTest {

	@Test
	void createMapShouldHaveRequestedDimensions() {
		int width = 7;
		int height = 5;
		Map<MapObjectsTypes, Integer> objects = new HashMap<>();
		objects.put(MapObjectsTypes.Tree, 6);
		objects.put(MapObjectsTypes.Tank, 3);

		RandomMapCreator creator = new RandomMapCreator(width, height, objects);
		List<List<MapObjectsTypes>> map = creator.CreateMap();

		assertEquals(height, map.size());
		for (List<MapObjectsTypes> row : map) {
			assertEquals(width, row.size());
		}
	}

	@Test
	void createMapShouldContainRequestedCounts() {
		int width = 6;
		int height = 4;
		int treeCount = 5;
		int tankCount = 2;
		Map<MapObjectsTypes, Integer> objects = new HashMap<>();
		objects.put(MapObjectsTypes.Tree, treeCount);
		objects.put(MapObjectsTypes.Tank, tankCount);

		RandomMapCreator creator = new RandomMapCreator(width, height, objects);
		List<List<MapObjectsTypes>> map = creator.CreateMap();

		int trees = 0, tanks = 0, empty = 0;
		for (List<MapObjectsTypes> row : map) {
			for (MapObjectsTypes cell : row) {
				if (cell == MapObjectsTypes.Tree) trees++;
				else if (cell == MapObjectsTypes.Tank) tanks++;
				else if (cell == MapObjectsTypes.Empty) empty++;
			}
		}

		assertEquals(treeCount, trees);
		assertEquals(tankCount, tanks);
		assertEquals(width * height - treeCount - tankCount, empty);
	}

	@Test
	void createMapShouldThrowWhenTooManyObjects() {
		int width = 3;
		int height = 2;
		Map<MapObjectsTypes, Integer> objects = new HashMap<>();
		objects.put(MapObjectsTypes.Tree, 6);
		objects.put(MapObjectsTypes.Tank, 1);

		RandomMapCreator creator = new RandomMapCreator(width, height, objects);
		assertThrows(Error.class, creator::CreateMap);
	}
}

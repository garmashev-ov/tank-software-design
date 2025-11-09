package ru.mipt.bit.platformer.map_creator;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MapCreatorFromFileTest {

	private Path writeTempMap(String... lines) throws IOException {
		Path tmp = Files.createTempFile("map_", ".txt");
		Files.write(tmp, List.of(lines));
		return tmp;
	}

	@Test
	void createMapShouldParseSymbolsAndReverseRows() throws IOException {
		Path file = writeTempMap(
			"_XT_",
			"T__X"
		);

		MapCreatorFromFile creator = new MapCreatorFromFile(file.toString());
		List<List<MapObjectsTypes>> map = creator.CreateMap();

		assertEquals(2, map.size());
		assertEquals(4, map.get(0).size());

		List<MapObjectsTypes> bottomRow = map.get(0);
		assertEquals(MapObjectsTypes.Tank, bottomRow.get(3));
		assertEquals(MapObjectsTypes.Tree, bottomRow.get(0));

		List<MapObjectsTypes> topRow = map.get(1);
		assertEquals(MapObjectsTypes.Empty, topRow.get(0));
		assertEquals(MapObjectsTypes.Tank, topRow.get(1));
		assertEquals(MapObjectsTypes.Tree, topRow.get(2));
	}

	@Test
	void createMapShouldThrowOnUnknownSymbol() throws IOException {
		Path file = writeTempMap("_A_");
		MapCreatorFromFile creator = new MapCreatorFromFile(file.toString());
		assertThrows(IllegalArgumentException.class, creator::CreateMap);
	}

	@Test
	void createMapShouldThrowOnInconsistentRowLengths() throws IOException {
		Path file = writeTempMap(
			"____",
			"___"
		);
		MapCreatorFromFile creator = new MapCreatorFromFile(file.toString());
		assertThrows(IllegalStateException.class, creator::CreateMap);
	}
}

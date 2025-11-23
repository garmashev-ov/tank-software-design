package ru.mipt.bit.platformer.map_creator;

import java.util.List;

public interface IMapCreator {
    List<List<MapObjectsTypes>> CreateMap();
}

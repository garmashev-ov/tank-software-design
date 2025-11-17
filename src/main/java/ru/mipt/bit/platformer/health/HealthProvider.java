package ru.mipt.bit.platformer.health;

import ru.mipt.bit.platformer.game_objects.Entity;

import java.util.HashMap;
import java.util.Map;


public class HealthProvider {
    private final Map<Entity, HealthComponent> healthMap = new HashMap<>();

    public boolean getIsShowHealth() {
        return isShowHealth;
    }

    public void setIsShowHealth(boolean isShowHealth) {
        this.isShowHealth = isShowHealth;
    }

    private boolean isShowHealth = false;

    public void registerEntity(Entity entity, int initialHealth) {
        healthMap.put(entity, new HealthComponent(initialHealth));
    }

    public HealthComponent getHealth(Entity entity) {
        return healthMap.get(entity);
    }

}


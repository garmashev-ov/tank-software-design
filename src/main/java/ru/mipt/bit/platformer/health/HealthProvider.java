package ru.mipt.bit.platformer.health;

import ru.mipt.bit.platformer.Entity;
import ru.mipt.bit.platformer.MovableEntity;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class HealthProvider {
    private final Map<Entity, HealthComponent> healthMap = new ConcurrentHashMap<>();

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


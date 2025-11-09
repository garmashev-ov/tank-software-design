package ru.mipt.bit.platformer.health;


public class HealthComponent {
    private int currentHealth;
    private final int maxHealth;

    public HealthComponent(int maxHealth) {
        this.maxHealth = maxHealth;
        this.currentHealth = maxHealth;
    }

    public float getHealthPercentage() {
        return maxHealth > 0 ? (float) currentHealth / maxHealth : 0f;
    }

    public void setHealth(int health) {
        this.currentHealth = Math.max(0, Math.min(health, maxHealth));
    }

}


package ru.mipt.bit.platformer.health;

 
public class HealthComponent {
    private int currentHealth;
    private final int maxHealth;

    public HealthComponent(int maxHealth) {
        this.maxHealth = maxHealth;
        this.currentHealth = maxHealth;
    }

    public int getCurrentHealth() {
        return currentHealth;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public float getHealthPercentage() {
        return maxHealth > 0 ? (float) currentHealth / maxHealth : 0f;
    }

    public void setHealth(int health) {
        this.currentHealth = Math.max(0, Math.min(health, maxHealth));
    }

    public void takeDamage(int damage) {
        setHealth(currentHealth - damage);
    }

    public void heal(int amount) {
        setHealth(currentHealth + amount);
    }

    public boolean isAlive() {
        return currentHealth > 0;
    }
}


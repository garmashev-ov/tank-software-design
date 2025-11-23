package ru.mipt.bit.platformer.observer;


public interface Observer {
    void onEntityAdded(Object entity);

    void onEntityRemoved(Object entity);
}


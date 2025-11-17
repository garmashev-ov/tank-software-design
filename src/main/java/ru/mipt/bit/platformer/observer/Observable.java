package ru.mipt.bit.platformer.observer;

import java.util.ArrayList;
import java.util.List;


public abstract class Observable {
    private final List<Observer> observers = new ArrayList<>();


    public void subscribe(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void unsubscribe(Observer observer) {
        observers.remove(observer);
    }


    protected void notifyEntityAdded(Object entity) {
        for (Observer observer : new ArrayList<>(observers)) {
            observer.onEntityAdded(entity);
        }
    }

    protected void notifyEntityRemoved(Object entity) {
        for (Observer observer : new ArrayList<>(observers)) {
            observer.onEntityRemoved(entity);
        }
    }
}


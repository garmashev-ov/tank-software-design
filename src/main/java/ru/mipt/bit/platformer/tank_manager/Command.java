package ru.mipt.bit.platformer.tank_manager;


public interface Command {
    /**
     * Выполняет команду
     * @return true, если команда была успешно выполнена, false в противном случае
     */
    boolean execute();
}


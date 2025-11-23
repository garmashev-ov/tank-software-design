package ru.mipt.bit.platformer.game_logic;


public interface Command {
    /**
     * Выполняет команду
     * @return true, если команда была успешно выполнена, false в противном случае
     */
    boolean execute();
}


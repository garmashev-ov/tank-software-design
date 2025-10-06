package ru.mipt.bit.platformer;

import com.badlogic.gdx.Gdx;

import java.util.HashMap;
import java.util.Map;


public class InputHandler {
    private final Map<Integer, Runnable> keyActions;

    public InputHandler() {
        keyActions = new HashMap<>();
    }

    public void bindKey(Runnable action, int... keyCodes) {
        for (int key : keyCodes) {
            keyActions.put(key, action);
        }
    }

    public void handleInput() {
        for (Map.Entry<Integer, Runnable> entry : keyActions.entrySet()) {
            if (Gdx.input.isKeyPressed(entry.getKey())) {
                entry.getValue().run();
            }
        }
    }
}
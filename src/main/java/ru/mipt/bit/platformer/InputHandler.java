package ru.mipt.bit.platformer;

import com.badlogic.gdx.Gdx;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import static com.badlogic.gdx.Input.Keys.*;


@Component
public class InputHandler {
    private final Map<Integer, Runnable> keyActions;
    private final Set<Integer> withReleaseKeys;
    private final Set<Integer> pressedKeys;

    public enum PressType {
        WITH_RELEASE,
        WHEN_PRESSED;
    }

    public InputHandler() {
        keyActions = new HashMap<>();
        pressedKeys = new HashSet<>();
        withReleaseKeys = new HashSet<>();
    }

    public void bindKey(Runnable action, PressType pressType, int... keyCodes) {
        for (int key : keyCodes) {
            keyActions.put(key, action);
        }
        if (pressType == PressType.WITH_RELEASE) {
            for (int key : keyCodes) {
                withReleaseKeys.add(key);
            }
        }
    }

    public void handleInput() {
        for (Map.Entry<Integer, Runnable> entry : keyActions.entrySet()) {
            Integer key = entry.getKey();
            if (Gdx.input.isKeyPressed(key)) {
                if (key == SPACE) {
//                    System.out.println("space pressed");
                }
                if (withReleaseKeys.contains(key)) {
                    if (!pressedKeys.contains(key)) {
                        entry.getValue().run();
                        pressedKeys.add(key);
                    }
                } else {
                    entry.getValue().run();
                }
            } else if (withReleaseKeys.contains(key)) {
                pressedKeys.remove(key);
            }
        }
    }
}
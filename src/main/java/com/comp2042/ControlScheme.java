package com.comp2042;

import javafx.scene.input.KeyCode;

/** Supported player control layouts. */
public enum ControlScheme {
    ARROW_KEYS("Arrow Keys"),
    WASD("WASD");

    private final String label;

    ControlScheme(String label) {
        this.label = label;
    }

    public KeyCode directionFor(KeyCode input) {
        if (this == ARROW_KEYS && input.isArrowKey()) {
            return input;
        }
        if (this == WASD) {
            return switch (input) {
                case W -> KeyCode.UP;
                case A -> KeyCode.LEFT;
                case S -> KeyCode.DOWN;
                case D -> KeyCode.RIGHT;
                default -> null;
            };
        }
        return null;
    }

    @Override
    public String toString() {
        return label;
    }
}

package com.comp2042;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ControlSchemeTest {

    @Test
    void mapsOnlyArrowKeysForTheArrowScheme() {
        assertEquals(KeyCode.UP, ControlScheme.ARROW_KEYS.directionFor(KeyCode.UP));
        assertNull(ControlScheme.ARROW_KEYS.directionFor(KeyCode.W));
    }

    @Test
    void mapsWasdToTheEquivalentDirections() {
        assertEquals(KeyCode.UP, ControlScheme.WASD.directionFor(KeyCode.W));
        assertEquals(KeyCode.LEFT, ControlScheme.WASD.directionFor(KeyCode.A));
        assertEquals(KeyCode.DOWN, ControlScheme.WASD.directionFor(KeyCode.S));
        assertEquals(KeyCode.RIGHT, ControlScheme.WASD.directionFor(KeyCode.D));
        assertNull(ControlScheme.WASD.directionFor(KeyCode.UP));
    }
}

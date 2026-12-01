package com.comp2042;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    @Test
    void usesTheConfiguredBorderRuleIndependentlyOfDifficulty() {
        Game bordersEnabled = new Game(new GameConfig(20, 20, true, 'H', 5, 4, 2, 2, true));
        Game wrappingBorders = new Game(new GameConfig(20, 20, true, 'E', 5, 4, 2, 2, false));

        assertFalse(bordersEnabled.isNoBorder());
        assertTrue(wrappingBorders.isNoBorder());
    }
}

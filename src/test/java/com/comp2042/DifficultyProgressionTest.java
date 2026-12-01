package com.comp2042;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DifficultyProgressionTest {

    private final DifficultyProgression progression = new DifficultyProgression(
            new GameConfig(20, 20, true, 'N', 5, 4, 2.0, 2));

    @Test
    void advancesAtScoreThresholdsAndStopsAtTheMaximumLevel() {
        assertEquals(1, progression.levelForScore(0));
        assertEquals(1, progression.levelForScore(4));
        assertEquals(2, progression.levelForScore(5));
        assertEquals(3, progression.levelForScore(10));
        assertEquals(4, progression.levelForScore(50));
    }

    @Test
    void derivesSpeedObstacleTargetsAndNextThresholdFromTheLevel() {
        assertEquals(8.5, progression.speedForScore(8.5, 0));
        assertEquals(10.5, progression.speedForScore(8.5, 5));
        assertEquals(4, progression.targetObstacleCount(10));
        assertEquals(5, progression.nextLevelScore(0));
        assertEquals(10, progression.nextLevelScore(5));
        assertEquals(-1, progression.nextLevelScore(15));
    }

    @Test
    void rejectsNegativeScores() {
        assertThrows(IllegalArgumentException.class, () -> progression.levelForScore(-1));
    }
}

package com.comp2042;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameRecordsTest {

    @Test
    void keepsTheBestValuesAcrossMultipleGames() {
        GameRecords records = GameRecords.empty()
                .include(20, 5)
                .include(15, 8)
                .include(30, 4);

        assertEquals(30, records.highScore());
        assertEquals(8, records.longestSnakeLength());
    }
}

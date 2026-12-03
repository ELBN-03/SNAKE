package com.comp2042;

/** Immutable best-score and longest-snake record values. */
public record GameRecords(int highScore, int longestSnakeLength) {

    public GameRecords {
        if (highScore < 0 || longestSnakeLength < 0) {
            throw new IllegalArgumentException("Record values cannot be negative.");
        }
    }

    public static GameRecords empty() {
        return new GameRecords(0, 0);
    }

    public GameRecords include(int score, int snakeLength) {
        return new GameRecords(Math.max(highScore, score), Math.max(longestSnakeLength, snakeLength));
    }
}

package com.comp2042;

/**
 * Calculates the deterministic difficulty state for a score in one game session.
 */
public final class DifficultyProgression {
    private final int scorePerLevel;
    private final int maxLevel;
    private final double speedIncrement;
    private final int obstaclesPerLevel;

    public DifficultyProgression(GameConfig config) {
        this.scorePerLevel = config.getScorePerLevel();
        this.maxLevel = config.getMaxLevel();
        this.speedIncrement = config.getSpeedIncrement();
        this.obstaclesPerLevel = config.getObstaclesPerLevel();
    }

    public int levelForScore(int score) {
        if (score < 0) {
            throw new IllegalArgumentException("Score cannot be negative.");
        }
        return Math.min(maxLevel, score / scorePerLevel + 1);
    }

    public double speedForScore(double baseSpeed, int score) {
        return baseSpeed + (levelForScore(score) - 1) * speedIncrement;
    }

    public int targetObstacleCount(int score) {
        return (levelForScore(score) - 1) * obstaclesPerLevel;
    }

    public int nextLevelScore(int score) {
        int level = levelForScore(score);
        return level == maxLevel ? -1 : level * scorePerLevel;
    }
}

package com.comp2042;

/**
 * Immutable settings used to create a game session.
 */
public final class GameConfig {
    private static final int DEFAULT_GRID_WIDTH = 20;
    private static final int DEFAULT_GRID_HEIGHT = 20;
    private static final boolean DEFAULT_POWER_UPS_ENABLED = true;
    private static final boolean DEFAULT_BORDERS_ENABLED = true;
    private static final ControlScheme DEFAULT_CONTROL_SCHEME = ControlScheme.ARROW_KEYS;
    private static final char DEFAULT_DIFFICULTY = 'N';
    private static final int DEFAULT_SCORE_PER_LEVEL = 5;
    private static final int DEFAULT_MAX_LEVEL = 4;
    private static final double DEFAULT_SPEED_INCREMENT = 2.0;
    private static final int DEFAULT_OBSTACLES_PER_LEVEL = 2;

    private final int gridWidth;
    private final int gridHeight;
    private final boolean powerUpsEnabled;
    private final boolean bordersEnabled;
    private final ControlScheme controlScheme;
    private final char difficulty;
    private final int scorePerLevel;
    private final int maxLevel;
    private final double speedIncrement;
    private final int obstaclesPerLevel;

    public GameConfig(int gridWidth, int gridHeight, boolean powerUpsEnabled, char difficulty) {
        this(gridWidth, gridHeight, powerUpsEnabled, difficulty,
                DEFAULT_SCORE_PER_LEVEL, DEFAULT_MAX_LEVEL,
                DEFAULT_SPEED_INCREMENT, DEFAULT_OBSTACLES_PER_LEVEL, DEFAULT_BORDERS_ENABLED, DEFAULT_CONTROL_SCHEME);
    }

    public GameConfig(int gridWidth, int gridHeight, boolean powerUpsEnabled, char difficulty,
                      int scorePerLevel, int maxLevel, double speedIncrement, int obstaclesPerLevel) {
        this(gridWidth, gridHeight, powerUpsEnabled, difficulty, scorePerLevel, maxLevel,
                speedIncrement, obstaclesPerLevel, DEFAULT_BORDERS_ENABLED, DEFAULT_CONTROL_SCHEME);
    }

    public GameConfig(int gridWidth, int gridHeight, boolean powerUpsEnabled, char difficulty,
                      int scorePerLevel, int maxLevel, double speedIncrement, int obstaclesPerLevel,
                      boolean bordersEnabled) {
        this(gridWidth, gridHeight, powerUpsEnabled, difficulty, scorePerLevel, maxLevel,
                speedIncrement, obstaclesPerLevel, bordersEnabled, DEFAULT_CONTROL_SCHEME);
    }

    public GameConfig(int gridWidth, int gridHeight, boolean powerUpsEnabled, char difficulty,
                      int scorePerLevel, int maxLevel, double speedIncrement, int obstaclesPerLevel,
                      boolean bordersEnabled, ControlScheme controlScheme) {
        if (gridWidth < 2 || gridHeight < 2) {
            throw new IllegalArgumentException("The game grid must be at least 2 by 2.");
        }
        if (difficulty != 'E' && difficulty != 'N' && difficulty != 'H') {
            throw new IllegalArgumentException("Difficulty must be E, N, or H.");
        }
        if (scorePerLevel < 1 || maxLevel < 1 || speedIncrement < 0 || obstaclesPerLevel < 0) {
            throw new IllegalArgumentException("Adaptive difficulty settings must be non-negative, with positive level thresholds.");
        }
        if (controlScheme == null) {
            throw new IllegalArgumentException("A control scheme is required.");
        }

        this.gridWidth = gridWidth;
        this.gridHeight = gridHeight;
        this.powerUpsEnabled = powerUpsEnabled;
        this.bordersEnabled = bordersEnabled;
        this.controlScheme = controlScheme;
        this.difficulty = difficulty;
        this.scorePerLevel = scorePerLevel;
        this.maxLevel = maxLevel;
        this.speedIncrement = speedIncrement;
        this.obstaclesPerLevel = obstaclesPerLevel;
    }

    public static GameConfig defaultConfig() {
        return new GameConfig(
                DEFAULT_GRID_WIDTH,
                DEFAULT_GRID_HEIGHT,
                DEFAULT_POWER_UPS_ENABLED,
                DEFAULT_DIFFICULTY,
                DEFAULT_SCORE_PER_LEVEL,
                DEFAULT_MAX_LEVEL,
                DEFAULT_SPEED_INCREMENT,
                DEFAULT_OBSTACLES_PER_LEVEL,
                DEFAULT_BORDERS_ENABLED,
                DEFAULT_CONTROL_SCHEME
        );
    }

    public int getGridWidth() {
        return gridWidth;
    }

    public int getGridHeight() {
        return gridHeight;
    }

    public boolean isPowerUpsEnabled() {
        return powerUpsEnabled;
    }

    public boolean isBordersEnabled() {
        return bordersEnabled;
    }

    public ControlScheme getControlScheme() {
        return controlScheme;
    }

    public char getDifficulty() {
        return difficulty;
    }

    public int getScorePerLevel() {
        return scorePerLevel;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public double getSpeedIncrement() {
        return speedIncrement;
    }

    public int getObstaclesPerLevel() {
        return obstaclesPerLevel;
    }
}

package com.comp2042;

import java.util.prefs.Preferences;

/** Stores local game records through the Java Preferences API. */
public final class PreferencesRecordStore {
    private static final String HIGH_SCORE_KEY = "highScore";
    private static final String LONGEST_SNAKE_KEY = "longestSnakeLength";

    private final Preferences preferences;

    public PreferencesRecordStore() {
        this(Preferences.userNodeForPackage(PreferencesRecordStore.class));
    }

    PreferencesRecordStore(Preferences preferences) {
        this.preferences = preferences;
    }

    public GameRecords load() {
        return new GameRecords(preferences.getInt(HIGH_SCORE_KEY, 0), preferences.getInt(LONGEST_SNAKE_KEY, 0));
    }

    public void save(GameRecords records) {
        preferences.putInt(HIGH_SCORE_KEY, records.highScore());
        preferences.putInt(LONGEST_SNAKE_KEY, records.longestSnakeLength());
    }
}

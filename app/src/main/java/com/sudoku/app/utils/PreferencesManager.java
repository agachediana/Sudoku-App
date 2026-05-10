package com.sudoku.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferencesManager {
    private final SharedPreferences prefs;

    private static final String KEY_MOVE_VALIDATION = "move_by_move_validation";
    private static final String KEY_STOPWATCH = "stopwatch_enabled";
    private static final String KEY_DISPLAY_MODE = "display_mode";
    private static final String KEY_THEME = "theme";
    private static final String KEY_DIFFICULTY = "last_difficulty";

    public PreferencesManager(Context context) {
        prefs = context.getSharedPreferences("sudoku_prefs", Context.MODE_PRIVATE);
    }

    public boolean isMoveByMoveValidation() {
        return prefs.getBoolean(KEY_MOVE_VALIDATION, true);
    }

    public void setMoveByMoveValidation(boolean v) {
        prefs.edit().putBoolean(KEY_MOVE_VALIDATION, v).apply();
    }

    public boolean isStopwatchEnabled() {
        return prefs.getBoolean(KEY_STOPWATCH, true);
    }

    public void setStopwatchEnabled(boolean v) {
        prefs.edit().putBoolean(KEY_STOPWATCH, v).apply();
    }

    public String getDisplayMode() {
        return prefs.getString(KEY_DISPLAY_MODE, "system");
    }

    public void setDisplayMode(String mode) {
        prefs.edit().putString(KEY_DISPLAY_MODE, mode).apply();
    }

    public String getTheme() {
        return prefs.getString(KEY_THEME, "purple");
    }

    public void setTheme(String theme) {
        prefs.edit().putString(KEY_THEME, theme).apply();
    }

    public String getLastDifficulty() {
        return prefs.getString(KEY_DIFFICULTY, "easy");
    }

    public void setLastDifficulty(String difficulty) {
        prefs.edit().putString(KEY_DIFFICULTY, difficulty).apply();
    }
}
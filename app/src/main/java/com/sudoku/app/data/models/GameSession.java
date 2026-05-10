package com.sudoku.app.data.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "game_sessions")
public class GameSession {
    @PrimaryKey(autoGenerate = true)
    public long id = 0;

    public long puzzleId;
    public String difficulty;
    public long timeTakenSeconds;
    public long completedAt;
    public int gameNumber;

    public GameSession(long puzzleId, String difficulty, long timeTakenSeconds, int gameNumber) {
        this.puzzleId = puzzleId;
        this.difficulty = difficulty;
        this.timeTakenSeconds = timeTakenSeconds;
        this.gameNumber = gameNumber;
        this.completedAt = System.currentTimeMillis();
    }
}
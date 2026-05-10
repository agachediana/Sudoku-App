package com.sudoku.app.data.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_progress")
public class UserProgress {
    @PrimaryKey
    public int id = 1;

    public long currentPuzzleId = -1;
    public String currentDifficulty = "easy";
    public String currentBoard = "";
    public int totalGamesPlayed = 0;
    public int currentStreak = 0;
    public String lastPlayedDate = "";
    public long bestTimeEasy = Long.MAX_VALUE;
    public long bestTimeMedium = Long.MAX_VALUE;
    public long bestTimeHard = Long.MAX_VALUE;
}
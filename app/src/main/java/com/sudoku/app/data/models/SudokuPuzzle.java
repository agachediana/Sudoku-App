package com.sudoku.app.data.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sudoku_puzzles")
public class SudokuPuzzle {
    @PrimaryKey(autoGenerate = true)
    public long id = 0;

    public String difficulty;
    public String puzzle;
    public String solution;
    public int globalNumber;

    public SudokuPuzzle(String difficulty, String puzzle, String solution, int globalNumber) {
        this.difficulty = difficulty;
        this.puzzle = puzzle;
        this.solution = solution;
        this.globalNumber = globalNumber;
    }
}
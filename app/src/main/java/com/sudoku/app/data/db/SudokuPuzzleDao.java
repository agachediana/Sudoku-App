package com.sudoku.app.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.sudoku.app.data.models.SudokuPuzzle;
import java.util.List;

@Dao
public interface SudokuPuzzleDao {
    @Query("SELECT * FROM sudoku_puzzles WHERE difficulty = :difficulty ORDER BY RANDOM() LIMIT 1")
    SudokuPuzzle getRandomPuzzle(String difficulty);

    @Query("SELECT * FROM sudoku_puzzles WHERE id = :id")
    SudokuPuzzle getPuzzleById(long id);

    @Query("SELECT COUNT(*) FROM sudoku_puzzles WHERE difficulty = :difficulty")
    int countByDifficulty(String difficulty);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertAll(List<SudokuPuzzle> puzzles);

    @Query("SELECT COUNT(*) FROM sudoku_puzzles")
    int getTotalCount();
}
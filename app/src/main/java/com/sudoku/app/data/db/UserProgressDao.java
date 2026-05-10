package com.sudoku.app.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.sudoku.app.data.models.UserProgress;

@Dao
public interface UserProgressDao {
    @Query("SELECT * FROM user_progress WHERE id = 1")
    LiveData<UserProgress> getProgress();

    @Query("SELECT * FROM user_progress WHERE id = 1")
    UserProgress getProgressSync();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void save(UserProgress progress);

    @Query("UPDATE user_progress SET currentBoard = :board WHERE id = 1")
    void updateBoard(String board);

    @Query("UPDATE user_progress SET totalGamesPlayed = totalGamesPlayed + 1 WHERE id = 1")
    void incrementGamesPlayed();
}
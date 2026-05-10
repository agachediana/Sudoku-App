package com.sudoku.app.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.sudoku.app.data.models.GameSession;
import java.util.List;

@Dao
public interface GameSessionDao {
    @Insert
    void insert(GameSession session);

    @Query("SELECT * FROM game_sessions ORDER BY completedAt DESC")
    LiveData<List<GameSession>> getAllSessions();

    @Query("SELECT * FROM game_sessions ORDER BY completedAt DESC LIMIT 100")
    List<GameSession> getRecentSessions();

    @Query("SELECT MIN(timeTakenSeconds) FROM game_sessions WHERE difficulty = :difficulty")
    Long getBestTime(String difficulty);

    @Query("SELECT COUNT(*) FROM game_sessions WHERE difficulty = :difficulty")
    int countByDifficulty(String difficulty);

    @Query("SELECT COUNT(*) FROM game_sessions")
    int getTotalCount();

    @Query("SELECT * FROM game_sessions WHERE completedAt >= :since ORDER BY completedAt ASC")
    List<GameSession> getSessionsSince(long since);
}
package com.sudoku.app.data.repository;

import androidx.lifecycle.LiveData;
import com.sudoku.app.data.db.GameSessionDao;
import com.sudoku.app.data.db.SudokuDatabase;
import com.sudoku.app.data.db.SudokuPuzzleDao;
import com.sudoku.app.data.db.UserProgressDao;
import com.sudoku.app.data.models.GameSession;
import com.sudoku.app.data.models.SudokuPuzzle;
import com.sudoku.app.data.models.UserProgress;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SudokuRepository {
    private final SudokuPuzzleDao puzzleDao;
    private final GameSessionDao sessionDao;
    private final UserProgressDao progressDao;

    public SudokuRepository(SudokuPuzzleDao puzzleDao, GameSessionDao sessionDao, UserProgressDao progressDao) {
        this.puzzleDao = puzzleDao;
        this.sessionDao = sessionDao;
        this.progressDao = progressDao;
    }

    public SudokuPuzzle getRandomPuzzle(String difficulty) {
        return puzzleDao.getRandomPuzzle(difficulty);
    }

    public SudokuPuzzle getPuzzleById(long id) {
        return puzzleDao.getPuzzleById(id);
    }

    public UserProgress getProgress() {
        return progressDao.getProgressSync();
    }

    public int getTotalGamesCount() {
        return sessionDao.getTotalCount();
    }

    public Long getBestTime(String difficulty) {
        return sessionDao.getBestTime(difficulty);
    }

    public List<GameSession> getRecentSessions() {
        return sessionDao.getRecentSessions();
    }


    public LiveData<UserProgress> getProgressLive() {
        return progressDao.getProgress();
    }

    public LiveData<List<GameSession>> getAllSessions() {
        return sessionDao.getAllSessions();
    }

    public void updateBoard(String board) {
        SudokuDatabase.databaseWriteExecutor.execute(() -> progressDao.updateBoard(board));
    }

    public void completeGame(long puzzleId, String difficulty, long timeSecs, int gameNumber) {
        SudokuDatabase.databaseWriteExecutor.execute(() -> {
            sessionDao.insert(new GameSession(puzzleId, difficulty, timeSecs, gameNumber));
            progressDao.incrementGamesPlayed();
            updateStreakSync();
        });
    }

    private void updateStreakSync() {
        UserProgress progress = progressDao.getProgressSync();
        if (progress == null) return;

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());
        String yesterday = sdf.format(new Date(System.currentTimeMillis() - 86400000L));

        int newStreak = 1;
        if (progress.lastPlayedDate.equals(today)) {
            newStreak = progress.currentStreak;
        } else if (progress.lastPlayedDate.equals(yesterday)) {
            newStreak = progress.currentStreak + 1;
        }

        progress.currentStreak = newStreak;
        progress.lastPlayedDate = today;
        progressDao.save(progress);
    }
}
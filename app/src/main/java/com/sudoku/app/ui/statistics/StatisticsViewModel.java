package com.sudoku.app.ui.statistics;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.sudoku.app.data.db.SudokuDatabase;
import com.sudoku.app.data.models.GameSession;
import com.sudoku.app.data.models.UserProgress;
import com.sudoku.app.data.repository.SudokuRepository;
import java.util.ArrayList;
import java.util.List;

public class StatisticsViewModel extends ViewModel {

    private final SudokuRepository repo;

    private final MutableLiveData<Integer> _streak = new MutableLiveData<>(0);
    public final LiveData<Integer> streak = _streak;

    private final MutableLiveData<long[]> _bestTimes = new MutableLiveData<>(new long[]{Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE});
    public final LiveData<long[]> bestTimes = _bestTimes;

    private final MutableLiveData<List<GameSession>> _sessions = new MutableLiveData<>(new ArrayList<>());
    public final LiveData<List<GameSession>> sessions = _sessions;

    public StatisticsViewModel(SudokuRepository repo) {
        this.repo = repo;
    }

    public void loadStats() {
        SudokuDatabase.databaseWriteExecutor.execute(() -> {
            UserProgress progress = repo.getProgress();
            _streak.postValue(progress != null ? progress.currentStreak : 0);

            Long eBest = repo.getBestTime("easy");
            Long mBest = repo.getBestTime("medium");
            Long hBest = repo.getBestTime("hard");

            long easyBest = eBest != null ? eBest : Long.MAX_VALUE;
            long medBest = mBest != null ? mBest : Long.MAX_VALUE;
            long hardBest = hBest != null ? hBest : Long.MAX_VALUE;

            _bestTimes.postValue(new long[]{easyBest, medBest, hardBest});
            _sessions.postValue(repo.getRecentSessions());
        });
    }
}
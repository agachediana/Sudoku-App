package com.sudoku.app.ui.statistics;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.sudoku.app.data.repository.SudokuRepository;

public class StatisticsViewModelFactory implements ViewModelProvider.Factory {
    private final SudokuRepository repo;

    public StatisticsViewModelFactory(SudokuRepository repo) {
        this.repo = repo;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new StatisticsViewModel(repo);
    }
}
package com.sudoku.app.ui.game;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.sudoku.app.data.db.SudokuDatabase;
import com.sudoku.app.data.models.SudokuPuzzle;
import com.sudoku.app.data.models.UserProgress;
import com.sudoku.app.data.repository.SudokuRepository;
import com.sudoku.app.utils.SudokuValidator;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

public class GameViewModel extends ViewModel {

    private final SudokuRepository repo;

    private final MutableLiveData<SudokuPuzzle> _puzzle = new MutableLiveData<>();
    public final LiveData<SudokuPuzzle> puzzle = _puzzle;

    private final MutableLiveData<int[]> _board = new MutableLiveData<>();
    public final LiveData<int[]> board = _board;

    private final MutableLiveData<Set<Integer>[]> _notes = new MutableLiveData<>();
    public final LiveData<Set<Integer>[]> notes = _notes;

    private final MutableLiveData<boolean[]> _completedNumbers = new MutableLiveData<>();
    public final LiveData<boolean[]> completedNumbers = _completedNumbers;

    private final MutableLiveData<Boolean> _isComplete = new MutableLiveData<>(false);
    public final LiveData<Boolean> isComplete = _isComplete;

    private final MutableLiveData<Long> _elapsedSeconds = new MutableLiveData<>(0L);
    public final LiveData<Long> elapsedSeconds = _elapsedSeconds;

    private final MutableLiveData<Integer> _gameNumber = new MutableLiveData<>(1);
    public final LiveData<Integer> gameNumber = _gameNumber;

    private final MutableLiveData<String> _difficulty = new MutableLiveData<>("easy");
    public final LiveData<String> difficulty = _difficulty;

    private long startTime = 0L;
    private long accumulatedTime = 0L;
    private boolean timerRunning = false;

    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (timerRunning) {
                long elapsed = SystemClock.elapsedRealtime() - startTime;
                _elapsedSeconds.setValue(accumulatedTime + elapsed / 1000);
                timerHandler.postDelayed(this, 1000);
            }
        }
    };

    private static class GameState {
        int[] boardState;
        Set<Integer>[] notesState;

        GameState(int[] b, Set<Integer>[] n) {
            this.boardState = b.clone();
            this.notesState = new HashSet[81];
            for (int i = 0; i < 81; i++) {
                if (n != null && n[i] != null) {
                    this.notesState[i] = new HashSet<>(n[i]);
                } else {
                    this.notesState[i] = new HashSet<>();
                }
            }
        }
    }

    private final Deque<GameState> history = new ArrayDeque<>();
    public long currentPuzzleId = -1L;

    public GameViewModel(SudokuRepository repo) {
        this.repo = repo;
    }

    public void loadPuzzle(String diff) {
        SudokuDatabase.databaseWriteExecutor.execute(() -> {
            SudokuPuzzle p = repo.getRandomPuzzle(diff);
            if (p != null) {
                _puzzle.postValue(p);
                _difficulty.postValue(diff);
                currentPuzzleId = p.id;

                int[] boardArr = SudokuValidator.stringToBoard(p.puzzle);
                _board.postValue(boardArr.clone());

                Set<Integer>[] emptyNotes = new HashSet[81];
                for(int i=0; i<81; i++) emptyNotes[i] = new HashSet<>();
                _notes.postValue(emptyNotes);

                updateCompletedNumbers(boardArr, p.solution);
                history.clear();

                _isComplete.postValue(false);
                accumulatedTime = 0L;
                _elapsedSeconds.postValue(0L);

                int total = repo.getTotalGamesCount();
                _gameNumber.postValue(total + 1);

                new Handler(Looper.getMainLooper()).post(this::startTimer);
            }
        });
    }

    public void loadSavedOrNew(String diff) {
        SudokuDatabase.databaseWriteExecutor.execute(() -> {
            UserProgress progress = repo.getProgress();
            if (progress != null && progress.currentPuzzleId >= 0
                    && progress.currentDifficulty.equals(diff)
                    && !progress.currentBoard.isEmpty()) {

                SudokuPuzzle p = repo.getPuzzleById(progress.currentPuzzleId);
                if (p != null) {
                    _puzzle.postValue(p);
                    _difficulty.postValue(diff);
                    currentPuzzleId = p.id;

                    int[] boardArr = SudokuValidator.stringToBoard(progress.currentBoard);
                    _board.postValue(boardArr);
                    _gameNumber.postValue(progress.totalGamesPlayed + 1);

                    Set<Integer>[] emptyNotes = new HashSet[81];
                    for(int i=0; i<81; i++) emptyNotes[i] = new HashSet<>();
                    _notes.postValue(emptyNotes);

                    updateCompletedNumbers(boardArr, p.solution);
                    history.clear();
                    _isComplete.postValue(false);
                    accumulatedTime = 0L;
                    new Handler(Looper.getMainLooper()).post(this::startTimer);
                    return;
                }
            }
            loadPuzzle(diff);
        });
    }

    public void changeDifficulty(String newDiff) {
        if (newDiff.equals(_difficulty.getValue())) return;
        stopTimer();
        loadPuzzle(newDiff);
    }

    public void saveToHistory(Set<Integer>[] currentNotes) {
        int[] currentBoard = _board.getValue();
        if (currentBoard != null) {
            history.addLast(new GameState(currentBoard, currentNotes));
        }
    }

    public void placeNumber(int row, int col, int num, Set<Integer>[] currentNotes) {
        int[] current = _board.getValue();
        SudokuPuzzle pz = _puzzle.getValue();
        if (current == null || pz == null) return;

        int[] puzzleArr = SudokuValidator.stringToBoard(pz.puzzle);
        if (puzzleArr[row * 9 + col] != 0) return;

        saveToHistory(currentNotes);

        int[] currentClone = current.clone();
        currentClone[row * 9 + col] = num;
        _board.setValue(currentClone);

        updateCompletedNumbers(currentClone, pz.solution);
        checkCompletion(currentClone);
        autosave(currentClone);
    }

    public void clearCell(int row, int col, Set<Integer>[] currentNotes) {
        int[] current = _board.getValue();
        SudokuPuzzle pz = _puzzle.getValue();
        if (current == null || pz == null) return;

        int[] puzzleArr = SudokuValidator.stringToBoard(pz.puzzle);
        if (puzzleArr[row * 9 + col] != 0) return;

        saveToHistory(currentNotes);

        int[] currentClone = current.clone();
        currentClone[row * 9 + col] = 0;
        _board.setValue(currentClone);

        updateCompletedNumbers(currentClone, pz.solution);
        autosave(currentClone);
    }

    public void undo() {
        if (history.isEmpty()) return;
        GameState lastState = history.removeLast();
        _board.setValue(lastState.boardState);
        _notes.setValue(lastState.notesState);

        SudokuPuzzle pz = _puzzle.getValue();
        if (pz != null) {
            updateCompletedNumbers(lastState.boardState, pz.solution);
        }
        autosave(lastState.boardState);
    }

    // NOU: Metoda care calculează ce cifre sunt puse de 9 ori corect
    private void updateCompletedNumbers(int[] currentBoard, String solutionStr) {
        if (currentBoard == null || solutionStr == null) return;
        int[] sol = SudokuValidator.stringToBoard(solutionStr);
        boolean[] completed = new boolean[9];
        int[] counts = new int[10];

        for (int i = 0; i < 81; i++) {
            if (currentBoard[i] != 0 && currentBoard[i] == sol[i]) {
                counts[currentBoard[i]]++;
            }
        }

        for (int i = 1; i <= 9; i++) {
            completed[i - 1] = (counts[i] >= 9);
        }

        _completedNumbers.postValue(completed);
    }

    private void checkCompletion(int[] current) {
        SudokuPuzzle pz = _puzzle.getValue();
        if (pz == null) return;

        int[] sol = SudokuValidator.stringToBoard(pz.solution);
        if (SudokuValidator.isBoardComplete(current, sol)) {
            stopTimer();
            _isComplete.setValue(true);
            repo.completeGame(currentPuzzleId, _difficulty.getValue() != null ? _difficulty.getValue() : "easy",
                    _elapsedSeconds.getValue() != null ? _elapsedSeconds.getValue() : 0L,
                    _gameNumber.getValue() != null ? _gameNumber.getValue() : 1);
        }
    }

    private void autosave(int[] boardArr) {
        repo.updateBoard(SudokuValidator.boardToString(boardArr));
    }

    public void startTimer() {
        if (timerRunning) return;
        timerRunning = true;
        startTime = SystemClock.elapsedRealtime();
        timerHandler.post(timerRunnable);
    }

    public void stopTimer() {
        if (!timerRunning) return;
        timerRunning = false;
        long elapsed = SystemClock.elapsedRealtime() - startTime;
        accumulatedTime += elapsed / 1000;
        timerHandler.removeCallbacks(timerRunnable);
    }

    public String formatTime(long seconds) {
        long m = seconds / 60;
        long s = seconds % 60;
        return String.format("%02d:%02d", m, s);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        stopTimer();
    }
}
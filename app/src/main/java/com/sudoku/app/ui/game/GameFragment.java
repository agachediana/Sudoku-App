package com.sudoku.app.ui.game;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Pair;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.sudoku.app.data.db.SudokuDatabase;
import com.sudoku.app.data.repository.SudokuRepository;
import com.sudoku.app.databinding.FragmentGameBinding;
import com.sudoku.app.utils.PreferencesManager;
import com.sudoku.app.utils.SudokuValidator;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class GameFragment extends Fragment {

    private FragmentGameBinding binding;
    private PreferencesManager prefs;
    private GameViewModel viewModel;

    private boolean isNotesMode = false;
    private final List<Button> numberButtons = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentGameBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefs = new PreferencesManager(requireContext());
        SudokuDatabase db = SudokuDatabase.getInstance(requireContext());
        SudokuRepository repo = new SudokuRepository(db.puzzleDao(), db.sessionDao(), db.progressDao());
        GameViewModelFactory factory = new GameViewModelFactory(repo);

        viewModel = new ViewModelProvider(requireActivity(), factory).get(GameViewModel.class);

        setupDifficultyTabs();
        setupNumberButtons();
        setupActionButtons();
        setupBoard();
        setupObservers();
        applyTheme();

        viewModel.loadSavedOrNew(prefs.getLastDifficulty());
    }

    private void applyTheme() {
        int color = prefs.getTheme().equals("blue") ? Color.parseColor("#3498DB") : Color.parseColor("#9B59B6");
        binding.sudokuBoard.setAccentColor(color);

        for (Button btn : numberButtons) {
            btn.setBackgroundTintList(ColorStateList.valueOf(color));
        }

        if (isNotesMode) {
            binding.btnNotes.setBackgroundTintList(ColorStateList.valueOf(color));
            binding.btnNotes.setColorFilter(Color.WHITE);
        }
    }

    private void setupDifficultyTabs() {
        View[] tabs = {binding.tabEasy, binding.tabMedium, binding.tabHard};
        String[] difficulties = {"easy", "medium", "hard"};

        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            tabs[i].setOnClickListener(v -> {
                for (View tab : tabs) tab.setSelected(false);
                tabs[index].setSelected(true);
                prefs.setLastDifficulty(difficulties[index]);
                viewModel.changeDifficulty(difficulties[index]);
            });
        }
    }

    private void setupNumberButtons() {
        numberButtons.clear();
        numberButtons.add(binding.btn1);
        numberButtons.add(binding.btn2);
        numberButtons.add(binding.btn3);
        numberButtons.add(binding.btn4);
        numberButtons.add(binding.btn5);
        numberButtons.add(binding.btn6);
        numberButtons.add(binding.btn7);
        numberButtons.add(binding.btn8);
        numberButtons.add(binding.btn9);

        for (int i = 0; i < numberButtons.size(); i++) {
            final int num = i + 1;
            numberButtons.get(i).setOnClickListener(v -> {
                Pair<Integer, Integer> cell = binding.sudokuBoard.getSelectedCell();
                int row = cell.first;
                int col = cell.second;

                if (row >= 0 && col >= 0) {
                    Set<Integer>[] currentNotes = binding.sudokuBoard.notes;

                    if (isNotesMode) {
                        viewModel.saveToHistory(currentNotes);
                        binding.sudokuBoard.setNumber(num);
                    } else {
                        viewModel.placeNumber(row, col, num, currentNotes);
                    }
                }
            });
        }
    }

    private void setupActionButtons() {
        binding.btnUndo.setOnClickListener(v -> viewModel.undo());

        binding.btnNotes.setOnClickListener(v -> {
            isNotesMode = !isNotesMode;
            binding.sudokuBoard.notesMode = isNotesMode;

            int activeColor = prefs.getTheme().equals("blue") ?
                    Color.parseColor("#3498DB") : Color.parseColor("#9B59B6");

            if (isNotesMode) {
                binding.btnNotes.setBackgroundTintList(ColorStateList.valueOf(activeColor));
                binding.btnNotes.setAlpha(1.0f);
                binding.btnNotes.setColorFilter(Color.WHITE);
            } else {
                binding.btnNotes.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
                binding.btnNotes.setAlpha(0.5f);
                binding.btnNotes.setColorFilter(null);
            }
        });

        binding.btnClear.setOnClickListener(v -> {
            Pair<Integer, Integer> cell = binding.sudokuBoard.getSelectedCell();
            if (cell.first >= 0 && cell.second >= 0) {
                Set<Integer>[] currentNotes = binding.sudokuBoard.notes;
                viewModel.clearCell(cell.first, cell.second, currentNotes);
                binding.sudokuBoard.notes[cell.first * 9 + cell.second].clear();
                binding.sudokuBoard.refreshBoard();
            }
        });
    }

    private void setupBoard() {
        binding.sudokuBoard.moveByMoveValidation = prefs.isMoveByMoveValidation();
        binding.sudokuBoard.listener = (row, col) -> {
        };
    }

    private void setupObservers() {
        viewModel.puzzle.observe(getViewLifecycleOwner(), puzzle -> {
            if (puzzle == null) return;
            binding.sudokuBoard.puzzle = SudokuValidator.stringToBoard(puzzle.puzzle);
            binding.sudokuBoard.solution = SudokuValidator.stringToBoard(puzzle.solution);
        });

        viewModel.board.observe(getViewLifecycleOwner(), boardArr -> {
            binding.sudokuBoard.board = boardArr;
            binding.sudokuBoard.refreshBoard();
        });

        viewModel.notes.observe(getViewLifecycleOwner(), notesArr -> {
            if (notesArr != null) {
                binding.sudokuBoard.notes = notesArr;
                binding.sudokuBoard.refreshBoard();
            }
        });

        viewModel.completedNumbers.observe(getViewLifecycleOwner(), completed -> {
            if (completed == null || numberButtons.isEmpty()) return;
            for (int i = 0; i < 9; i++) {
                Button btn = numberButtons.get(i);
                if (completed[i]) {
                    btn.setEnabled(false);
                    btn.setAlpha(0.2f);
                } else {
                    btn.setEnabled(true);
                    btn.setAlpha(1.0f);
                }
            }
        });

        viewModel.gameNumber.observe(getViewLifecycleOwner(), num -> {
            binding.tvGameTitle.setText("Sudoku #" + num);
        });

        viewModel.difficulty.observe(getViewLifecycleOwner(), diff -> {
            binding.tabEasy.setSelected(diff.equals("easy"));
            binding.tabMedium.setSelected(diff.equals("medium"));
            binding.tabHard.setSelected(diff.equals("hard"));
        });

        viewModel.elapsedSeconds.observe(getViewLifecycleOwner(), secs -> {
            if (prefs.isStopwatchEnabled()) {
                binding.tvTimer.setVisibility(View.VISIBLE);
                binding.tvTimer.setText(viewModel.formatTime(secs));
            } else {
                binding.tvTimer.setVisibility(View.INVISIBLE);
            }
        });

        viewModel.isComplete.observe(getViewLifecycleOwner(), complete -> {
            if (complete) showCompletionDialog();
        });
    }

    private void showCompletionDialog() {
        String time = viewModel.formatTime(viewModel.elapsedSeconds.getValue() != null ? viewModel.elapsedSeconds.getValue() : 0L);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("🎉 Completed!")
                .setMessage("Finished in " + time + "\n\nGreat job!")
                .setPositiveButton("New Game", (dialog, which) -> {
                    viewModel.loadPuzzle(viewModel.difficulty.getValue() != null ? viewModel.difficulty.getValue() : "easy");
                })
                .setNegativeButton("Close", null)
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (Boolean.FALSE.equals(viewModel.isComplete.getValue())) {
            viewModel.startTimer();
        }
        applyTheme();
        binding.sudokuBoard.moveByMoveValidation = prefs.isMoveByMoveValidation();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
package com.sudoku.app.utils;

import com.sudoku.app.data.db.SudokuPuzzleDao;
import com.sudoku.app.data.models.SudokuPuzzle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class PuzzleSeeder {

    public static void seedPuzzles(SudokuPuzzleDao dao) {
        // Dacă avem deja puzzle-uri în baza de date, nu mai generăm altele noi
        if (dao.getTotalCount() > 0) return;

        List<SudokuPuzzle> puzzles = new ArrayList<>();
        int globalId = 1;

        globalId = generateBatch("easy", 38, 40, puzzles, globalId);
        globalId = generateBatch("medium", 30, 40, puzzles, globalId);
        generateBatch("hard", 25, 40, puzzles, globalId);

        dao.insertAll(puzzles);
    }

    private static int generateBatch(String difficulty, int targetClues, int count, List<SudokuPuzzle> output, int startId) {
        for (int i = 0; i < count; i++) {
            int[][] grid = new int[9][9];


            fillGrid(grid);
            int[][] solvedGrid = copyGrid(grid);


            List<Integer> positions = new ArrayList<>();
            for (int j = 0; j < 81; j++) {
                positions.add(j);
            }
            Collections.shuffle(positions, new Random());

            int currentClues = 81;
            for (int pos : positions) {
                if (currentClues <= targetClues) break;

                int row = pos / 9;
                int col = pos % 9;
                int backup = grid[row][col];

                grid[row][col] = 0;

                if (countSolutions(grid) != 1) {
                    grid[row][col] = backup;
                } else {
                    currentClues--;
                }
            }

            String puzzleStr = boardToString(grid);
            String solutionStr = boardToString(solvedGrid);

            output.add(new SudokuPuzzle(difficulty, puzzleStr, solutionStr, startId++));
        }
        return startId;
    }

    private static boolean fillGrid(int[][] grid) {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (grid[row][col] == 0) {
                    List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9);
                    Collections.shuffle(numbers);

                    for (int value : numbers) {
                        if (isValid(grid, row, col, value)) {
                            grid[row][col] = value;
                            if (fillGrid(grid)) {
                                return true;
                            }
                            grid[row][col] = 0;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }

    private static int countSolutions(int[][] grid) {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (grid[row][col] == 0) {
                    int count = 0;
                    for (int value = 1; value <= 9; value++) {
                        if (isValid(grid, row, col, value)) {
                            grid[row][col] = value;
                            count += countSolutions(grid);
                            grid[row][col] = 0;
                            if (count > 1) return count;
                        }
                    }
                    return count;
                }
            }
        }
        return 1;
    }


    private static boolean isValid(int[][] grid, int row, int col, int value) {

        for (int i = 0; i < 9; i++) {
            if (grid[row][i] == value) return false;
            if (grid[i][col] == value) return false;
        }

        int startRow = (row / 3) * 3;
        int startCol = (col / 3) * 3;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (grid[startRow + i][startCol + j] == value) return false;
            }
        }

        return true;
    }

    private static int[][] copyGrid(int[][] grid) {
        int[][] copy = new int[9][9];
        for (int r = 0; r < 9; r++) {
            System.arraycopy(grid[r], 0, copy[r], 0, 9);
        }
        return copy;
    }

    private static String boardToString(int[][] grid) {
        StringBuilder sb = new StringBuilder(81);
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                sb.append(grid[r][c]);
            }
        }
        return sb.toString();
    }
}
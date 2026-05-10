package com.sudoku.app.utils;

import java.util.Arrays;

public class SudokuValidator {

    public static boolean isValidPlacement(int[] board, int row, int col, int num) {
        for (int c = 0; c < 9; c++) {
            if (board[row * 9 + c] == num) return false;
        }
        for (int r = 0; r < 9; r++) {
            if (board[r * 9 + col] == num) return false;
        }
        int boxRow = (row / 3) * 3;
        int boxCol = (col / 3) * 3;
        for (int r = boxRow; r < boxRow + 3; r++) {
            for (int c = boxCol; c < boxCol + 3; c++) {
                if (board[r * 9 + c] == num) return false;
            }
        }
        return true;
    }

    public static boolean isBoardComplete(int[] board, int[] solution) {
        return Arrays.equals(board, solution);
    }

    public static boolean isConflicting(int[] board, int row, int col) {
        int num = board[row * 9 + col];
        if (num == 0) return false;

        for (int c = 0; c < 9; c++) {
            if (c != col && board[row * 9 + c] == num) return true;
        }
        for (int r = 0; r < 9; r++) {
            if (r != row && board[r * 9 + col] == num) return true;
        }
        int br = (row / 3) * 3;
        int bc = (col / 3) * 3;
        for (int r = br; r < br + 3; r++) {
            for (int c = bc; c < bc + 3; c++) {
                if ((r != row || c != col) && board[r * 9 + c] == num) return true;
            }
        }
        return false;
    }

    public static int[] stringToBoard(String s) {
        int[] board = new int[81];
        StringBuilder padded = new StringBuilder(s == null ? "" : s);
        while (padded.length() < 81) padded.append("0");

        for (int i = 0; i < 81; i++) {
            char c = padded.charAt(i);
            board[i] = Character.isDigit(c) ? Character.getNumericValue(c) : 0;
        }
        return board;
    }

    public static String boardToString(int[] board) {
        StringBuilder sb = new StringBuilder();
        for (int num : board) {
            sb.append(num);
        }
        return sb.toString();
    }
}
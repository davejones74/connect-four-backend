package com.github.davejones74.connect4.ai;

import java.util.ArrayList;
import java.util.List;

public final class Connect4Board {

    public static final int ROWS = 6;
    public static final int COLS = 7;
    public static final int SIZE = ROWS * COLS;
    public static final char EMPTY = 'E';
    public static final char PLAYER1 = 'R';
    public static final char PLAYER2 = 'Y';

    private final char[][] cells = new char[ROWS][COLS];

    public Connect4Board(String serialized) {
        if (serialized == null || serialized.length() != SIZE) {
            throw new IllegalArgumentException("Board must be exactly " + SIZE + " characters");
        }
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                cells[row][col] = serialized.charAt(row * COLS + col);
            }
        }
    }

    public Connect4Board(Connect4Board other) {
        for (int row = 0; row < ROWS; row++) {
            System.arraycopy(other.cells[row], 0, cells[row], 0, COLS);
        }
    }

    public char at(int row, int col) {
        return cells[row][col];
    }

    public int firstEmptyRow(int col) {
        for (int row = ROWS - 1; row >= 0; row--) {
            if (cells[row][col] == EMPTY) {
                return row;
            }
        }
        return -1;
    }

    public boolean canDrop(int col) {
        return col >= 0 && col < COLS && cells[0][col] == EMPTY;
    }

    public boolean drop(int col, char piece) {
        int row = firstEmptyRow(col);
        if (row < 0) {
            return false;
        }
        cells[row][col] = piece;
        return true;
    }

    public void remove(int col) {
        for (int row = 0; row < ROWS; row++) {
            if (cells[row][col] != EMPTY) {
                cells[row][col] = EMPTY;
                return;
            }
        }
    }

    public List<Integer> validColumns() {
        List<Integer> columns = new ArrayList<>(COLS);
        for (int col = 0; col < COLS; col++) {
            if (canDrop(col)) {
                columns.add(col);
            }
        }
        return columns;
    }

    public boolean isFull() {
        for (int col = 0; col < COLS; col++) {
            if (cells[0][col] == EMPTY) {
                return false;
            }
        }
        return true;
    }

    public int countPieces() {
        int count = 0;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (cells[row][col] != EMPTY) {
                    count++;
                }
            }
        }
        return count;
    }

    public boolean connectsFour(int row, int col, char piece) {
        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};
        for (int[] direction : directions) {
            int count = 1;
            count += countDirection(row, col, direction[0], direction[1], piece);
            count += countDirection(row, col, -direction[0], -direction[1], piece);
            if (count >= 4) {
                return true;
            }
        }
        return false;
    }

    public boolean isWinningMove(int col, char piece) {
        int row = firstEmptyRow(col);
        return row >= 0 && connectsFour(row, col, piece);
    }

    private int countDirection(int row, int col, int dr, int dc, char piece) {
        int count = 0;
        int r = row + dr;
        int c = col + dc;
        while (r >= 0 && r < ROWS && c >= 0 && c < COLS && cells[r][c] == piece) {
            count++;
            r += dr;
            c += dc;
        }
        return count;
    }

    public String serialize() {
        StringBuilder builder = new StringBuilder(SIZE);
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                builder.append(cells[row][col]);
            }
        }
        return builder.toString();
    }
}

package com.github.davejones74.connect4.ai;

import com.github.davejones74.connect4.entity.enums.AiLevel;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static com.github.davejones74.connect4.ai.Connect4Board.COLS;
import static com.github.davejones74.connect4.ai.Connect4Board.PLAYER1;
import static com.github.davejones74.connect4.ai.Connect4Board.PLAYER2;

@Service
public class Connect4Ai {

    private static final int WIN_SCORE = 1_000_000;
    private static final int[] COLUMN_ORDER = {3, 2, 4, 1, 5, 0, 6};
    private static final int[] WINDOW_SCORE = {0, 1, 10, 100, 100_000};
    private static final Random RANDOM = new Random();

    public int findBestMove(String board, char aiPiece, AiLevel level) {
        Connect4Board game = new Connect4Board(board);
        List<Integer> valid = game.validColumns();
        if (valid.isEmpty()) {
            throw new IllegalStateException("No legal moves available");
        }

        char opponent = aiPiece == PLAYER1 ? PLAYER2 : PLAYER1;

        for (int col : valid) {
            if (game.isWinningMove(col, aiPiece)) {
                return col;
            }
        }
        for (int col : valid) {
            if (game.isWinningMove(col, opponent)) {
                return col;
            }
        }

        Integer bookMove = openingBook(game);
        if (bookMove != null) {
            return bookMove;
        }

        return search(game, aiPiece, level);
    }

    private int search(Connect4Board game, char aiPiece, AiLevel level) {
        long budgetMs = timeBudgetMs(level);
        int maxDepth = maxDepth(level);
        long deadline = System.nanoTime() + budgetMs * 1_000_000L;

        List<Integer> rootColumns = orderedColumns(game);
        int bestCol = rootColumns.get(0);
        Map<Integer, Integer> bestScores = null;

        for (int depth = 1; depth <= maxDepth; depth++) {
            Map<Integer, Integer> depthScores = new HashMap<>();
            int depthBestCol = bestCol;
            int depthBestScore = Integer.MIN_VALUE;
            try {
                for (int col : rootColumns) {
                    if (System.nanoTime() > deadline) {
                        throw new SearchTimeoutException();
                    }
                    int row = game.firstEmptyRow(col);
                    game.drop(col, aiPiece);
                    int score;
                    if (game.connectsFour(row, col, aiPiece)) {
                        score = WIN_SCORE + depth;
                    } else if (game.isFull()) {
                        score = 0;
                    } else {
                        score = minimax(game, depth - 1, Integer.MIN_VALUE / 2,
                                Integer.MAX_VALUE / 2, opponent(aiPiece), aiPiece, deadline);
                    }
                    game.remove(col);
                    depthScores.put(col, score);
                    if (score > depthBestScore) {
                        depthBestScore = score;
                        depthBestCol = col;
                    }
                }
                bestCol = depthBestCol;
                bestScores = depthScores;
            } catch (SearchTimeoutException e) {
                break;
            }
        }

        if (bestScores == null) {
            return bestCol;
        }
        List<Integer> ranked = bestScores.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .map(Map.Entry::getKey)
                .toList();
        double mistake = mistakeProbability(level);
        if (mistake > 0 && RANDOM.nextDouble() < mistake) {
            int topCount = Math.min(3, ranked.size());
            return ranked.get(RANDOM.nextInt(topCount));
        }
        return ranked.get(0);
    }

    private int minimax(Connect4Board game, int depth, int alpha, int beta, char player,
                        char aiPiece, long deadline) {
        if (System.nanoTime() > deadline) {
            throw new SearchTimeoutException();
        }
        if (depth == 0) {
            return evaluate(game, aiPiece);
        }

        boolean maximizing = player == aiPiece;
        int best = maximizing ? Integer.MIN_VALUE / 2 : Integer.MAX_VALUE / 2;

        for (int col : orderedColumns(game)) {
            int row = game.firstEmptyRow(col);
            game.drop(col, player);
            int score;
            if (game.connectsFour(row, col, player)) {
                score = maximizing ? WIN_SCORE + depth : -WIN_SCORE - depth;
            } else if (game.isFull()) {
                score = 0;
            } else {
                score = minimax(game, depth - 1, alpha, beta, opponent(player), aiPiece, deadline);
            }
            game.remove(col);

            if (maximizing) {
                best = Math.max(best, score);
                alpha = Math.max(alpha, score);
            } else {
                best = Math.min(best, score);
                beta = Math.min(beta, score);
            }
            if (beta <= alpha) {
                break;
            }
        }
        return best;
    }

    private int evaluate(Connect4Board game, char aiPiece) {
        int score = 0;
        for (int row = 0; row < Connect4Board.ROWS; row++) {
            for (int col = 0; col + 3 < COLS; col++) {
                score += windowScore(game, row, col, 0, 1, aiPiece);
            }
        }
        for (int col = 0; col < COLS; col++) {
            for (int row = 0; row + 3 < Connect4Board.ROWS; row++) {
                score += windowScore(game, row, col, 1, 0, aiPiece);
            }
        }
        for (int row = 0; row + 3 < Connect4Board.ROWS; row++) {
            for (int col = 0; col + 3 < COLS; col++) {
                score += windowScore(game, row, col, 1, 1, aiPiece);
            }
        }
        for (int row = 0; row + 3 < Connect4Board.ROWS; row++) {
            for (int col = 3; col < COLS; col++) {
                score += windowScore(game, row, col, 1, -1, aiPiece);
            }
        }
        return score;
    }

    private int windowScore(Connect4Board game, int row, int col, int dr, int dc, char aiPiece) {
        int ai = 0;
        int opponent = 0;
        for (int i = 0; i < 4; i++) {
            char piece = game.at(row + i * dr, col + i * dc);
            if (piece == aiPiece) {
                ai++;
            } else if (piece != Connect4Board.EMPTY) {
                opponent++;
            }
        }
        if (ai > 0 && opponent > 0) {
            return 0;
        }
        if (ai > 0) {
            return WINDOW_SCORE[ai];
        }
        if (opponent > 0) {
            return -WINDOW_SCORE[opponent];
        }
        return 0;
    }

    private Integer openingBook(Connect4Board game) {
        int moveCount = game.countPieces();
        if (moveCount <= 2) {
            if (game.canDrop(3)) {
                return 3;
            }
            for (int i = 1; i <= 3; i++) {
                if (game.canDrop(3 + i)) {
                    return 3 + i;
                }
                if (game.canDrop(3 - i)) {
                    return 3 - i;
                }
            }
        }
        return null;
    }

    private List<Integer> orderedColumns(Connect4Board game) {
        List<Integer> columns = new ArrayList<>(COLS);
        for (int col : COLUMN_ORDER) {
            if (game.canDrop(col)) {
                columns.add(col);
            }
        }
        return columns;
    }

    private char opponent(char player) {
        return player == PLAYER1 ? PLAYER2 : PLAYER1;
    }

    private int maxDepth(AiLevel level) {
        return switch (level) {
            case A1 -> 1;
            case A2 -> 2;
            case A3 -> 3;
            case A4 -> 4;
            case A5 -> 6;
            case A6 -> 8;
            case A7 -> 10;
            case A8 -> 13;
            case A9 -> 16;
            case A10 -> 20;
        };
    }

    private long timeBudgetMs(AiLevel level) {
        return switch (level) {
            case A1 -> 50;
            case A2 -> 100;
            case A3 -> 200;
            case A4 -> 400;
            case A5 -> 800;
            case A6 -> 1_500;
            case A7 -> 2_500;
            case A8 -> 3_500;
            case A9 -> 4_000;
            case A10 -> 5_000;
        };
    }

    private double mistakeProbability(AiLevel level) {
        return switch (level) {
            case A1 -> 0.60;
            case A2 -> 0.40;
            case A3 -> 0.25;
            case A4 -> 0.15;
            case A5 -> 0.08;
            case A6 -> 0.04;
            case A7 -> 0.02;
            case A8 -> 0.01;
            case A9 -> 0.005;
            case A10 -> 0.0;
        };
    }

    private static class SearchTimeoutException extends RuntimeException {
    }
}

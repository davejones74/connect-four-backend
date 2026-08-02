package com.github.davejones74.connect4.ai;

import com.github.davejones74.connect4.entity.enums.AiLevel;
import org.junit.jupiter.api.Test;

import static com.github.davejones74.connect4.ai.Connect4Board.COLS;
import static com.github.davejones74.connect4.ai.Connect4Board.PLAYER1;
import static com.github.davejones74.connect4.ai.Connect4Board.PLAYER2;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Connect4AiTest {

    private final Connect4Ai ai = new Connect4Ai();

    private String board(String row0, String row1, String row2, String row3, String row4, String row5) {
        return row0 + row1 + row2 + row3 + row4 + row5;
    }

    @Test
    void takesImmediateWinningMove() {
        // Red has three in a row at columns 3,4,5; column 2 is blocked by yellow, so only
        // dropping in column 6 completes a four-in-a-row.
        String b = board(
                "EEEEEEE",
                "EEEEEEE",
                "EEEEEEE",
                "EEEEEEE",
                "EEEEEEE",
                "EEYRRRE");
        int move = ai.findBestMove(b, PLAYER1, AiLevel.A1);
        assertEquals(6, move);
    }

    @Test
    void blocksOpponentWinningMove() {
        // Yellow threatens columns 1,2,3 + 4; column 0 is occupied, so red must block at 4.
        String b = board(
                "EEEEEEE",
                "EEEEEEE",
                "EEEEEEE",
                "EEEEEEE",
                "EEEEEEE",
                "RYYYERE");
        int move = ai.findBestMove(b, PLAYER1, AiLevel.A10);
        assertEquals(4, move);
    }

    @Test
    void playsCentreAsFirstMove() {
        String b = board(
                "EEEEEEE",
                "EEEEEEE",
                "EEEEEEE",
                "EEEEEEE",
                "EEEEEEE",
                "EEEEEEE");
        int move = ai.findBestMove(b, PLAYER1, AiLevel.A10);
        assertEquals(3, move);
    }

    @Test
    void alwaysReturnsValidColumn() {
        // Columns 0-4 are full; only columns 5 and 6 are playable.
        String b = board(
                "RYYRYEE",
                "YRYRYEE",
                "RYYRYEE",
                "YRRYYEE",
                "RYYRYEE",
                "YRYRYEE");
        for (AiLevel level : AiLevel.values()) {
            int move = ai.findBestMove(b, PLAYER2, level);
            assertTrue(move >= 0 && move < COLS, "move out of range: " + move);
            assertTrue(move >= 5, "expected one of the open columns, got: " + move);
        }
    }

    @Test
    void prefersWinningMoveOverBlocking() {
        // Red can win immediately by playing column 4; yellow also threatens columns 0,1,2 + 3.
        // The engine must take the win instead of blocking.
        String b = board(
                "EEEEEEE",
                "EEEEEEE",
                "EEEEEEE",
                "EEEEREE",
                "EEEEREE",
                "YYYEREE");
        int move = ai.findBestMove(b, PLAYER1, AiLevel.A10);
        assertEquals(4, move);
    }
}

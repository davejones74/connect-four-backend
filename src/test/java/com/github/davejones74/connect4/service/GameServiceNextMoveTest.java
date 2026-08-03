package com.github.davejones74.connect4.service;

import com.github.davejones74.connect4.dto.GameBoardRequest;
import com.github.davejones74.connect4.dto.GameRequest;
import com.github.davejones74.connect4.dto.GameResponse;
import com.github.davejones74.connect4.dto.NextMoveResponse;
import com.github.davejones74.connect4.entity.GameBoard;
import com.github.davejones74.connect4.entity.enums.AiLevel;
import com.github.davejones74.connect4.entity.enums.GameStatus;
import com.github.davejones74.connect4.entity.enums.GameType;
import com.github.davejones74.connect4.entity.enums.PlayerType;
import com.github.davejones74.connect4.exception.BadRequestException;
import com.github.davejones74.connect4.repository.GameMoveRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class GameServiceNextMoveTest {

    @Autowired
    private GameService gameService;

    @Autowired
    private GameBoardService gameBoardService;

    @Autowired
    private GameMoveRepository gameMoveRepository;

    @Test
    void aiMakesFirstMoveAndFlipsTurn() {
        GameResponse game = gameService.createGame(new GameRequest(
                GameType.HUMAN_VS_AI,
                "Robo",
                "Alice",
                PlayerType.AI,
                AiLevel.A5,
                PlayerType.HUMAN,
                null,
                (short) 1,
                null,
                GameStatus.IN_PROGRESS));
        gameBoardService.createBoard(game.id(), new GameBoardRequest(GameBoard.EMPTY_BOARD));

        NextMoveResponse result = gameService.nextMove(game.id());

        assertEquals(4, result.column());
        assertEquals((short) 2, result.currentTurn());
        assertNull(result.winner());
        assertEquals(GameStatus.IN_PROGRESS, result.status());
        assertEquals(1, result.moveNumber());
        assertEquals(1, gameMoveRepository.countByGameId(game.id()));
    }

    @Test
    void aiTakesWinningMoveAndCompletesGame() {
        // Yellow is about to complete columns 1,2,3,4 on the bottom row.
        String board = "EEEEEEE" +
                "EEEEEEE" +
                "EEEEEEE" +
                "EEEEEEE" +
                "EEEEERE" +
                "RYYYERR";
        GameResponse game = gameService.createGame(new GameRequest(
                GameType.HUMAN_VS_AI,
                "Alice",
                "Robo",
                PlayerType.HUMAN,
                null,
                PlayerType.AI,
                AiLevel.A5,
                (short) 2,
                null,
                GameStatus.IN_PROGRESS));
        gameBoardService.createBoard(game.id(), new GameBoardRequest(board));

        NextMoveResponse result = gameService.nextMove(game.id());

        assertEquals(5, result.column());
        assertNull(result.currentTurn());
        assertEquals((short) 2, result.winner());
        assertEquals(GameStatus.COMPLETED, result.status());
    }

    @Test
    void rejectsWhenNotAiTurn() {
        GameResponse game = gameService.createGame(new GameRequest(
                GameType.HUMAN_VS_AI,
                "Alice",
                "Robo",
                PlayerType.HUMAN,
                null,
                PlayerType.AI,
                AiLevel.A5,
                (short) 1,
                null,
                GameStatus.IN_PROGRESS));
        gameBoardService.createBoard(game.id(), new GameBoardRequest(GameBoard.EMPTY_BOARD));

        assertThrows(BadRequestException.class, () -> gameService.nextMove(game.id()));
    }
}

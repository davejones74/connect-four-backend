package com.github.davejones74.connect4.service;

import com.github.davejones74.connect4.ai.Connect4Ai;
import com.github.davejones74.connect4.ai.Connect4Board;
import com.github.davejones74.connect4.dto.GameRequest;
import com.github.davejones74.connect4.dto.GameResponse;
import com.github.davejones74.connect4.dto.NextMoveResponse;
import com.github.davejones74.connect4.entity.Game;
import com.github.davejones74.connect4.entity.GameBoard;
import com.github.davejones74.connect4.entity.GameMove;
import com.github.davejones74.connect4.entity.enums.AiLevel;
import com.github.davejones74.connect4.entity.enums.GameStatus;
import com.github.davejones74.connect4.entity.enums.PlayerType;
import com.github.davejones74.connect4.exception.BadRequestException;
import com.github.davejones74.connect4.repository.GameBoardRepository;
import com.github.davejones74.connect4.repository.GameMoveRepository;
import com.github.davejones74.connect4.repository.GameRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GameService {

    private final GameRepository gameRepository;
    private final GameBoardRepository gameBoardRepository;
    private final GameMoveRepository gameMoveRepository;
    private final Connect4Ai connect4Ai;

    public GameService(GameRepository gameRepository, GameBoardRepository gameBoardRepository,
                       GameMoveRepository gameMoveRepository, Connect4Ai connect4Ai) {
        this.gameRepository = gameRepository;
        this.gameBoardRepository = gameBoardRepository;
        this.gameMoveRepository = gameMoveRepository;
        this.connect4Ai = connect4Ai;
    }

    @Transactional
    public GameResponse createGame(GameRequest request) {
        validatePlayerTypes(request);
        Game game = new Game();
        applyRequest(game, request);
        game.setStatus(GameStatus.IN_PROGRESS);
        return toResponse(gameRepository.save(game));
    }

    @Transactional
    public GameResponse updateGame(Long id, GameRequest request) {
        Game game = findGame(id);
        validatePlayerTypes(request);
        applyRequest(game, request);
        return toResponse(gameRepository.save(game));
    }

    public List<GameResponse> listGames() {
        return gameRepository.findAllByOrderByIdAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    public GameResponse getGame(Long id) {
        return toResponse(findGame(id));
    }

    @Transactional
    public GameResponse archiveGame(Long id) {
        Game game = findGame(id);
        game.setStatus(GameStatus.ARCHIVED);
        return toResponse(gameRepository.save(game));
    }

    @Transactional
    public GameResponse deleteGame(Long id) {
        Game game = findGame(id);
        gameRepository.delete(game);
        return toResponse(game);
    }

    @Transactional
    public NextMoveResponse nextMove(Long gameId) {
        Game game = findGame(gameId);
        if (game.getStatus() != GameStatus.IN_PROGRESS) {
            throw new BadRequestException("Game is not in progress");
        }
        if (game.getBoard() == null) {
            throw new BadRequestException("Gameboard not found for game id: " + gameId);
        }

        short turn = game.getCurrentTurn();
        PlayerType playerType = turn == 1 ? game.getPlayer1Type() : game.getPlayer2Type();
        if (playerType != PlayerType.AI) {
            throw new BadRequestException("It is not an AI player's turn");
        }
        AiLevel aiLevel = turn == 1 ? game.getPlayer1AiLevel() : game.getPlayer2AiLevel();
        if (aiLevel == null) {
            throw new BadRequestException("AI level is not configured for player " + turn);
        }

        String boardString = game.getBoard().getBoard();
        validateBoardState(boardString, turn);

        Connect4Board board = new Connect4Board(boardString);
        char aiPiece = turn == 1 ? Connect4Board.PLAYER1 : Connect4Board.PLAYER2;
        int column = connect4Ai.findBestMove(boardString, aiPiece, aiLevel);
        int row = board.firstEmptyRow(column);
        board.drop(column, aiPiece);
        String newBoard = board.serialize();

        boolean won = board.connectsFour(row, column, aiPiece);
        boolean draw = !won && board.isFull();

        Short winner = null;
        if (won) {
            winner = turn;
            game.setStatus(GameStatus.COMPLETED);
        } else if (draw) {
            winner = 0;
            game.setStatus(GameStatus.COMPLETED);
        } else {
            game.setCurrentTurn(turn == 1 ? (short) 2 : (short) 1);
        }
        game.setWinner(winner);
        gameRepository.save(game);

        GameBoard gameBoard = game.getBoard();
        gameBoard.setBoard(newBoard);
        gameBoardRepository.save(gameBoard);

        int moveNumber = gameMoveRepository.countByGameId(gameId) + 1;
        GameMove move = new GameMove();
        move.setGame(game);
        move.setPlayer(turn);
        move.setColumn((short) (column + 1));
        move.setMoveNumber((short) moveNumber);
        gameMoveRepository.save(move);

        return new NextMoveResponse(
                gameId,
                column + 1,
                newBoard,
                (won || draw) ? null : game.getCurrentTurn(),
                winner,
                game.getStatus(),
                moveNumber
        );
    }

    private void validateBoardState(String boardString, short turn) {
        int redCount = 0;
        int yellowCount = 0;
        for (int i = 0; i < boardString.length(); i++) {
            char cell = boardString.charAt(i);
            if (cell == Connect4Board.PLAYER1) {
                redCount++;
            } else if (cell == Connect4Board.PLAYER2) {
                yellowCount++;
            }
        }
        if (turn == 1 && redCount != yellowCount) {
            throw new BadRequestException("Board state does not match player 1's turn");
        }
        if (turn == 2 && redCount != yellowCount + 1) {
            throw new BadRequestException("Board state does not match player 2's turn");
        }
    }

    private Game findGame(Long id) {
        return gameRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Game not found with id: " + id));
    }

    private void validatePlayerTypes(GameRequest request) {
        if (request.player1Type() == PlayerType.AI && request.player1AiLevel() == null) {
            throw new BadRequestException("player1AiLevel is required when player1Type is AI");
        }
        if (request.player1Type() == PlayerType.HUMAN && request.player1AiLevel() != null) {
            throw new BadRequestException("player1AiLevel must be null when player1Type is HUMAN");
        }
        if (request.player2Type() == PlayerType.AI && request.player2AiLevel() == null) {
            throw new BadRequestException("player2AiLevel is required when player2Type is AI");
        }
        if (request.player2Type() == PlayerType.HUMAN && request.player2AiLevel() != null) {
            throw new BadRequestException("player2AiLevel must be null when player2Type is HUMAN");
        }
    }

    private void applyRequest(Game game, GameRequest request) {
        game.setGameType(request.gameType());
        game.setPlayer1Name(request.player1Name());
        game.setPlayer2Name(request.player2Name());
        game.setPlayer1Type(request.player1Type());
        game.setPlayer1AiLevel(request.player1AiLevel());
        game.setPlayer2Type(request.player2Type());
        game.setPlayer2AiLevel(request.player2AiLevel());
        game.setCurrentTurn(request.currentTurn() != null ? request.currentTurn() : (short) 1);
        game.setWinner(request.winner());
        if (request.status() != null) {
            game.setStatus(request.status());
        }
    }

    private GameResponse toResponse(Game game) {
        return new GameResponse(
                game.getId(),
                game.getGameType(),
                game.getStatus(),
                game.getPlayer1Name(),
                game.getPlayer2Name(),
                game.getPlayer1Type(),
                game.getPlayer1AiLevel(),
                game.getPlayer2Type(),
                game.getPlayer2AiLevel(),
                game.getCurrentTurn(),
                game.getWinner(),
                game.getCreatedAt(),
                game.getUpdatedAt()
        );
    }
}

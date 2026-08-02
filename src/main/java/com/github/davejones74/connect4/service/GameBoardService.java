package com.github.davejones74.connect4.service;

import com.github.davejones74.connect4.dto.GameBoardRequest;
import com.github.davejones74.connect4.dto.GameBoardResponse;
import com.github.davejones74.connect4.entity.Game;
import com.github.davejones74.connect4.entity.GameBoard;
import com.github.davejones74.connect4.exception.BadRequestException;
import com.github.davejones74.connect4.repository.GameBoardRepository;
import com.github.davejones74.connect4.repository.GameRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GameBoardService {

    private final GameRepository gameRepository;
    private final GameBoardRepository gameBoardRepository;

    public GameBoardService(GameRepository gameRepository, GameBoardRepository gameBoardRepository) {
        this.gameRepository = gameRepository;
        this.gameBoardRepository = gameBoardRepository;
    }

    @Transactional
    public GameBoardResponse createBoard(Long gameId, GameBoardRequest request) {
        Game game = findGame(gameId);
        if (gameBoardRepository.existsByGameId(gameId)) {
            throw new BadRequestException("Gameboard already exists for game id: " + gameId);
        }
        GameBoard board = new GameBoard();
        board.setGame(game);
        board.setBoard(request.board());
        return toResponse(gameBoardRepository.save(board));
    }

    @Transactional
    public GameBoardResponse updateBoard(Long gameId, GameBoardRequest request) {
        findGame(gameId);
        GameBoard board = findBoard(gameId);
        board.setBoard(request.board());
        return toResponse(gameBoardRepository.save(board));
    }

    public GameBoardResponse getBoard(Long gameId) {
        findGame(gameId);
        return toResponse(findBoard(gameId));
    }

    private Game findGame(Long gameId) {
        return gameRepository.findById(gameId)
                .orElseThrow(() -> new BadRequestException("Game not found with id: " + gameId));
    }

    private GameBoard findBoard(Long gameId) {
        return gameBoardRepository.findByGameId(gameId)
                .orElseThrow(() -> new BadRequestException("Gameboard not found for game id: " + gameId));
    }

    private GameBoardResponse toResponse(GameBoard board) {
        return new GameBoardResponse(
                board.getId(),
                board.getGame().getId(),
                board.getBoard(),
                board.getCreatedAt(),
                board.getUpdatedAt()
        );
    }
}

package com.github.davejones74.connect4.controller;

import com.github.davejones74.connect4.dto.GameRequest;
import com.github.davejones74.connect4.dto.GameResponse;
import com.github.davejones74.connect4.dto.NextMoveResponse;
import com.github.davejones74.connect4.service.GameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/games")
@Tag(name = "Games", description = "CRUD operations for Connect4 games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a new game")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Game created"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public GameResponse createGame(@Valid @RequestBody GameRequest request) {
        return gameService.createGame(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing game")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Game updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public GameResponse updateGame(@PathVariable Long id, @Valid @RequestBody GameRequest request) {
        return gameService.updateGame(id, request);
    }

    @GetMapping
    @Operation(summary = "List all games")
    @ApiResponse(responseCode = "200", description = "List of games")
    public List<GameResponse> listGames() {
        return gameService.listGames();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a game by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Game found"),
            @ApiResponse(responseCode = "400", description = "Game not found")
    })
    public GameResponse getGame(@PathVariable Long id) {
        return gameService.getGame(id);
    }

    @PatchMapping("/{id}/archive")
    @Operation(summary = "Archive a game by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Game archived"),
            @ApiResponse(responseCode = "400", description = "Game not found")
    })
    public GameResponse archiveGame(@PathVariable Long id) {
        return gameService.archiveGame(id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a game and its gameboard by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Game deleted"),
            @ApiResponse(responseCode = "400", description = "Game not found")
    })
    public GameResponse deleteGame(@PathVariable Long id) {
        return gameService.deleteGame(id);
    }

    @PostMapping("/{id}/next-move")
    @Operation(summary = "Let the AI player make the next move")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "AI move played"),
            @ApiResponse(responseCode = "400", description = "Invalid request or game not found")
    })
    public NextMoveResponse nextMove(@PathVariable Long id) {
        return gameService.nextMove(id);
    }
}

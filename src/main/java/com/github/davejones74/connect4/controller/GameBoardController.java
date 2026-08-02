package com.github.davejones74.connect4.controller;

import com.github.davejones74.connect4.dto.GameBoardRequest;
import com.github.davejones74.connect4.dto.GameBoardResponse;
import com.github.davejones74.connect4.service.GameBoardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/games/{gameId}/board")
@Tag(name = "GameBoards", description = "Operations for the gameboard associated with a game")
public class GameBoardController {

    private final GameBoardService gameBoardService;

    public GameBoardController(GameBoardService gameBoardService) {
        this.gameBoardService = gameBoardService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a gameboard to a game")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Gameboard created"),
            @ApiResponse(responseCode = "400", description = "Invalid request or game not found")
    })
    public GameBoardResponse addBoard(@PathVariable Long gameId, @Valid @RequestBody GameBoardRequest request) {
        return gameBoardService.createBoard(gameId, request);
    }

    @PutMapping
    @Operation(summary = "Update the gameboard of a game")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Gameboard updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request or gameboard not found")
    })
    public GameBoardResponse updateBoard(@PathVariable Long gameId, @Valid @RequestBody GameBoardRequest request) {
        return gameBoardService.updateBoard(gameId, request);
    }

    @GetMapping
    @Operation(summary = "Get the gameboard of a game")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Gameboard found"),
            @ApiResponse(responseCode = "400", description = "Game or gameboard not found")
    })
    public GameBoardResponse getBoard(@PathVariable Long gameId) {
        return gameBoardService.getBoard(gameId);
    }
}

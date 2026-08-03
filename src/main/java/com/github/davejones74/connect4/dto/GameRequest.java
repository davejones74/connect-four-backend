package com.github.davejones74.connect4.dto;

import com.github.davejones74.connect4.entity.enums.AiLevel;
import com.github.davejones74.connect4.entity.enums.GameStatus;
import com.github.davejones74.connect4.entity.enums.GameType;
import com.github.davejones74.connect4.entity.enums.PlayerType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GameRequest(
        @NotNull(message = "gameType is required")
        GameType gameType,

        @NotBlank(message = "player1Name is required")
        @Size(max = 255, message = "player1Name must be at most 255 characters")
        String player1Name,

        @NotBlank(message = "player2Name is required")
        @Size(max = 255, message = "player2Name must be at most 255 characters")
        String player2Name,

        @NotNull(message = "player1Type is required")
        PlayerType player1Type,

        AiLevel player1AiLevel,

        @NotNull(message = "player2Type is required")
        PlayerType player2Type,

        AiLevel player2AiLevel,

        @Min(value = 1, message = "currentTurn must be 1 or 2")
        @Max(value = 2, message = "currentTurn must be 1 or 2")
        Short currentTurn,

        @Min(value = 0, message = "winner must be 0, 1 or 2")
        @Max(value = 2, message = "winner must be 0, 1 or 2")
        Short winner,

        GameStatus status
) {
}

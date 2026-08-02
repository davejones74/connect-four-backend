package com.github.davejones74.connect4.dto;

import com.github.davejones74.connect4.entity.enums.AiLevel;
import com.github.davejones74.connect4.entity.enums.GameStatus;
import com.github.davejones74.connect4.entity.enums.GameType;
import com.github.davejones74.connect4.entity.enums.PlayerType;

import java.time.OffsetDateTime;

public record GameResponse(
        Long id,
        GameType gameType,
        GameStatus status,
        String player1Name,
        String player2Name,
        PlayerType player1Type,
        AiLevel player1AiLevel,
        PlayerType player2Type,
        AiLevel player2AiLevel,
        Short currentTurn,
        Short winner,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}

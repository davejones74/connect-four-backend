package com.github.davejones74.connect4.dto;

import com.github.davejones74.connect4.entity.enums.GameStatus;

public record NextMoveResponse(
        Long gameId,
        int column,
        String board,
        Short currentTurn,
        Short winner,
        GameStatus status,
        int moveNumber
) {
}

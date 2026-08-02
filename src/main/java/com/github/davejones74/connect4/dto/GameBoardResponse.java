package com.github.davejones74.connect4.dto;

import java.time.OffsetDateTime;

public record GameBoardResponse(
        Long id,
        Long gameId,
        String board,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}

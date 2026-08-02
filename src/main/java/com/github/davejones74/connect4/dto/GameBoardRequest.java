package com.github.davejones74.connect4.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record GameBoardRequest(
        @NotBlank(message = "board is required")
        @Pattern(regexp = "[ERY]{42}", message = "board must be exactly 42 characters using only E (empty), R (red) or Y (yellow)")
        String board
) {
}

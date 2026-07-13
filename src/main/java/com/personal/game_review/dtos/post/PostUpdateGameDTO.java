package com.personal.game_review.dtos.post;

import jakarta.validation.constraints.NotNull;

public record PostUpdateGameDTO(
        @NotNull(message = "Game ID is required.")
        Long gameId
) {
}

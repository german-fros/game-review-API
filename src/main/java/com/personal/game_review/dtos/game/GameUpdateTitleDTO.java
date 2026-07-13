package com.personal.game_review.dtos.game;

import jakarta.validation.constraints.NotBlank;

public record GameUpdateTitleDTO(
        @NotBlank
        String title
) {
}

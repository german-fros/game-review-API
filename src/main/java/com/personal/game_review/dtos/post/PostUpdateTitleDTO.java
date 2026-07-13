package com.personal.game_review.dtos.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostUpdateTitleDTO(
        @NotBlank(message = "Title is required.")
        @Size(max = 150, message = "Title cannot exceed 150 characters.")
        String title
) {
}

package com.personal.game_review.dtos.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostUpdateContentDTO(
        @NotBlank(message = "Content is required.")
        @Size(max = 5000, message = "Content cannot surpass 5000 characters!")
        String content
) {
}

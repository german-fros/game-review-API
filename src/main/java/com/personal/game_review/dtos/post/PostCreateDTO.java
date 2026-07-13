package com.personal.game_review.dtos.post;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.Range;

public record PostCreateDTO(
        @NotBlank(message = "Title is required.")
        @Size(max = 150, message = "Title cannot exceed 150 characters.")
        String title,

        @NotBlank(message = "Content is required.")
        @Size(max = 5000, message = "Content cannot surpass 5000 characters!")
        String content,

        @NotNull(message = "Game ID is required.")
        Long gameId,

        @Range(min = 1, max = 5, message = "Stars should range between 1 and 5.")
        Integer stars
) {}
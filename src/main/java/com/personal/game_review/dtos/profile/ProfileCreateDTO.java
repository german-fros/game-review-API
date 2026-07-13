package com.personal.game_review.dtos.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileCreateDTO(
        @NotBlank(message = "Username is required.")
        @Size(max = 50, message = "Username cannot exceed 50 characters.")
        String username,

        @Size(max = 500, message = "Bio cannot exceed 500 characters.")
        String bio
) {}

package com.personal.game_review.dtos.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileUpdateUsernameDTO(
        @NotBlank(message = "Username is required.")
        @Size(min = 8, max = 25)
        String username
) {}

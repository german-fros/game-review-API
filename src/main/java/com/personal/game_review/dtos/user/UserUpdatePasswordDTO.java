package com.personal.game_review.dtos.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserUpdatePasswordDTO(
        @NotBlank
        @Size(min = 8, max = 20)
        String password
) {}

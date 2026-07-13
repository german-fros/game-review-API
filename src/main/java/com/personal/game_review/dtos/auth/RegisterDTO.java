package com.personal.game_review.dtos.auth;

import com.personal.game_review.domain.enums.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterDTO(
        @NotBlank(message = "Login is required.")
        @Size(min = 8, max=25)
        String login,

        @NotBlank(message = "Password is required.")
        @Size(min = 8, max=25)
        String password,

        @NotNull(message = "Role is required.")
        UserRole role
) {
}

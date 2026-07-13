package com.personal.game_review.dtos.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserUpdateEmailDTO (
        @NotBlank(message = "email cannot be empty")
        @Email(message = "invalid email format")
        String email
) {}

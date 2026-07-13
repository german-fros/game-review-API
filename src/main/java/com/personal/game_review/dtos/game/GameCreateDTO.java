package com.personal.game_review.dtos.game;

import com.personal.game_review.domain.enums.GamePlatform;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GameCreateDTO(
        @NotBlank
        String title,

        @NotNull
        GamePlatform platform
) {}

package com.personal.game_review.dtos.game;

import com.personal.game_review.domain.enums.GamePlatform;
import jakarta.validation.constraints.NotNull;

public record GameUpdatePlatformDTO(
        @NotNull
        GamePlatform platform
) {
}

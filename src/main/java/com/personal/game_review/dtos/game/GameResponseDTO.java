package com.personal.game_review.dtos.game;

import com.personal.game_review.domain.Game;
import com.personal.game_review.domain.enums.GamePlatform;

public record GameResponseDTO(
        Long id,
        String title,
        String slug,
        GamePlatform platform

) {
    public static GameResponseDTO fromEntity(Game game) {
        return new GameResponseDTO(
                game.getId(),
                game.getTitle(),
                game.getSlug(),
                game.getPlatform()
        );
    }
}

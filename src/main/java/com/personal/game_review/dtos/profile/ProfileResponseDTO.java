package com.personal.game_review.dtos.profile;

import com.personal.game_review.domain.Profile;

public record ProfileResponseDTO(
        Long id,
        Long userId,
        String username,
        String slug,
        String bio
) {
    public static ProfileResponseDTO fromEntity(Profile profile) {
        return new ProfileResponseDTO(
                profile.getId(),
                profile.getUser().getId(),
                profile.getUsername(),
                profile.getSlug(),
                profile.getBio()
        );
    }
}

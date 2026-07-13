package com.personal.game_review.dtos.post;

import com.personal.game_review.domain.Post;

public record PostResponseDTO(
        Long id,
        String title,
        String slug,
        String content,
        Integer stars,
        Long gameId,
        String gameTitle,
        Long profileId,
        String profileUsername
) {
    public static PostResponseDTO fromEntity(Post post) {
        return new PostResponseDTO(
                post.getId(),
                post.getTitle(),
                post.getSlug(),
                post.getContent(),
                post.getStars(),
                post.getGame() != null ? post.getGame().getId() : null,
                post.getGame() != null ? post.getGame().getTitle() : null,
                post.getProfile() != null ? post.getProfile().getId() : null,
                post.getProfile() != null ? post.getProfile().getUsername() : null
        );
    }
}

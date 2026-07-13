package com.personal.game_review.dtos.profile;

import jakarta.validation.constraints.Size;

public record ProfileUpdateBioDTO(
        @Size(max = 500, message = "Bio cannot exceed 500 characters.")
        String bio
) {}

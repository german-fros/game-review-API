package com.personal.game_review.dtos.post;

import org.hibernate.validator.constraints.Range;

public record PostUpdateStarsDTO(
        @Range(min = 1, max = 5, message = "Stars should range between 1 and 5.")
        Integer stars
) {
}

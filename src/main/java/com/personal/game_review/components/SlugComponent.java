package com.personal.game_review.components;

import com.github.slugify.Slugify;
import org.springframework.stereotype.Component;

@Component
public class SlugComponent {
    private final Slugify slugify = Slugify.builder().build();

    public String generate(String input) {
        if (input == null || input.isBlank()) {
            return "";
        }
        return slugify.slugify(input);
    }
}

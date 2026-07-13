package com.personal.game_review.controllers;

import com.personal.game_review.domain.MyUserDetails;
import com.personal.game_review.dtos.post.*;
import com.personal.game_review.services.PostService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.security.core.Authentication;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/posts")
public class PostController {
    // Constructor
    @Autowired
    private PostService postService;

    // Methods
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<PostResponseDTO>> index() {
        return ResponseEntity.ok(postService.findAll());
    }

//    @GetMapping("/my")
//    @PreAuthorize("hasRole('USER')")
//    public ResponseEntity<List<PostResponseDTO>> myPosts() {
//        return ResponseEntity.ok(postService.findAll());
//    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<PostResponseDTO> store(
            @Valid @RequestBody PostCreateDTO dto,
            Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
            Long currentUserId = userDetails.getUser().getId();

            PostResponseDTO createdPost = postService.create(dto, currentUserId);

            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(createdPost.id())
                    .toUri();

            return  ResponseEntity.created(location).body(createdPost);
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<PostResponseDTO> show(@PathVariable Long id) {
        return ResponseEntity.ok(postService.findById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<PostResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody PostCreateDTO dto,
            Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
            Long currentUserId = userDetails.getUser().getId();

            PostResponseDTO updatedPost = postService.update(id, dto, currentUserId);

            return ResponseEntity.ok(updatedPost);
        }

        return ResponseEntity.status(401).build();
    }

    @PatchMapping("/{id}/title")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<PostResponseDTO> updateTitle(
            @PathVariable Long id,
            @Valid @RequestBody PostUpdateTitleDTO dto,
            Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
            Long currentUserId = userDetails.getUser().getId();

            PostResponseDTO updatedPost = postService.updateTitle(id, dto, currentUserId);

            return ResponseEntity.ok(updatedPost);
        }

        return ResponseEntity.status(401).build();
    }

    @PatchMapping("/{id}/content")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<PostResponseDTO> updateContent(
            @PathVariable Long id,
            @Valid @RequestBody PostUpdateContentDTO dto,
            Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
            Long currentUserId = userDetails.getUser().getId();

            PostResponseDTO updatedPost = postService.updateContent(id, dto, currentUserId);

            return ResponseEntity.ok(updatedPost);
        }

        return ResponseEntity.status(401).build();
    }

    @PatchMapping("/{id}/game")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<PostResponseDTO> updateGame(
            @PathVariable Long id,
            @Valid @RequestBody PostUpdateGameDTO dto,
            Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
            Long currentUserId = userDetails.getUser().getId();

            PostResponseDTO updatedPost = postService.updateGame(id, dto, currentUserId);

            return ResponseEntity.ok(updatedPost);
        }

        return ResponseEntity.status(401).build();
    }

    @PatchMapping("/{id}/stars")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<PostResponseDTO> updateStars(
            @PathVariable Long id,
            @Valid @RequestBody PostUpdateStarsDTO dto,
            Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
            Long currentUserId = userDetails.getUser().getId();

            PostResponseDTO updatedPost = postService.updateStars(id, dto, currentUserId);

            return ResponseEntity.ok(updatedPost);
        }

        return ResponseEntity.status(401).build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
            Long currentUserId = userDetails.getUser().getId();

            postService.delete(id, currentUserId);
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.status(401).build();
    }
}

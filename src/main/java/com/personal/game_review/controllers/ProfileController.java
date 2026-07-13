package com.personal.game_review.controllers;

import com.personal.game_review.domain.MyUserDetails;
import com.personal.game_review.dtos.profile.*;
import com.personal.game_review.services.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/profiles")
public class ProfileController {
    private final ProfileService profileService;

    // Constructor
    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    // Methods
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<ProfileResponseDTO>> index() {
        return ResponseEntity.ok(profileService.findAll());
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ProfileResponseDTO> store(
            @Valid @RequestBody ProfileCreateDTO dto,
            Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
            Long actualUserId = userDetails.getUser().getId();

            ProfileResponseDTO createdProfile = profileService.create(dto, actualUserId);

            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(createdProfile.id())
                    .toUri();

            return ResponseEntity.created(location).body(createdProfile);
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ProfileResponseDTO> show(@PathVariable Long id) {
        return ResponseEntity.ok(profileService.findById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ProfileResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody ProfileCreateDTO dto,
            Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
            Long actualUserId = userDetails.getUser().getId();

            ProfileResponseDTO updatedProfile = profileService.update(id, dto, actualUserId);

            return ResponseEntity.ok(updatedProfile);
        }

        return ResponseEntity.status(401).build();
    }

    @PatchMapping("/{id}/username")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ProfileResponseDTO> updateUsername(
            @PathVariable Long id,
            @Valid @RequestBody ProfileUpdateUsernameDTO dto,
            Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
            Long actualUserId = userDetails.getUser().getId();

            ProfileResponseDTO updatedProfile = profileService.updateUsername(id, dto, actualUserId);

            return ResponseEntity.ok(updatedProfile);
        }

        return ResponseEntity.status(401).build();
    }

    @PatchMapping("/{id}/bio")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ProfileResponseDTO> updateBio(
            @PathVariable Long id,
            @Valid @RequestBody ProfileUpdateBioDTO dto,
            Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
            Long actualUserId = userDetails.getUser().getId();

            ProfileResponseDTO updatedProfile = profileService.updateBio(id, dto, actualUserId);

            return ResponseEntity.ok(updatedProfile);
        }

        return ResponseEntity.status(401).build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
            Long actualUserId = userDetails.getUser().getId();

            profileService.delete(id, actualUserId);
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.status(401).build();
    }
}

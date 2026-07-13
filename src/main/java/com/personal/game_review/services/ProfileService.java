package com.personal.game_review.services;

import com.personal.game_review.components.SlugComponent;
import com.personal.game_review.domain.Profile;
import com.personal.game_review.domain.User;
import com.personal.game_review.dtos.profile.*;
import com.personal.game_review.infra.exceptions.ResourceOwnershipException;
import com.personal.game_review.repositories.ProfileRepository;
import com.personal.game_review.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfileService {
    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final SlugComponent slugComponent;

    // Methods
    public List<ProfileResponseDTO> findAll() {
        List<Profile> profile = profileRepository.findAll();

        return profile.stream()
                .map(ProfileResponseDTO::fromEntity)
                .toList();
    }

    @Transactional
    public ProfileResponseDTO create(ProfileCreateDTO dto, Long ownerId) {
        User user = userRepository.findById(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("User not found."));

        if(profileRepository.existsByUsername(dto.username())) {
            throw new IllegalArgumentException("Username '" + dto.username() + "' is already taken.");
        }

        Profile profile = new Profile();
        profile.setUsername(dto.username());
        profile.setSlug(slugComponent.generate(dto.username()));
        profile.setBio(dto.bio());
        profile.setUser(user);
        Profile createdProfile = profileRepository.save(profile);

        return ProfileResponseDTO.fromEntity(createdProfile);
    }

    public ProfileResponseDTO findById(Long id) {
        Profile profile =  profileRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Profile with ID " + id + " not found."));

        return ProfileResponseDTO.fromEntity(profile);
    }

    @Transactional
    public ProfileResponseDTO update(Long id, ProfileCreateDTO dto, Long ownerId) {
        Profile profile = profileRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Profile with ID " + id + " not found."));

        User user = userRepository.findById(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("User not found."));

        if (!profile.getUser().getId().equals(user.getId())) {
            throw new ResourceOwnershipException("You do not have permission to modify this profile.");
        }

        if (!profile.getUsername().equals(dto.username())) {
            if(profileRepository.existsByUsername(dto.username())) {
                throw new IllegalArgumentException("Username '" + dto.username() + "' is already taken.");
            }

            profile.setUsername(dto.username());
            profile.setSlug(slugComponent.generate(dto.username()));
        }

        profile.setBio(dto.bio());
        Profile updatedProfile = profileRepository.save(profile);

        return ProfileResponseDTO.fromEntity(updatedProfile);
    }

    @Transactional
    public ProfileResponseDTO updateUsername(Long id, ProfileUpdateUsernameDTO dto, Long ownerId) {
        Profile profile = profileRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Profile with ID " + id + " not found."));

        User user = userRepository.findById(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("User not found."));

        if (!profile.getUser().getId().equals(user.getId())) {
            throw new ResourceOwnershipException("You do not have permission to modify this profile.");
        }

        if (!profile.getUsername().equals(dto.username()) && profileRepository.existsByUsername(dto.username())) {
            throw new IllegalArgumentException("Username '" + dto.username() + "' is already taken.");
        }

        profile.setUsername(dto.username());
        profile.setSlug(slugComponent.generate(dto.username()));
        Profile updatedProfile = profileRepository.save(profile);

        return ProfileResponseDTO.fromEntity(updatedProfile);
    }

    @Transactional
    public ProfileResponseDTO updateBio(Long id, ProfileUpdateBioDTO dto, Long ownerId) {
        Profile profile = profileRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Profile with ID " + id + " not found."));

        User user = userRepository.findById(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("User not found."));

        if (!profile.getUser().getId().equals(user.getId())) {
            throw new ResourceOwnershipException("You do not have permission to modify this profile.");
        }

        profile.setBio(dto.bio());
        Profile updatedProfile = profileRepository.save(profile);

        return ProfileResponseDTO.fromEntity(updatedProfile);
    }

    @Transactional
    public void delete(Long id, Long ownerId) {
        Profile profile = profileRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Profile with ID " + id + " not found."));

        User user = userRepository.findById(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("User not found."));

        if (!profile.getUser().getId().equals(user.getId())) {
            throw new ResourceOwnershipException("You do not have permission to modify this profile.");
        }

        profileRepository.delete(profile);
    }
}

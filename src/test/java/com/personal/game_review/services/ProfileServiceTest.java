package com.personal.game_review.services;

import com.personal.game_review.components.SlugComponent;
import com.personal.game_review.domain.Profile;
import com.personal.game_review.domain.User;
import com.personal.game_review.dtos.profile.ProfileCreateDTO;
import com.personal.game_review.dtos.profile.ProfileResponseDTO;
import com.personal.game_review.dtos.profile.ProfileUpdateBioDTO;
import com.personal.game_review.dtos.profile.ProfileUpdateUsernameDTO;
import com.personal.game_review.infra.exceptions.ResourceOwnershipException;
import com.personal.game_review.repositories.ProfileRepository;
import com.personal.game_review.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class ProfileServiceTest {

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SlugComponent  slugComponent;

    @InjectMocks
    private ProfileService profileService;

    // profileService.findAll()
    @Test
    void findAll_whenProfileExists_shouldListAllProfiles() {
        User user1 = new User();
        user1.setId(1L);

        Profile existingProfile1 = new Profile();
        existingProfile1.setId(1L);
        existingProfile1.setUser(user1);
        existingProfile1.setUsername("User 1");
        existingProfile1.setSlug("user-1");
        existingProfile1.setBio("Bio 1");

        List<Profile> profiles = List.of(existingProfile1);
        Mockito.when(profileRepository.findAll()).thenReturn(profiles);

        List<ProfileResponseDTO> result = profileService.findAll();

        assertNotNull(result);
        assertEquals(1, result.size());

        assertEquals(1L, result.getFirst().id());
        assertEquals(1L, result.getFirst().userId());
        assertEquals("User 1", result.getFirst().username());

        Mockito.verify(profileRepository, Mockito.times(1)).findAll();
    }
    @Test
    void findAll_whenNoProfileExists_shouldReturnEmptyList() {
        List<Profile> profiles = List.of();
        Mockito.when(profileRepository.findAll()).thenReturn(profiles);

        List<ProfileResponseDTO> result = profileService.findAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        Mockito.verify(profileRepository, Mockito.times(1)).findAll();
    }

    // profileService.create()
    @Test
    void create_whenUserExistsAndValuesAreValid_shouldCreateProfile() {
        User user = new User();
        user.setId(1L);

        ProfileCreateDTO dto = new ProfileCreateDTO("Username 1", "Bio 1");

        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        Mockito.when(profileRepository.existsByUsername("Username 1")).thenReturn(false);
        Mockito.when(slugComponent.generate("Username 1")).thenReturn("username-1");
        Mockito.when(profileRepository.save(Mockito.any(Profile.class))).thenAnswer(invocation -> {
            Profile createdProfile = invocation.getArgument(0);
            createdProfile.setId(100L);
            return createdProfile;
        });

        ProfileResponseDTO result = profileService.create(dto, 1L);

        ArgumentCaptor<Profile> profileCaptor = ArgumentCaptor.forClass(Profile.class);

        Mockito.verify(profileRepository, Mockito.times(1)).save(profileCaptor.capture());

        Profile insideProfile = profileCaptor.getValue();

        assertNotNull(insideProfile);
        assertEquals(100L, insideProfile.getId());
        assertEquals(1L, insideProfile.getUser().getId());
        assertEquals("Username 1", insideProfile.getUsername());
        assertEquals("username-1", insideProfile.getSlug());
        assertEquals("Bio 1", insideProfile.getBio());

        assertNotNull(result);
        assertEquals(100L, result.id());
        assertEquals("Username 1", result.username());

        Mockito.verify(userRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(profileRepository, Mockito.times(1)).existsByUsername("Username 1");
        Mockito.verify(slugComponent, Mockito.times(1)).generate("Username 1");
    }
    @Test
    void create_whenUserNotFound_shouldThrowException() {
        ProfileCreateDTO dto = new ProfileCreateDTO("Username 1", "Bio 1");

        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            profileService.create(dto, 1L);
        });

        assertEquals("User not found.", exception.getMessage());

        Mockito.verify(userRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(profileRepository, Mockito.never()).existsByUsername("Username 1");
        Mockito.verify(slugComponent, Mockito.never()).generate("Username 1");
        Mockito.verify(profileRepository, Mockito.never()).save(Mockito.any(Profile.class));
    }
    @Test
    void create_whenUserExistsButUsernameAlreadyTaken_shouldThrowException() {
        User user = new User();
        user.setId(1L);

        ProfileCreateDTO dto = new ProfileCreateDTO("Username 1", "Bio 1");

        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        Mockito.when(profileRepository.existsByUsername("Username 1")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            profileService.create(dto, 1L);
        });

        assertEquals("Username 'Username 1' is already taken.", exception.getMessage());

        Mockito.verify(userRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(profileRepository, Mockito.times(1)).existsByUsername("Username 1");
        Mockito.verify(slugComponent, Mockito.never()).generate("Username 1");
        Mockito.verify(profileRepository, Mockito.never()).save(Mockito.any(Profile.class));
    }

    // profileService.findById()
    @Test
    void findById_whenProfileExists_shouldReturnProfile() {
        User user = new User();
        user.setId(1L);

        Profile existingProfile = new Profile();
        existingProfile.setId(1L);
        existingProfile.setUser(user);
        existingProfile.setUsername("Username 1");
        existingProfile.setSlug("username-1");
        existingProfile.setBio("Bio 1");

        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.of(existingProfile));

        ProfileResponseDTO result = profileService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(1L, result.userId());
        assertEquals("Username 1", result.username());
        assertEquals("username-1", result.slug());
        assertEquals("Bio 1", result.bio());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
    }
    @Test
    void findById_whenProfileNotFound_shouldThrowException() {
        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> {
            profileService.findById(1L);
        });

        assertEquals("Profile with ID 1 not found.", e.getMessage());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
    }

    // profileService.update()
    @Test
    void update_whenProfileAndUserExistAndHasAuthorizationAndValuesAreValid_shouldUpdateProfile() {
        User user = new User();
        user.setId(1L);

        Profile existingProfile = new Profile();
        existingProfile.setId(1L);
        existingProfile.setUser(user);
        existingProfile.setUsername("Username 1");
        existingProfile.setSlug("username-1");
        existingProfile.setBio("Bio 1");

        ProfileCreateDTO dto = new ProfileCreateDTO("Username 2", "Bio 2");

        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.of(existingProfile));
        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        Mockito.when(profileRepository.existsByUsername("Username 2")).thenReturn(false);
        Mockito.when(slugComponent.generate("Username 2")).thenReturn("username-2");
        Mockito.when(profileRepository.save(Mockito.any(Profile.class))).thenAnswer(
                invocation -> invocation.<Profile>getArgument(0)
        );

        ProfileResponseDTO result = profileService.update(1L, dto, 1L);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(1L, result.userId());
        assertEquals("Username 2", result.username());
        assertEquals("username-2", result.slug());
        assertEquals("Bio 2", result.bio());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(profileRepository, Mockito.times(1)).existsByUsername("Username 2");
        Mockito.verify(slugComponent, Mockito.times(1)).generate("Username 2");
        Mockito.verify(profileRepository, Mockito.times(1)).save(Mockito.any(Profile.class));
    }
    @Test
    void update_whenProfileAndUserExistAndHasAuthorizationAndUsernameEqualsPrevious_shouldUpdateProfile() {
        User user = new User();
        user.setId(1L);

        Profile existingProfile = new Profile();
        existingProfile.setId(1L);
        existingProfile.setUser(user);
        existingProfile.setUsername("Username 1");
        existingProfile.setSlug("username-1");
        existingProfile.setBio("Bio 1");

        ProfileCreateDTO dto = new ProfileCreateDTO("Username 1", "Bio 2");

        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.of(existingProfile));
        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        Mockito.when(profileRepository.save(Mockito.any(Profile.class))).thenAnswer(
                invocation -> invocation.<Profile>getArgument(0)
        );

        ProfileResponseDTO result = profileService.update(1L, dto, 1L);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(1L, result.userId());
        assertEquals("Username 1", result.username());
        assertEquals("username-1", result.slug());
        assertEquals("Bio 2", result.bio());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(profileRepository, Mockito.never()).existsByUsername("Username 1");
        Mockito.verify(slugComponent, Mockito.never()).generate("Username 1");
        Mockito.verify(profileRepository, Mockito.times(1)).save(Mockito.any(Profile.class));
    }
    @Test
    void update_whenProfileNotFound_shouldThrowException() {
        ProfileCreateDTO dto = new ProfileCreateDTO("Username 2", "Bio 2");

        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> {
            profileService.update(1L, dto, 1L);
        });

        assertEquals("Profile with ID 1 not found.", e.getMessage());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.never()).findById(1L);
        Mockito.verify(profileRepository, Mockito.never()).existsByUsername("Username 2");
        Mockito.verify(slugComponent, Mockito.never()).generate("Username 2");
        Mockito.verify(profileRepository, Mockito.never()).save(Mockito.any(Profile.class));
    }
    @Test
    void update_whenProfileExistsButUserNotFound_shouldThrowException() {
        User user = new User();
        user.setId(1L);

        Profile existingProfile = new Profile();
        existingProfile.setId(1L);
        existingProfile.setUser(user);
        existingProfile.setUsername("Username 1");
        existingProfile.setSlug("username-1");
        existingProfile.setBio("Bio 1");
        ProfileCreateDTO dto = new ProfileCreateDTO("Username 2", "Bio 2");

        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.of(existingProfile));
        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> {
            profileService.update(1L, dto, 1L);
        });

        assertEquals("User not found.", e.getMessage());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(profileRepository, Mockito.never()).existsByUsername("Username 2");
        Mockito.verify(slugComponent, Mockito.never()).generate("Username 2");
        Mockito.verify(profileRepository, Mockito.never()).save(Mockito.any(Profile.class));
    }
    @Test
    void update_whenProfileAndUserExistButHasNotAuthorization_shouldThrowException() {
        User user = new User();
        user.setId(1L);

        Profile existingProfile = new Profile();
        existingProfile.setId(1L);
        existingProfile.setUser(user);
        existingProfile.setUsername("Username 1");
        existingProfile.setSlug("username-1");
        existingProfile.setBio("Bio 1");
        ProfileCreateDTO dto = new ProfileCreateDTO("Username 2", "Bio 2");

        User currentUser = new User();
        currentUser.setId(2L);

        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.of(existingProfile));
        Mockito.when(userRepository.findById(2L)).thenReturn(Optional.of(currentUser));

        ResourceOwnershipException e = assertThrows(ResourceOwnershipException.class, () -> {
            profileService.update(1L, dto, 2L);
        });

        assertEquals("You do not have permission to modify this profile.", e.getMessage());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(2L);
        Mockito.verify(profileRepository, Mockito.never()).existsByUsername("Username 2");
        Mockito.verify(slugComponent, Mockito.never()).generate("Username 2");
        Mockito.verify(profileRepository, Mockito.never()).save(Mockito.any(Profile.class));
    }
    @Test
    void update_whenProfileAndUserExistAndHasAuthorizationButUsernameAlreadyTaken_shouldThrowException() {
        User profileUser = new User();
        profileUser.setId(1L);

        Profile existingProfile = new Profile();
        existingProfile.setId(1L);
        existingProfile.setUser(profileUser);
        existingProfile.setUsername("Username 1");
        existingProfile.setSlug("username-1");
        existingProfile.setBio("Bio 1");

        ProfileCreateDTO dto = new ProfileCreateDTO("Username 2", "Bio 2");

        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.of(existingProfile));
        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.of(profileUser));
        Mockito.when(profileRepository.existsByUsername("Username 2")).thenReturn(true);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> {
            profileService.update(1L, dto, 1L);
        });

        assertEquals("Username 'Username 2' is already taken.", e.getMessage());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(profileRepository, Mockito.times(1)).existsByUsername("Username 2");
        Mockito.verify(slugComponent, Mockito.never()).generate("Username 2");
        Mockito.verify(profileRepository, Mockito.never()).save(Mockito.any(Profile.class));
    }

    // profileService.updateUsername()
    @Test
    void updateUsername_whenProfileAndUserExistAndHasAuthorizationAndValuesAreValid_shouldUpdateProfile() {
        User user = new User();
        user.setId(1L);

        Profile existingProfile = new Profile();
        existingProfile.setId(1L);
        existingProfile.setUser(user);
        existingProfile.setUsername("Username 1");
        existingProfile.setSlug("username-1");
        existingProfile.setBio("Bio 1");

        ProfileUpdateUsernameDTO dto = new ProfileUpdateUsernameDTO("Username 2");

        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.of(existingProfile));
        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        Mockito.when(profileRepository.existsByUsername("Username 2")).thenReturn(false);
        Mockito.when(slugComponent.generate("Username 2")).thenReturn("username-2");
        Mockito.when(profileRepository.save(Mockito.any(Profile.class))).thenAnswer(
                invocation -> invocation.<Profile>getArgument(0)
        );

        ProfileResponseDTO result = profileService.updateUsername(1L, dto, 1L);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(1L, result.userId());
        assertEquals("Username 2", result.username());
        assertEquals("username-2", result.slug());
        assertEquals("Bio 1", result.bio());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(profileRepository, Mockito.times(1)).existsByUsername("Username 2");
        Mockito.verify(slugComponent, Mockito.times(1)).generate("Username 2");
        Mockito.verify(profileRepository, Mockito.times(1)).save(existingProfile);
    }
    @Test
    void updateUsername_whenProfileNotFound_shouldThrowException() {
        ProfileUpdateUsernameDTO dto = new ProfileUpdateUsernameDTO("Username 2");

        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> {
            profileService.updateUsername(1L, dto, 1L);
        });

        assertEquals("Profile with ID 1 not found.", e.getMessage());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.never()).findById(1L);
        Mockito.verify(profileRepository, Mockito.never()).existsByUsername("Username 2");
        Mockito.verify(slugComponent, Mockito.never()).generate("Username 2");
        Mockito.verify(profileRepository, Mockito.never()).save(Mockito.any(Profile.class));
    }
    @Test
    void updateUsername_whenProfileExistsButUserNotFound_shouldThrowException() {
        User user = new User();
        user.setId(1L);

        Profile existingProfile = new Profile();
        existingProfile.setId(1L);
        existingProfile.setUser(user);
        existingProfile.setUsername("Username 1");
        existingProfile.setSlug("username-1");
        existingProfile.setBio("Bio 1");

        ProfileUpdateUsernameDTO dto = new ProfileUpdateUsernameDTO("Username 2");

        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.of(existingProfile));
        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> {
            profileService.updateUsername(1L, dto, 1L);
        });

        assertEquals("User not found.", e.getMessage());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(profileRepository, Mockito.never()).existsByUsername("Username 2");
        Mockito.verify(slugComponent, Mockito.never()).generate("Username 2");
        Mockito.verify(profileRepository, Mockito.never()).save(Mockito.any(Profile.class));
    }
    @Test
    void updateUsername_whenProfileAndUserExistButHasNotAuthorization_shouldThrowException() {
        User user = new User();
        user.setId(1L);

        Profile existingProfile = new Profile();
        existingProfile.setId(1L);
        existingProfile.setUser(user);
        existingProfile.setUsername("Username 1");
        existingProfile.setSlug("username-1");
        existingProfile.setBio("Bio 1");

        ProfileUpdateUsernameDTO dto = new ProfileUpdateUsernameDTO("Username 2");

        User currentUser = new User();
        currentUser.setId(2L);

        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.of(existingProfile));
        Mockito.when(userRepository.findById(2L)).thenReturn(Optional.of(currentUser));

        ResourceOwnershipException e = assertThrows(ResourceOwnershipException.class, () -> {
            profileService.updateUsername(1L, dto, 2L);
        });

        assertEquals("You do not have permission to modify this profile.", e.getMessage());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(2L);
        Mockito.verify(profileRepository, Mockito.never()).existsByUsername("Username 2");
        Mockito.verify(slugComponent, Mockito.never()).generate("Username 2");
        Mockito.verify(profileRepository, Mockito.never()).save(Mockito.any(Profile.class));
    }
    @Test
    void updateUsername_whenProfileAndUserExistAndHasAuthorizationButUsernameAlreadyTaken_shouldThrowException() {
        User profileUser = new User();
        profileUser.setId(1L);

        Profile existingProfile = new Profile();
        existingProfile.setId(1L);
        existingProfile.setUser(profileUser);
        existingProfile.setUsername("Username 1");
        existingProfile.setSlug("username-1");
        existingProfile.setBio("Bio 1");

        ProfileUpdateUsernameDTO dto = new ProfileUpdateUsernameDTO("Username 2");

        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.of(existingProfile));
        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.of(profileUser));
        Mockito.when(profileRepository.existsByUsername("Username 2")).thenReturn(true);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> {
            profileService.updateUsername(1L, dto, 1L);
        });

        assertEquals("Username 'Username 2' is already taken.", e.getMessage());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(profileRepository, Mockito.times(1)).existsByUsername("Username 2");
        Mockito.verify(slugComponent, Mockito.never()).generate("Username 2");
        Mockito.verify(profileRepository, Mockito.never()).save(Mockito.any(Profile.class));
    }

    // profileService.updateBio()
    @Test
    void updateBio_whenProfileAndUserExistAndHasAuthorizationAndValuesAreValid_shouldUpdateProfile() {
        User user = new User();
        user.setId(1L);

        Profile existingProfile = new Profile();
        existingProfile.setId(1L);
        existingProfile.setUser(user);
        existingProfile.setUsername("Username 1");
        existingProfile.setSlug("username-1");
        existingProfile.setBio("Bio 1");

        ProfileUpdateBioDTO dto = new ProfileUpdateBioDTO("Bio 2");

        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.of(existingProfile));
        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        Mockito.when(profileRepository.save(Mockito.any(Profile.class))).thenAnswer(
                invocation -> invocation.<Profile>getArgument(0)
        );

        ProfileResponseDTO result = profileService.updateBio(1L, dto, 1L);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(1L, result.userId());
        assertEquals("Username 1", result.username());
        assertEquals("username-1", result.slug());
        assertEquals("Bio 2", result.bio());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(profileRepository, Mockito.times(1)).save(Mockito.any(Profile.class));
    }
    @Test
    void updateBio_whenProfileNotFound_shouldThrowException() {
        ProfileUpdateBioDTO dto = new ProfileUpdateBioDTO("Bio 2");

        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> {
            profileService.updateBio(1L, dto, 1L);
        });

        assertEquals("Profile with ID 1 not found.", e.getMessage());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.never()).findById(1L);
        Mockito.verify(profileRepository, Mockito.never()).save(Mockito.any(Profile.class));
    }
    @Test
    void updateBio_whenProfileExistsButUserNotFound_shouldThrowException() {
        User user = new User();
        user.setId(1L);

        Profile existingProfile = new Profile();
        existingProfile.setId(1L);
        existingProfile.setUser(user);
        existingProfile.setUsername("Username 1");
        existingProfile.setSlug("username-1");
        existingProfile.setBio("Bio 1");

        ProfileUpdateBioDTO dto = new ProfileUpdateBioDTO("Bio 2");

        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.of(existingProfile));
        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> {
            profileService.updateBio(1L, dto, 1L);
        });

        assertEquals("User not found.", e.getMessage());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(profileRepository, Mockito.never()).save(Mockito.any(Profile.class));
    }
    @Test
    void updateBio_whenProfileAndUserExistButHasNotAuthorization_shouldThrowException() {
        User user = new User();
        user.setId(1L);

        Profile existingProfile = new Profile();
        existingProfile.setId(1L);
        existingProfile.setUser(user);
        existingProfile.setUsername("Username 1");
        existingProfile.setSlug("username-1");
        existingProfile.setBio("Bio 1");

        ProfileUpdateBioDTO dto = new ProfileUpdateBioDTO("Bio 2");

        User currentUser = new User();
        currentUser.setId(2L);

        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.of(existingProfile));
        Mockito.when(userRepository.findById(2L)).thenReturn(Optional.of(currentUser));

        ResourceOwnershipException e = assertThrows(ResourceOwnershipException.class, () -> {
            profileService.updateBio(1L, dto, 2L);
        });

        assertEquals("You do not have permission to modify this profile.", e.getMessage());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(2L);
        Mockito.verify(profileRepository, Mockito.never()).save(Mockito.any(Profile.class));
    }

    // profileService.delete()
    @Test
    void delete_whenProfileAndUserExistAndHasAuthorization_shouldDeleteProfile() {
        User user = new User();
        user.setId(1L);

        Profile existingProfile = new Profile();
        existingProfile.setId(1L);
        existingProfile.setUser(user);
        existingProfile.setUsername("Username 1");
        existingProfile.setSlug("username-1");
        existingProfile.setBio("Bio 1");

        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.of(existingProfile));
        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        profileService.delete(1L, 1L);

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(profileRepository, Mockito.times(1)).delete(Mockito.any(Profile.class));
    }
    @Test
    void delete_whenProfileNotFound_shouldThrowException() {
        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> {
            profileService.delete(1L, 1L);
        });

        assertEquals("Profile with ID 1 not found.", e.getMessage());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.never()).findById(1L);
        Mockito.verify(profileRepository, Mockito.never()).delete(Mockito.any(Profile.class));
    }
    @Test
    void delete_whenProfileExistsButUserNotFound_shouldThrowException() {
        User user = new User();
        user.setId(1L);

        Profile existingProfile = new Profile();
        existingProfile.setId(1L);
        existingProfile.setUser(user);
        existingProfile.setUsername("Username 1");
        existingProfile.setSlug("username-1");
        existingProfile.setBio("Bio 1");

        Mockito.when(profileRepository.findById(1L)).thenReturn(Optional.of(existingProfile));
        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> {
            profileService.delete(1L, 1L);
        });

        assertEquals("User not found.", e.getMessage());

        Mockito.verify(profileRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(profileRepository, Mockito.never()).delete(Mockito.any(Profile.class));
    }
}

package com.personal.game_review.services;

import com.personal.game_review.components.SlugComponent;
import com.personal.game_review.domain.Game;
import com.personal.game_review.domain.Post;
import com.personal.game_review.domain.Profile;
import com.personal.game_review.domain.User;
import com.personal.game_review.dtos.post.*;
import com.personal.game_review.infra.exceptions.ResourceOwnershipException;
import com.personal.game_review.repositories.GameRepository;
import com.personal.game_review.repositories.PostRepository;
import com.personal.game_review.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private GameRepository gameRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SlugComponent  slugComponent;

    @InjectMocks
    private PostService postService;

    // postService.findAll()
    @Test
    void findAll_whenPostsExists_shouldListAllPosts() {
        Post existingPost = new Post();
        existingPost.setId(1L);

        List<Post> posts = List.of(existingPost);

        Mockito.when(postRepository.findAll()).thenReturn(posts);

        List<PostResponseDTO> result = postService.findAll();

        assertNotNull(result);
        assertEquals(posts.size(),  result.size());
        assertEquals(1L,  result.getFirst().id());

        Mockito.verify(postRepository, Mockito.times(1)).findAll();
    }
    @Test
    void findAll_whenNoPostExists_shouldReturnEmptyList() {
        Mockito.when(postRepository.findAll()).thenReturn(List.of());

        List<PostResponseDTO> result = postService.findAll();

        assertNotNull(result);
        assertEquals(0,  result.size());

        Mockito.verify(postRepository, Mockito.times(1)).findAll();
    }

    // postService.create()
    @Test
    void create_whenValuesAreValidAndRelationsExist_shouldCreatePost() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game = new Game();
        game.setId(1L);
        game.setTitle("Game 1");

        PostCreateDTO dto = new PostCreateDTO("Title 1", "Content", game.getId(), 5);

        Mockito.when(postRepository.existsByTitle("Title 1")).thenReturn(false);
        Mockito.when(gameRepository.findById(1L)).thenReturn(Optional.of(game));
        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.of(currentUser));
        Mockito.when(slugComponent.generate("Title 1")).thenReturn("title-1");
        Mockito.when(postRepository.save(Mockito.any(Post.class))).thenAnswer(
                invocation -> {
                    Post createdPost = invocation.getArgument(0);
                    createdPost.setId(1L);
                    return createdPost;
                }
        );

        PostResponseDTO result = postService.create(dto, 1L);

        ArgumentCaptor<Post> postCaptor = ArgumentCaptor.forClass(Post.class);
        Mockito.verify(postRepository, Mockito.times(1)).save(postCaptor.capture());
        Post insidePost = postCaptor.getValue();

        assertNotNull(insidePost);
        assertEquals("Title 1", insidePost.getTitle());
        assertEquals("title-1", insidePost.getSlug());
        assertEquals("Content", insidePost.getContent());
        assertEquals(5, insidePost.getStars());
        assertEquals(game, insidePost.getGame());
        assertEquals(profile, insidePost.getProfile());

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Title 1", result.title());
        assertEquals("title-1", result.slug());
        assertEquals("Content", result.content());
        assertEquals(5, result.stars());
        assertEquals(1L, result.gameId());
        assertEquals("Game 1", result.gameTitle());
        assertEquals(1L, result.profileId());
        assertEquals("Profile 1", result.profileUsername());

        Mockito.verify(postRepository, Mockito.times(1)).existsByTitle("Title 1");
        Mockito.verify(gameRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(slugComponent, Mockito.times(1)).generate("Title 1");
    }
    @Test
    void create_whenTitleIsAlreadyTaken_shouldThrowException() {
        PostCreateDTO dto = new PostCreateDTO("Title 1", "Content", 1L, 5);

        Mockito.when(postRepository.existsByTitle("Title 1")).thenReturn(true);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> postService.create(dto, 1L));

        assertEquals("Post with title 'Title 1' already exists.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).existsByTitle("Title 1");
        Mockito.verify(gameRepository, Mockito.never()).findById(1L);
        Mockito.verify(userRepository, Mockito.never()).findById(1L);
        Mockito.verify(slugComponent, Mockito.never()).generate("Title 1");
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void create_whenValuesAreValidButGameNotFound_shouldThrowException() {
        PostCreateDTO dto = new PostCreateDTO("Title 1", "Content", 1L, 5);

        Mockito.when(postRepository.existsByTitle("Title 1")).thenReturn(false);
        Mockito.when(gameRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> postService.create(dto, 1L));

        assertEquals("Game with ID 1 not found.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).existsByTitle("Title 1");
        Mockito.verify(gameRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.never()).findById(1L);
        Mockito.verify(slugComponent, Mockito.never()).generate("Title 1");
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void create_whenValuesAreValidButUserNotFound_shouldThrowException() {
        PostCreateDTO dto = new PostCreateDTO("Title 1", "Content", 1L, 5);

        Game game = new Game();
        game.setId(1L);

        Mockito.when(postRepository.existsByTitle("Title 1")).thenReturn(false);
        Mockito.when(gameRepository.findById(1L)).thenReturn(Optional.of(game));
        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> postService.create(dto, 1L));

        assertEquals("User not found.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).existsByTitle("Title 1");
        Mockito.verify(gameRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(slugComponent, Mockito.never()).generate("Title 1");
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void create_whenValuesAreValidButUserHasNoProfile_shouldThrowException() {
        PostCreateDTO dto = new PostCreateDTO("Title 1", "Content", 1L, 5);

        Game game = new Game();
        game.setId(1L);

        User currentUser = new User();
        currentUser.setId(1L);

        Mockito.when(postRepository.existsByTitle("Title 1")).thenReturn(false);
        Mockito.when(gameRepository.findById(1L)).thenReturn(Optional.of(game));
        Mockito.when(userRepository.findById(1L)).thenReturn(Optional.of(currentUser));

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> postService.create(dto, 1L));

        assertEquals("The authenticated user does not have an associated profile.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).existsByTitle("Title 1");
        Mockito.verify(gameRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(slugComponent, Mockito.never()).generate("Title 1");
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }

    // postService.findById()
    @Test
    void findById_whenPostExists_shouldReturnPost() {
        Post existingPost = new Post();
        existingPost.setId(1L);

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));

        PostResponseDTO result = postService.findById(existingPost.getId());

        assertNotNull(result);
        assertEquals(1L,  result.id());

        Mockito.verify(postRepository, Mockito.times(1)).findById(existingPost.getId());
    }
    @Test
    void findById_whenPostNotFound_shouldThrowException() {
        Mockito.when(postRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> postService.findById(1L));

        assertEquals("Post with ID 1 not found.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
    }

    // postService.update()
    @Test
    void update_whenAllOK_shouldUpdatePost() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Game game2 = new Game();
        game2.setId(2L);
        game2.setTitle("Game 2");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostCreateDTO dto = new PostCreateDTO("Title 2", "Content 2", game2.getId(), 5);

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));
        Mockito.when(postRepository.existsByTitle(dto.title())).thenReturn(false);
        Mockito.when(slugComponent.generate(dto.title())).thenReturn("title-2");
        Mockito.when(gameRepository.findById(dto.gameId())).thenReturn(Optional.of(game2));
        Mockito.when(postRepository.save(Mockito.any(Post.class))).thenAnswer(
                invocation -> invocation.<Post>getArgument(0)
        );

        PostResponseDTO result = postService.update(existingPost.getId(), dto, currentUser.getId());

        assertNotNull(result);
        assertEquals(1L,  result.id());
        assertEquals("Title 2",  result.title());
        assertEquals("title-2",  result.slug());
        assertEquals("Content 2",  result.content());
        assertEquals(5,  result.stars());
        assertEquals(2L,  result.gameId());
        assertEquals("Game 2",  result.gameTitle());
        assertEquals(1L,  result.profileId());
        assertEquals("Profile 1",  result.profileUsername());

        Mockito.verify(postRepository, Mockito.times(1)).findById(existingPost.getId());
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.times(1)).existsByTitle(dto.title());
        Mockito.verify(slugComponent, Mockito.times(1)).generate(dto.title());
        Mockito.verify(gameRepository, Mockito.times(1)).findById(game2.getId());
        Mockito.verify(postRepository, Mockito.times(1)).save(Mockito.any(Post.class));
    }
    @Test
    void update_whenAllOKButTitleEqualPrevious_shouldUpdatePost() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Game game2 = new Game();
        game2.setId(2L);
        game2.setTitle("Game 2");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostCreateDTO dto = new PostCreateDTO("Title 1", "Content 2", game2.getId(), 5);

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));
        Mockito.when(gameRepository.findById(dto.gameId())).thenReturn(Optional.of(game2));
        Mockito.when(postRepository.save(Mockito.any(Post.class))).thenAnswer(
                invocation -> invocation.<Post>getArgument(0)
        );

        PostResponseDTO result = postService.update(existingPost.getId(), dto, currentUser.getId());

        assertNotNull(result);
        assertEquals(1L,  result.id());
        assertEquals("Title 1",  result.title());
        assertEquals("title-1",  result.slug());
        assertEquals("Content 2",  result.content());
        assertEquals(5,  result.stars());
        assertEquals(2L,  result.gameId());
        assertEquals("Game 2",  result.gameTitle());
        assertEquals(1L,  result.profileId());
        assertEquals("Profile 1",  result.profileUsername());

        Mockito.verify(postRepository, Mockito.times(1)).findById(existingPost.getId());
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).existsByTitle(dto.title());
        Mockito.verify(slugComponent, Mockito.never()).generate(dto.title());
        Mockito.verify(gameRepository, Mockito.times(1)).findById(game2.getId());
        Mockito.verify(postRepository, Mockito.times(1)).save(Mockito.any(Post.class));
    }
    @Test
    void update_whenAllOKButGameEqualPrevious_shouldUpdatePost() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostCreateDTO dto = new PostCreateDTO("Title 2", "Content 2", game1.getId(), 5);

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));
        Mockito.when(postRepository.existsByTitle(dto.title())).thenReturn(false);
        Mockito.when(slugComponent.generate(dto.title())).thenReturn("title-2");
        Mockito.when(postRepository.save(Mockito.any(Post.class))).thenAnswer(
                invocation -> invocation.<Post>getArgument(0)
        );

        PostResponseDTO result = postService.update(existingPost.getId(), dto, currentUser.getId());

        assertNotNull(result);
        assertEquals(1L,  result.id());
        assertEquals("Title 2",  result.title());
        assertEquals("title-2",  result.slug());
        assertEquals("Content 2",  result.content());
        assertEquals(5,  result.stars());
        assertEquals(1L,  result.gameId());
        assertEquals("Game 1",  result.gameTitle());
        assertEquals(1L,  result.profileId());
        assertEquals("Profile 1",  result.profileUsername());

        Mockito.verify(postRepository, Mockito.times(1)).findById(existingPost.getId());
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.times(1)).existsByTitle(dto.title());
        Mockito.verify(slugComponent, Mockito.times(1)).generate(dto.title());
        Mockito.verify(gameRepository, Mockito.never()).findById(game1.getId());
        Mockito.verify(postRepository, Mockito.times(1)).save(Mockito.any(Post.class));
    }
    @Test
    void update_whenPostNotFound_shouldThrowException() {
        Game game1 = new Game();
        game1.setId(1L);

        PostCreateDTO dto = new PostCreateDTO("Title 2", "Content 2", game1.getId(), 5);

        Mockito.when(postRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> postService.update(1L, dto, 1L));

        assertEquals("Post with ID 1 not found.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.never()).findById(1L);
        Mockito.verify(postRepository, Mockito.never()).existsByTitle(dto.title());
        Mockito.verify(slugComponent, Mockito.never()).generate(dto.title());
        Mockito.verify(gameRepository, Mockito.never()).findById(1L);
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void update_whenUserNotFound_shouldThrowException() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostCreateDTO dto = new PostCreateDTO("Title 2", "Content 2", game1.getId(), 5);

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> postService.update(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("User not found.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(existingPost.getId());
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).existsByTitle(dto.title());
        Mockito.verify(slugComponent, Mockito.never()).generate(dto.title());
        Mockito.verify(gameRepository, Mockito.never()).findById(1L);
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void update_whenUserHasNoProfile_shouldThrowException() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Game game2 = new Game();
        game2.setId(2L);
        game2.setTitle("Game 2");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostCreateDTO dto = new PostCreateDTO("Title 2", "Content 2", game2.getId(), 5);

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> postService.update(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("The authenticated user does not have an associated profile.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(existingPost.getId());
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).existsByTitle(dto.title());
        Mockito.verify(slugComponent, Mockito.never()).generate(dto.title());
        Mockito.verify(gameRepository, Mockito.never()).findById(game2.getId());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void update_whenUserHasNoAuthorization_shouldThrowException() {
        Profile profile1 = new Profile();
        profile1.setId(1L);
        profile1.setUsername("Profile 1");

        Profile profile2 = new Profile();
        profile2.setId(2L);
        profile2.setUsername("Profile 2");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile1);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Game game2 = new Game();
        game2.setId(2L);
        game2.setTitle("Game 2");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile2);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostCreateDTO dto = new PostCreateDTO("Title 2", "Content 2", game2.getId(), 5);

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));

        ResourceOwnershipException e = assertThrows(ResourceOwnershipException.class, () -> postService.update(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("You do not have permission to modify this post.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(existingPost.getId());
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).existsByTitle(dto.title());
        Mockito.verify(slugComponent, Mockito.never()).generate(dto.title());
        Mockito.verify(gameRepository, Mockito.never()).findById(game2.getId());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void update_whenTitleAlreadyExists_shouldThrowException() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Game game2 = new Game();
        game2.setId(2L);
        game2.setTitle("Game 2");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostCreateDTO dto = new PostCreateDTO("Title 2", "Content 2", game2.getId(), 5);

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));
        Mockito.when(postRepository.existsByTitle(dto.title())).thenReturn(true);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> postService.update(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("Post with title 'Title 2' already exists.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(existingPost.getId());
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.times(1)).existsByTitle(dto.title());
        Mockito.verify(slugComponent, Mockito.never()).generate(dto.title());
        Mockito.verify(gameRepository, Mockito.never()).findById(game2.getId());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void update_whenGameNotFound_shouldThrowException() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostCreateDTO dto = new PostCreateDTO("Title 2", "Content 2", 2L, 5);

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));
        Mockito.when(postRepository.existsByTitle(dto.title())).thenReturn(false);
        Mockito.when(slugComponent.generate(dto.title())).thenReturn("title-2");
        Mockito.when(gameRepository.findById(dto.gameId())).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> postService.update(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("Game with ID 2 not found.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(existingPost.getId());
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.times(1)).existsByTitle(dto.title());
        Mockito.verify(slugComponent, Mockito.times(1)).generate(dto.title());
        Mockito.verify(gameRepository, Mockito.times(1)).findById(2L);
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }

    // postService.updateTitle
    @Test
    void updateTitle_whenAllOK_shouldUpdateTitle() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostUpdateTitleDTO dto = new PostUpdateTitleDTO("Title 2");

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));
        Mockito.when(postRepository.existsByTitle(dto.title())).thenReturn(false);
        Mockito.when(slugComponent.generate(dto.title())).thenReturn("title-2");
        Mockito.when(postRepository.save(Mockito.any(Post.class))).thenAnswer(
                invocation -> invocation.<Post>getArgument(0)
        );

        PostResponseDTO result = postService.updateTitle(existingPost.getId(), dto, currentUser.getId());

        assertNotNull(result);
        assertEquals(1L,  result.id());
        assertEquals("Title 2",  result.title());
        assertEquals("title-2",  result.slug());
        assertEquals("Content 1",  result.content());
        assertEquals(3,  result.stars());
        assertEquals(1L,  result.gameId());
        assertEquals("Game 1",  result.gameTitle());
        assertEquals(1L,  result.profileId());
        assertEquals("Profile 1",  result.profileUsername());

        Mockito.verify(postRepository, Mockito.times(1)).findById(existingPost.getId());
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.times(1)).existsByTitle(dto.title());
        Mockito.verify(slugComponent, Mockito.times(1)).generate(dto.title());
        Mockito.verify(postRepository, Mockito.times(1)).save(Mockito.any(Post.class));
    }
    @Test
    void updateTitle_whenPostNotFound_shouldThrowException() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        PostUpdateTitleDTO dto = new PostUpdateTitleDTO("Title 2");

        Mockito.when(postRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> postService.updateTitle(1L, dto, currentUser.getId()));

        assertEquals("Post with ID 1 not found.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.never()).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).existsByTitle(dto.title());
        Mockito.verify(slugComponent, Mockito.never()).generate(dto.title());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void updateTitle_whenUserNotFound_shouldThrowException() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostUpdateTitleDTO dto = new PostUpdateTitleDTO("Title 2");

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> postService.updateTitle(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("User not found.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).existsByTitle(dto.title());
        Mockito.verify(slugComponent, Mockito.never()).generate(dto.title());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void updateTitle_whenProfileNotFound_shouldThrowException() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostUpdateTitleDTO dto = new PostUpdateTitleDTO("Title 2");

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> postService.updateTitle(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("The authenticated user does not have an associated profile.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).existsByTitle(dto.title());
        Mockito.verify(slugComponent, Mockito.never()).generate(dto.title());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void updateTitle_whenHasNoAuthorization_shouldThrowException() {
        Profile profile1 = new Profile();
        profile1.setId(1L);
        profile1.setUsername("Profile 1");

        Profile profile2 = new Profile();
        profile2.setId(2L);
        profile2.setUsername("Profile 2");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile1);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile2);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostUpdateTitleDTO dto = new PostUpdateTitleDTO("Title 2");

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));

        ResourceOwnershipException e = assertThrows(ResourceOwnershipException.class, () -> postService.updateTitle(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("You do not have permission to modify this post.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).existsByTitle(dto.title());
        Mockito.verify(slugComponent, Mockito.never()).generate(dto.title());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void updateTitle_whenTitleAlreadyExists_shouldThrowException() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostUpdateTitleDTO dto = new PostUpdateTitleDTO("Title 2");

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));
        Mockito.when(postRepository.existsByTitle(dto.title())).thenReturn(true);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> postService.updateTitle(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("Post with title 'Title 2' already exists.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.times(1)).existsByTitle(dto.title());
        Mockito.verify(slugComponent, Mockito.never()).generate(dto.title());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }

    // postService.updateContent()
    @Test
    void updateContent_whenAllOK_shouldUpdateContent() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostUpdateContentDTO dto = new PostUpdateContentDTO("Content 2");

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));
        Mockito.when(postRepository.save(Mockito.any(Post.class))).thenAnswer(
                invocation -> invocation.<Post>getArgument(0)
        );

        PostResponseDTO result = postService.updateContent(existingPost.getId(), dto, currentUser.getId());

        assertNotNull(result);
        assertEquals(1L,  result.id());
        assertEquals("Title 1",  result.title());
        assertEquals("title-1",  result.slug());
        assertEquals("Content 2",  result.content());
        assertEquals(3,  result.stars());
        assertEquals(1L,  result.gameId());
        assertEquals("Game 1",  result.gameTitle());
        assertEquals(1L,  result.profileId());
        assertEquals("Profile 1",  result.profileUsername());

        Mockito.verify(postRepository, Mockito.times(1)).findById(existingPost.getId());
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.times(1)).save(Mockito.any(Post.class));
    }
    @Test
    void updateContent_whenPostNotFound_shouldThrowException() {
        User currentUser = new User();
        currentUser.setId(1L);

        PostUpdateContentDTO dto = new PostUpdateContentDTO("Content 2");

        Mockito.when(postRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException  e = assertThrows(EntityNotFoundException.class, () -> postService.updateContent(1L, dto, currentUser.getId()));

        assertEquals("Post with ID 1 not found.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.never()).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void updateContent_whenUserNotFound_shouldThrowException() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostUpdateContentDTO dto = new PostUpdateContentDTO("Content 2");

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.empty());

        EntityNotFoundException  e = assertThrows(EntityNotFoundException.class, () -> postService.updateContent(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("User not found.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void updateContent_whenProfileNotFound_shouldThrowException() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostUpdateContentDTO dto = new PostUpdateContentDTO("Content 2");

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));

        EntityNotFoundException  e = assertThrows(EntityNotFoundException.class, () -> postService.updateContent(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("The authenticated user does not have an associated profile.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void updateContent_whenHasNoAuthorization_shouldThrowException() {
        Profile profile1 = new Profile();
        profile1.setId(1L);
        profile1.setUsername("Profile 1");

        Profile profile2 = new Profile();
        profile2.setId(2L);
        profile2.setUsername("Profile 2");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile1);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile2);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostUpdateContentDTO dto = new PostUpdateContentDTO("Content 2");

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));

        ResourceOwnershipException  e = assertThrows(ResourceOwnershipException.class, () -> postService.updateContent(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("You do not have permission to modify this post.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }

    // postService.updateGame()
    @Test
    void updateGame_whenAllOK_shouldUpdateGame() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Game game2 = new Game();
        game2.setId(2L);
        game2.setTitle("Game 2");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostUpdateGameDTO dto = new PostUpdateGameDTO(game2.getId());

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));
        Mockito.when(gameRepository.findById(dto.gameId())).thenReturn(Optional.of(game2));
        Mockito.when(postRepository.save(Mockito.any(Post.class))).thenAnswer(
                invocation -> invocation.<Post>getArgument(0)
        );

        PostResponseDTO result = postService.updateGame(existingPost.getId(), dto, currentUser.getId());

        assertNotNull(result);
        assertEquals(1L,  result.id());
        assertEquals("Title 1",  result.title());
        assertEquals("title-1",  result.slug());
        assertEquals("Content 1",  result.content());
        assertEquals(3,  result.stars());
        assertEquals(2L,  result.gameId());
        assertEquals("Game 2",  result.gameTitle());
        assertEquals(1L,  result.profileId());
        assertEquals("Profile 1",  result.profileUsername());

        Mockito.verify(postRepository, Mockito.times(1)).findById(existingPost.getId());
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(gameRepository, Mockito.times(1)).findById(game2.getId());
        Mockito.verify(postRepository, Mockito.times(1)).save(Mockito.any(Post.class));
    }
    @Test
    void updateGame_whenPostNotFound_shouldThrowException() {
        User currentUser = new User();
        currentUser.setId(1L);

        Game game2 = new Game();
        game2.setId(2L);
        game2.setTitle("Game 2");

        PostUpdateGameDTO dto = new PostUpdateGameDTO(game2.getId());

        Mockito.when(postRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> postService.updateGame(1L, dto, currentUser.getId()));

        assertEquals("Post with ID 1 not found.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.never()).findById(currentUser.getId());
        Mockito.verify(gameRepository, Mockito.never()).findById(game2.getId());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void updateGame_whenUserNotFound_shouldThrowException() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Game game2 = new Game();
        game2.setId(2L);
        game2.setTitle("Game 2");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostUpdateGameDTO dto = new PostUpdateGameDTO(game2.getId());

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> postService.updateGame(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("User not found.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(gameRepository, Mockito.never()).findById(game2.getId());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void updateGame_whenProfileNotFound_shouldThrowException() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Game game2 = new Game();
        game2.setId(2L);
        game2.setTitle("Game 2");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostUpdateGameDTO dto = new PostUpdateGameDTO(game2.getId());

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> postService.updateGame(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("The authenticated user does not have an associated profile.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(gameRepository, Mockito.never()).findById(game2.getId());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void updateGame_whenHasNoAuthorization_shouldThrowException() {
        Profile profile1 = new Profile();
        profile1.setId(1L);
        profile1.setUsername("Profile 1");

        Profile profile2 = new Profile();
        profile2.setId(2L);
        profile2.setUsername("Profile 2");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile1);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Game game2 = new Game();
        game2.setId(2L);
        game2.setTitle("Game 2");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile2);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostUpdateGameDTO dto = new PostUpdateGameDTO(game2.getId());

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));

        ResourceOwnershipException e = assertThrows(ResourceOwnershipException.class, () -> postService.updateGame(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("You do not have permission to modify this post.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(gameRepository, Mockito.never()).findById(game2.getId());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void updateGame_whenGameNotFound_shouldThrowException() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostUpdateGameDTO dto = new PostUpdateGameDTO(2L);

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));
        Mockito.when(gameRepository.findById(2L)).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> postService.updateGame(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("Game with ID 2 not found.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(gameRepository, Mockito.times(1)).findById(2L);
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }

    //postService.updateStars()
    @Test
    void updateStars_whenAllOK_shouldUpdateStars() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostUpdateStarsDTO dto = new PostUpdateStarsDTO(5);

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));
        Mockito.when(postRepository.save(Mockito.any(Post.class))).thenAnswer(
                invocation -> invocation.<Post>getArgument(0)
        );

        PostResponseDTO result = postService.updateStars(existingPost.getId(), dto, currentUser.getId());

        assertNotNull(result);
        assertEquals(1L,  result.id());
        assertEquals("Title 1",  result.title());
        assertEquals("title-1",  result.slug());
        assertEquals("Content 1",  result.content());
        assertEquals(5,  result.stars());
        assertEquals(1L,  result.gameId());
        assertEquals("Game 1",  result.gameTitle());
        assertEquals(1L,  result.profileId());
        assertEquals("Profile 1",  result.profileUsername());

        Mockito.verify(postRepository, Mockito.times(1)).findById(existingPost.getId());
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.times(1)).save(Mockito.any(Post.class));
    }
    @Test
    void updateStars_whenPostNotFound_shouldThrowException() {
        User currentUser = new User();
        currentUser.setId(1L);

        PostUpdateStarsDTO dto = new PostUpdateStarsDTO(5);

        Mockito.when(postRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException  e = assertThrows(EntityNotFoundException.class, () -> postService.updateStars(1L, dto, currentUser.getId()));

        assertEquals("Post with ID 1 not found.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.never()).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void updateStars_whenUserNotFound_shouldThrowException() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostUpdateStarsDTO dto = new PostUpdateStarsDTO(5);

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.empty());

        EntityNotFoundException  e = assertThrows(EntityNotFoundException.class, () -> postService.updateStars(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("User not found.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void updateStars_whenProfileNotFound_shouldThrowException() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostUpdateStarsDTO dto = new PostUpdateStarsDTO(5);

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));

        EntityNotFoundException  e = assertThrows(EntityNotFoundException.class, () -> postService.updateStars(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("The authenticated user does not have an associated profile.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    @Test
    void updateStars_whenHasNoAuthorization_shouldThrowException() {
        Profile profile1 = new Profile();
        profile1.setId(1L);
        profile1.setUsername("Profile 1");

        Profile profile2 = new Profile();
        profile2.setId(2L);
        profile2.setUsername("Profile 2");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile1);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile2);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        PostUpdateStarsDTO dto = new PostUpdateStarsDTO(5);

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));

        ResourceOwnershipException  e = assertThrows(ResourceOwnershipException.class, () -> postService.updateStars(existingPost.getId(), dto, currentUser.getId()));

        assertEquals("You do not have permission to modify this post.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).save(Mockito.any(Post.class));
    }
    //postService.delete()
    @Test
    void delete_whenAllOK_shouldDeletePost() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));

        postService.delete(existingPost.getId(), currentUser.getId());

        Mockito.verify(postRepository, Mockito.times(1)).findById(existingPost.getId());
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.times(1)).delete(Mockito.any(Post.class));
    }
    @Test
    void delete_whenPostNotFound_shouldThrowException() {
        Long nonExistingPostId = 1L;

        User currentUser = new User();
        currentUser.setId(1L);

        Mockito.when(postRepository.findById(nonExistingPostId)).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> postService.delete(nonExistingPostId, currentUser.getId()));

        assertEquals("Post with ID 1 not found.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(nonExistingPostId);
        Mockito.verify(userRepository, Mockito.never()).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).delete(Mockito.any(Post.class));
    }
    @Test
    void delete_whenUserNotFound_shouldThrowException() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> postService.delete(existingPost.getId(), currentUser.getId()));

        assertEquals("User not found.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(existingPost.getId());
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).delete(Mockito.any(Post.class));
    }
    @Test
    void delete_whenProfileNotFound_shouldThrowException() {
        Profile profile = new Profile();
        profile.setId(1L);
        profile.setUsername("Profile 1");

        User currentUser = new User();
        currentUser.setId(1L);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> postService.delete(existingPost.getId(), currentUser.getId()));

        assertEquals("The authenticated user does not have an associated profile.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(existingPost.getId());
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).delete(Mockito.any(Post.class));
    }
    @Test
    void delete_whenHasNotAuthorization_shouldThrowException() {
        Profile profile1 = new Profile();
        profile1.setId(1L);
        profile1.setUsername("Profile 1");

        Profile profile2 = new Profile();
        profile2.setId(2L);
        profile2.setUsername("Profile 2");

        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setProfile(profile1);

        Game game1 = new Game();
        game1.setId(1L);
        game1.setTitle("Game 1");

        Post existingPost = new Post();
        existingPost.setId(1L);
        existingPost.setProfile(profile2);
        existingPost.setGame(game1);
        existingPost.setTitle("Title 1");
        existingPost.setSlug("title-1");
        existingPost.setContent("Content 1");
        existingPost.setStars(3);

        Mockito.when(postRepository.findById(existingPost.getId())).thenReturn(Optional.of(existingPost));
        Mockito.when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(currentUser));

        ResourceOwnershipException e = assertThrows(ResourceOwnershipException.class, () -> postService.delete(existingPost.getId(), currentUser.getId()));

        assertEquals("You do not have permission to modify this post.", e.getMessage());

        Mockito.verify(postRepository, Mockito.times(1)).findById(existingPost.getId());
        Mockito.verify(userRepository, Mockito.times(1)).findById(currentUser.getId());
        Mockito.verify(postRepository, Mockito.never()).delete(Mockito.any(Post.class));
    }
}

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
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostRepository postRepository;
    private final GameRepository gameRepository;
    private final UserRepository userRepository;
    private final SlugComponent slugComponent;

    public List<PostResponseDTO> findAll() {
        List<Post> posts = postRepository.findAll();
        return posts.stream()
                .map(PostResponseDTO::fromEntity)
                .toList();
    }

    @Transactional
    public PostResponseDTO create(PostCreateDTO dto, Long ownerId) {
        if(postRepository.existsByTitle(dto.title())) {
            throw new IllegalArgumentException("Post with title '" + dto.title() + "' already exists.");
        }

        Game game = gameRepository.findById(dto.gameId())
                .orElseThrow(() -> new EntityNotFoundException("Game with ID " + dto.gameId() + " not found."));

        User user = userRepository.findById(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("User not found."));
        Profile profile = user.getProfile();
        if (profile == null) {
            throw new EntityNotFoundException("The authenticated user does not have an associated profile.");
        }

        Post post = new Post();
        post.setTitle(dto.title());
        post.setSlug(slugComponent.generate(dto.title()));
        post.setContent(dto.content());
        post.setStars(dto.stars());
        post.setGame(game);
        post.setProfile(profile);
        Post createdPost =  postRepository.save(post);

        return PostResponseDTO.fromEntity(createdPost);
    }

    public PostResponseDTO findById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Post with ID " + id + " not found."));

        return PostResponseDTO.fromEntity(post);
    }

    @Transactional
    public PostResponseDTO update(Long id, PostCreateDTO dto, Long ownerId) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Post with ID " + id + " not found."));

        User user = userRepository.findById(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("User not found."));
        Profile profile = user.getProfile();
        if (profile == null) {
            throw new EntityNotFoundException("The authenticated user does not have an associated profile.");
        }

        if (!profile.getId().equals(post.getProfile().getId())) {
            throw new ResourceOwnershipException("You do not have permission to modify this post.");
        }

        if(!post.getTitle().equals(dto.title())) {
            if (postRepository.existsByTitle(dto.title())) {
                throw new IllegalArgumentException("Post with title '" + dto.title() + "' already exists.");
            }

            post.setTitle(dto.title());
            post.setSlug(slugComponent.generate(dto.title()));
        }

        if(!post.getGame().getId().equals(dto.gameId())) {
            Game game = gameRepository.findById(dto.gameId())
                    .orElseThrow(() -> new EntityNotFoundException("Game with ID " + dto.gameId() + " not found."));
            post.setGame(game);
        }

        post.setProfile(profile);
        post.setContent(dto.content());
        post.setStars(dto.stars());
        Post updatedPost = postRepository.save(post);

        return PostResponseDTO.fromEntity(updatedPost);
    }

    public PostResponseDTO updateTitle(Long id, PostUpdateTitleDTO dto, Long ownerId) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Post with ID " + id + " not found."));

        User user = userRepository.findById(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("User not found."));
        Profile profile = user.getProfile();
        if (profile == null) {
            throw new EntityNotFoundException("The authenticated user does not have an associated profile.");
        }

        if (!profile.getId().equals(post.getProfile().getId())) {
            throw new ResourceOwnershipException("You do not have permission to modify this post.");
        }

        if(!post.getTitle().equals(dto.title()) && postRepository.existsByTitle(dto.title())) {
            throw new IllegalArgumentException("Post with title '" + dto.title() + "' already exists.");
        }

        post.setTitle(dto.title());
        post.setSlug(slugComponent.generate(dto.title()));
        Post updatedPost = postRepository.save(post);

        return PostResponseDTO.fromEntity(updatedPost);
    }

    public PostResponseDTO updateContent(Long id, PostUpdateContentDTO dto, Long ownerId) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Post with ID " + id + " not found."));

        User user = userRepository.findById(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("User not found."));
        Profile profile = user.getProfile();
        if (profile == null) {
            throw new EntityNotFoundException("The authenticated user does not have an associated profile.");
        }

        if (!profile.getId().equals(post.getProfile().getId())) {
            throw new ResourceOwnershipException("You do not have permission to modify this post.");
        }

        post.setContent(dto.content());
        Post updatedPost = postRepository.save(post);

        return PostResponseDTO.fromEntity(updatedPost);
    }

    public PostResponseDTO updateGame(Long id, PostUpdateGameDTO dto, Long ownerId) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Post with ID " + id + " not found."));

        User user = userRepository.findById(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("User not found."));
        Profile profile = user.getProfile();
        if (profile == null) {
            throw new EntityNotFoundException("The authenticated user does not have an associated profile.");
        }

        if (!profile.getId().equals(post.getProfile().getId())) {
            throw new ResourceOwnershipException("You do not have permission to modify this post.");
        }

        Game game = gameRepository.findById(dto.gameId())
                .orElseThrow(() -> new EntityNotFoundException("Game with ID " + dto.gameId() + " not found."));

        post.setGame(game);
        Post updatedPost = postRepository.save(post);

        return PostResponseDTO.fromEntity(updatedPost);
    }

    public PostResponseDTO updateStars(Long id, PostUpdateStarsDTO dto, Long ownerId) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Post with ID " + id + " not found."));

        User user = userRepository.findById(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("User not found."));
        Profile profile = user.getProfile();
        if (profile == null) {
            throw new EntityNotFoundException("The authenticated user does not have an associated profile.");
        }

        if (!profile.getId().equals(post.getProfile().getId())) {
            throw new ResourceOwnershipException("You do not have permission to modify this post.");
        }

        post.setStars(dto.stars());
        Post updatedPost = postRepository.save(post);

        return PostResponseDTO.fromEntity(updatedPost);
    }

    public void delete(Long id, Long ownerId) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Post with ID " + id + " not found."));

        User user = userRepository.findById(ownerId)
                .orElseThrow(() -> new EntityNotFoundException("User not found."));
        Profile profile = user.getProfile();
        if (profile == null) {
            throw new EntityNotFoundException("The authenticated user does not have an associated profile.");
        }

        if (!profile.getId().equals(post.getProfile().getId())) {
            throw new ResourceOwnershipException("You do not have permission to modify this post.");
        }

        postRepository.delete(post);
    }
}

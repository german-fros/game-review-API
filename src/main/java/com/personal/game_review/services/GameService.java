package com.personal.game_review.services;

import com.personal.game_review.components.SlugComponent;
import com.personal.game_review.domain.Game;
import com.personal.game_review.dtos.game.GameCreateDTO;
import com.personal.game_review.dtos.game.GameResponseDTO;
import com.personal.game_review.dtos.game.GameUpdatePlatformDTO;
import com.personal.game_review.dtos.game.GameUpdateTitleDTO;
import com.personal.game_review.repositories.GameRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GameService {
    private final GameRepository gameRepository;
    private final SlugComponent slugComponent;

    //Methods
    public List<GameResponseDTO> findAll() {
        List<Game> games = gameRepository.findAll();

        return games.stream()
                .map(GameResponseDTO::fromEntity)
                .toList();
    }

    @Transactional
    public GameResponseDTO create(GameCreateDTO dto) {
        if(gameRepository.existsByTitle(dto.title())) {
            throw new IllegalArgumentException("Game with title '" + dto.title() + "' already exists.");
        }

        Game game = new Game();
        game.setTitle(dto.title());
        game.setPlatform(dto.platform());
        game.setSlug(slugComponent.generate(dto.title()));
        Game createdGame = gameRepository.save(game);

        return GameResponseDTO.fromEntity(createdGame);
    }

    public GameResponseDTO findById(Long id) {
        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Game with ID " + id + " not found."));

        return GameResponseDTO.fromEntity(game);
    }

    @Transactional
    public GameResponseDTO update(Long id, GameCreateDTO dto) {
        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Game with ID " + id + " not found."));

        if(!game.getTitle().equals(dto.title())) {
            if (gameRepository.existsByTitle(dto.title())) {
                throw new IllegalArgumentException("Game with title '" + dto.title() + "' already exists.");
            }

            game.setTitle(dto.title());
            game.setSlug(slugComponent.generate(dto.title()));
        }

        game.setPlatform(dto.platform());
        Game updatedGame = gameRepository.save(game);

        return GameResponseDTO.fromEntity(updatedGame);
    }

    public GameResponseDTO updateTitle(Long id, GameUpdateTitleDTO dto) {
        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Game with ID " + id + " not found."));

        if(!game.getTitle().equals(dto.title()) && gameRepository.existsByTitle(dto.title())) {
            throw new IllegalArgumentException("Game with title '" + dto.title() + "' already exists.");
        }

        game.setTitle(dto.title());
        game.setSlug(slugComponent.generate(dto.title()));
        Game updatedGame = gameRepository.save(game);

        return GameResponseDTO.fromEntity(updatedGame);
    }

    public GameResponseDTO updatePlatform(Long id, GameUpdatePlatformDTO dto) {
        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Game with ID " + id + " not found."));

        game.setPlatform(dto.platform());
        Game updatedGame = gameRepository.save(game);

        return GameResponseDTO.fromEntity(updatedGame);
    }

    public void delete(Long id) {
        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Game with ID " + id + " not found."));

        gameRepository.delete(game);
    }
}

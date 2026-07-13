package com.personal.game_review.services;

import com.personal.game_review.components.SlugComponent;
import com.personal.game_review.domain.Game;
import com.personal.game_review.domain.enums.GamePlatform;
import com.personal.game_review.dtos.game.GameCreateDTO;
import com.personal.game_review.dtos.game.GameResponseDTO;
import com.personal.game_review.dtos.game.GameUpdatePlatformDTO;
import com.personal.game_review.dtos.game.GameUpdateTitleDTO;
import com.personal.game_review.repositories.GameRepository;
import jakarta.persistence.EntityNotFoundException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class GameServiceTest {

    @Mock
    private GameRepository gameRepository;

    @Mock
    private SlugComponent slugComponent;

    @InjectMocks
    private GameService gameService;

    // gameService.findAll()
    @Test
    void findAll_whenGamesExists_shouldListAllGames() {
        Game existingGame1 = new Game();
        existingGame1.setId(1L);
        existingGame1.setTitle("Game 1");

        Game existingGame2 = new Game();
        existingGame2.setId(2L);
        existingGame2.setTitle("Game 2");

        List<Game> existingGames = List.of(existingGame1, existingGame2);
        Mockito.when(gameRepository.findAll()).thenReturn(existingGames);

        List<GameResponseDTO> result = gameService.findAll();

        // Verifications
        assertNotNull(result);
        assertEquals(2, result.size());

        assertEquals(1L, result.get(0).id());
        assertEquals("Game 1", result.get(0).title());

        assertEquals(2L, result.get(1).id());
        assertEquals("Game 2", result.get(1).title());

        Mockito.verify(gameRepository, Mockito.times(1)).findAll();
    }
    @Test
    void findAll_whenNoGameExists_shouldReturnEmptyList() {
        Mockito.when(gameRepository.findAll()).thenReturn(List.of());

        List<GameResponseDTO> result = gameService.findAll();

        // Verifications
        assertNotNull(result);
        assertTrue(result.isEmpty());

        Mockito.verify(gameRepository, Mockito.times(1)).findAll();
    }

    // gameService.create()
    @Test
    void create_whenValuesAreValid_shouldCreateGame() {
        GameCreateDTO dto = new GameCreateDTO("Game 1", GamePlatform.PS5);

        Mockito.when(gameRepository.existsByTitle("Game 1")).thenReturn(false);
        Mockito.when(slugComponent.generate("Game 1")).thenReturn("game-1");

        Mockito.when(gameRepository.save(Mockito.any(Game.class))).thenAnswer(
                invocation -> {
                    Game createdGame = invocation.getArgument(0);
                    createdGame.setId(100L);
                    return createdGame;
                }
        );

        GameResponseDTO result = gameService.create(dto);

        ArgumentCaptor<Game> gameCaptor = ArgumentCaptor.forClass(Game.class);
        Mockito.verify(gameRepository, Mockito.times(1)).save(gameCaptor.capture());
        Game insideGame = gameCaptor.getValue();

        // Verifications
        assertNotNull(insideGame);
        assertEquals(100L, insideGame.getId());
        assertEquals("Game 1", insideGame.getTitle());
        assertEquals("game-1", insideGame.getSlug());
        assertEquals(GamePlatform.PS5, insideGame.getPlatform());

        assertNotNull(result);
        assertEquals(100L, result.id());
        assertEquals("Game 1", result.title());
        assertEquals("game-1", result.slug());
        assertEquals(GamePlatform.PS5, result.platform());

        Mockito.verify(gameRepository, Mockito.times(1)).existsByTitle("Game 1");
        Mockito.verify(slugComponent, Mockito.times(1)).generate("Game 1");
    }
    @Test
    void create_whenTitleAlreadyExists_shouldThrowException() {
        GameCreateDTO dto = new GameCreateDTO("Game 1", GamePlatform.PS5);

        Mockito.when(gameRepository.existsByTitle("Game 1")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            gameService.create(dto);
        });

        assertEquals("Game with title 'Game 1' already exists.", exception.getMessage());

        Mockito.verify(gameRepository, Mockito.times(1)).existsByTitle("Game 1");
        Mockito.verify(slugComponent, Mockito.never()).generate("Game 1");
        Mockito.verify(gameRepository, Mockito.never()).save(Mockito.any(Game.class));
    }

    // gameService.findById()
    @Test
    void findById_whenGameExists_shouldReturnGame() {
        Game existingGame = new Game();
        existingGame.setId(1L);
        existingGame.setTitle("Game 1");

        Mockito.when(gameRepository.findById(1L)).thenReturn(Optional.of(existingGame));

        GameResponseDTO result = gameService.findById(1L);

        // Verifications
        assertNotNull(result);

        assertEquals(1L, result.id());
        assertEquals("Game 1", result.title());

        Mockito.verify(gameRepository, Mockito.times(1)).findById(1L);
    }
    @Test
    void findById_whenGameNotFound_shouldThrowException() {
        Mockito.when(gameRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            gameService.findById(1L);
        });

        assertEquals("Game with ID 1 not found.", exception.getMessage());

        Mockito.verify(gameRepository, Mockito.times(1)).findById(1L);
    }

    // gameService.update()
    @Test
    void update_whenGameExistsAndTitleIsDifferentFromPrevious_shouldUpdateGame() {
        Game existingGame = new Game();
        existingGame.setId(1L);
        existingGame.setTitle("Game 1");
        existingGame.setSlug("game-1");
        existingGame.setPlatform(GamePlatform.PS5);

        GameCreateDTO dto = new GameCreateDTO("Game 2", GamePlatform.PC);

        Mockito.when(gameRepository.findById(1L)).thenReturn(Optional.of(existingGame));
        Mockito.when(gameRepository.existsByTitle("Game 2")).thenReturn(false);
        Mockito.when(slugComponent.generate("Game 2")).thenReturn("game-2");
        Mockito.when(gameRepository.save(Mockito.any(Game.class))).thenAnswer(
                invocation -> invocation.<Game>getArgument(0)
        );

        GameResponseDTO result = gameService.update(1L, dto);

        // Verifications
        assertNotNull(result);

        assertEquals(1L, result.id());
        assertEquals("Game 2", result.title());
        assertEquals("game-2", result.slug());
        assertEquals(GamePlatform.PC, result.platform());

        Mockito.verify(gameRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(gameRepository, Mockito.times(1)).existsByTitle("Game 2");
        Mockito.verify(slugComponent, Mockito.times(1)).generate("Game 2");
        Mockito.verify(gameRepository, Mockito.times(1)).save(Mockito.any(Game.class));
    }
    @Test
    void update_whenGameExistsAndValuesAreValidButTitleEqualsPrevious_shouldUpdateGame() {
        Game existingGame = new Game();
        existingGame.setId(1L);
        existingGame.setTitle("Game 1");
        existingGame.setSlug("game-1");
        existingGame.setPlatform(GamePlatform.PS5);

        Mockito.when(gameRepository.findById(1L)).thenReturn(Optional.of(existingGame));

        GameCreateDTO dto = new GameCreateDTO("Game 1", GamePlatform.PC);

        Mockito.when(gameRepository.save(Mockito.any(Game.class))).thenAnswer(
                invocation -> invocation.<Game>getArgument(0)
        );

        GameResponseDTO result = gameService.update(1L, dto);

        // Verifications
        assertNotNull(result);

        assertEquals(1L, result.id());
        assertEquals("Game 1", result.title());
        assertEquals("game-1", result.slug());
        assertEquals(GamePlatform.PC, result.platform());

        Mockito.verify(gameRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(gameRepository, Mockito.never()).existsByTitle("Game 1");
        Mockito.verify(slugComponent, Mockito.never()).generate("Game 1");
        Mockito.verify(gameRepository, Mockito.times(1)).save(Mockito.any(Game.class));
    }
    @Test
    void update_whenGameNotFound_shouldThrowException() {
        GameCreateDTO dto = new GameCreateDTO("Game 1", GamePlatform.PC);

        Mockito.when(gameRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            gameService.update(1L, dto);
        });

        // Verifications
        assertEquals("Game with ID 1 not found.", exception.getMessage());

        Mockito.verify(gameRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(gameRepository, Mockito.never()).existsByTitle("Game 2");
        Mockito.verify(slugComponent, Mockito.never()).generate("Game 2");
        Mockito.verify(gameRepository, Mockito.never()).save(Mockito.any(Game.class));
    }
    @Test
    void update_whenGameExistsButTitleAlreadyTaken_shouldThrowException() {
        Game existingGame = new Game();
        existingGame.setId(1L);
        existingGame.setTitle("Game 1");
        existingGame.setSlug("game-1");
        existingGame.setPlatform(GamePlatform.PS5);

        GameCreateDTO dto = new GameCreateDTO("Game 2", GamePlatform.PC);

        Mockito.when(gameRepository.findById(1L)).thenReturn(Optional.of(existingGame));
        Mockito.when(gameRepository.existsByTitle("Game 2")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            gameService.update(1L, dto);
        });

        // Verifications
        assertEquals("Game with title 'Game 2' already exists.", exception.getMessage());

        Mockito.verify(gameRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(gameRepository, Mockito.times(1)).existsByTitle("Game 2");
        Mockito.verify(slugComponent, Mockito.never()).generate("Game 2");
        Mockito.verify(gameRepository, Mockito.never()).save(Mockito.any(Game.class));
    }

    // gameService.updateTitle()
    @Test
    void updateTitle_whenGameExists_shouldUpdateGame() {
        Game existingGame = new Game();
        existingGame.setId(1L);
        existingGame.setTitle("Game 1");
        existingGame.setSlug("game-1");
        existingGame.setPlatform(GamePlatform.PS5);

        GameUpdateTitleDTO dto = new GameUpdateTitleDTO("Game 2");

        Mockito.when(gameRepository.findById(1L)).thenReturn(Optional.of(existingGame));
        Mockito.when(gameRepository.existsByTitle("Game 2")).thenReturn(false);
        Mockito.when(slugComponent.generate("Game 2")).thenReturn("game-2");
        Mockito.when(gameRepository.save(Mockito.any(Game.class))).thenAnswer(
                invocation -> invocation.<Game>getArgument(0)
        );

        GameResponseDTO result = gameService.updateTitle(1L, dto);

        assertNotNull(result);

        assertEquals(1L, result.id());
        assertEquals("Game 2", result.title());
        assertEquals("game-2", result.slug());
        assertEquals(GamePlatform.PS5, result.platform());

        Mockito.verify(gameRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(gameRepository, Mockito.times(1)).existsByTitle("Game 2");
        Mockito.verify(slugComponent, Mockito.times(1)).generate("Game 2");
        Mockito.verify(gameRepository, Mockito.times(1)).save(Mockito.any(Game.class));
    }
    @Test
    void updateTitle_whenGameNotFound_shouldThrowException() {
        GameUpdateTitleDTO dto = new GameUpdateTitleDTO("Game 2");

        Mockito.when(gameRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            gameService.updateTitle(1L, dto);
        });

        // Verifications
        assertEquals("Game with ID 1 not found.", exception.getMessage());

        Mockito.verify(gameRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(gameRepository, Mockito.never()).existsByTitle("Game 2");
        Mockito.verify(slugComponent, Mockito.never()).generate("Game 2");
        Mockito.verify(gameRepository, Mockito.never()).save(Mockito.any(Game.class));
    }
    @Test
    void updateTitle_whenGameExistsButTitleAlreadyTaken_shouldThrowException() {
        Game existingGame = new Game();
        existingGame.setId(1L);
        existingGame.setTitle("Game 1");
        existingGame.setSlug("game-1");
        existingGame.setPlatform(GamePlatform.PS5);

        GameUpdateTitleDTO dto = new GameUpdateTitleDTO("Game 2");

        Mockito.when(gameRepository.findById(1L)).thenReturn(Optional.of(existingGame));
        Mockito.when(gameRepository.existsByTitle("Game 2")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            gameService.updateTitle(1L, dto);
        });

        // Verifications
        assertEquals("Game with title 'Game 2' already exists.", exception.getMessage());

        Mockito.verify(gameRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(gameRepository, Mockito.times(1)).existsByTitle("Game 2");
        Mockito.verify(slugComponent, Mockito.never()).generate("Game 2");
        Mockito.verify(gameRepository, Mockito.never()).save(Mockito.any(Game.class));
    }

    // gameService.updatePlatform
    @Test
    void updatePlatform_whenGameExists_shouldUpdateGame() {
        Game existingGame = new Game();
        existingGame.setId(1L);
        existingGame.setTitle("Game 1");
        existingGame.setSlug("game-1");
        existingGame.setPlatform(GamePlatform.PS5);

        GameUpdatePlatformDTO dto = new GameUpdatePlatformDTO(GamePlatform.XBOX_SERIES);

        Mockito.when(gameRepository.findById(1L)).thenReturn(Optional.of(existingGame));
        Mockito.when(gameRepository.save(Mockito.any(Game.class))).thenAnswer(
                invocation -> invocation.<Game>getArgument(0)
        );

        GameResponseDTO result = gameService.updatePlatform(1L, dto);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Game 1", result.title());
        assertEquals("game-1", result.slug());
        assertEquals(GamePlatform.XBOX_SERIES, result.platform());

        Mockito.verify(gameRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(gameRepository, Mockito.times(1)).save(Mockito.any(Game.class));
    }
    @Test
    void updatePlatform_whenGameNotFound_shouldThrowException() {
        GameUpdatePlatformDTO dto = new GameUpdatePlatformDTO(GamePlatform.XBOX_SERIES);

        Mockito.when(gameRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            gameService.updatePlatform(1L, dto);
        });

        // Verifications
        assertEquals("Game with ID 1 not found.", exception.getMessage());

        Mockito.verify(gameRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(gameRepository, Mockito.never()).save(Mockito.any(Game.class));
    }

    // gameService.delete()
    @Test
    void delete_whenGameExists_shouldDeleteGame() {
        // ARRANGE
        Long gameId = 1L;
        Game existingGame = new Game();
        existingGame.setId(gameId);
        existingGame.setTitle("Cyberpunk 2077");

        Mockito.when(gameRepository.findById(gameId)).thenReturn(Optional.of(existingGame));

        // ACT
        gameService.delete(gameId);

        // ASSERT / VERIFIY
        Mockito.verify(gameRepository, Mockito.times(1)).findById(gameId);
        Mockito.verify(gameRepository, Mockito.times(1)).delete(existingGame);
    }
    @Test
    void delete_whenGameDoesNotExist_shouldThrowEntityNotFoundException() {
        Long nonExistingGameId = 1L;

        Mockito.when(gameRepository.findById(nonExistingGameId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> gameService.delete(nonExistingGameId));

        Mockito.verify(gameRepository, Mockito.times(1)).findById(nonExistingGameId);
        Mockito.verify(gameRepository, Mockito.never()).delete(Mockito.any(Game.class));
    }
}

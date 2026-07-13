package com.personal.game_review.controllers;

import com.personal.game_review.dtos.game.GameCreateDTO;
import com.personal.game_review.dtos.game.GameResponseDTO;
import com.personal.game_review.dtos.game.GameUpdatePlatformDTO;
import com.personal.game_review.dtos.game.GameUpdateTitleDTO;
import com.personal.game_review.services.GameService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/games")
public class GameController {

    private final GameService gameService;

    // Constructor
    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    // Methods
    @GetMapping
    public ResponseEntity<List<GameResponseDTO>> index() {
        return ResponseEntity.ok(gameService.findAll());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GameResponseDTO> store(@Valid @RequestBody GameCreateDTO dto) {
        GameResponseDTO createdGame = gameService.create(dto);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdGame.id())
                .toUri();

        return ResponseEntity.created(location).body(createdGame);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GameResponseDTO> show(@PathVariable Long id) {
        GameResponseDTO game = gameService.findById(id);
        return ResponseEntity.ok(game);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GameResponseDTO> update(@PathVariable Long id, @Valid @RequestBody GameCreateDTO dto) {
        GameResponseDTO updatedGame = gameService.update(id, dto);
        return ResponseEntity.ok(updatedGame);
    }

    @PatchMapping("/{id}/title")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GameResponseDTO> updateTitle(@PathVariable Long id, @Valid @RequestBody GameUpdateTitleDTO dto) {
        GameResponseDTO updatedGame = gameService.updateTitle(id, dto);
        return ResponseEntity.ok(updatedGame);
    }

    @PatchMapping("/{id}/platform")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GameResponseDTO> updatePlatform(@PathVariable Long id, @Valid @RequestBody GameUpdatePlatformDTO dto) {
        GameResponseDTO updatedGame = gameService.updatePlatform(id, dto);
        return ResponseEntity.ok(updatedGame);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        gameService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

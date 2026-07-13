package com.personal.game_review.repositories;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
public class GameRepositoryTest {

    @Autowired
    private GameRepository gameRepository;

//    @Test
//    public void getAll_whenGamesExists_returnsAllGames() {
//        gameRepository.save(new Game("FIFA 26", GamePlatforms.PS5));
//        gameRepository.save(new Game("Zelda", GamePlatforms.SWITCH2));
//        gameRepository.save(new Game("GTA VI", GamePlatforms.PS5));
//        gameRepository.save(new Game("Dave the diver", GamePlatforms.PC));
//
//        List<Game> result = gameRepository.findAll();
//
//        assertEquals(4, result.size());
//        assertEquals("dave-the-diver", result.get(3).getSlug());
//
//    }
}

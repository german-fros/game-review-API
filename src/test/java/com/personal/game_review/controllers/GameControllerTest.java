package com.personal.game_review.controllers;

import com.personal.game_review.infra.security.SecurityConfigurations;
import com.personal.game_review.infra.security.TokenService;
import com.personal.game_review.repositories.UserRepository;
import com.personal.game_review.services.GameService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({GameController.class, SecurityConfigurations.class})
public class GameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GameService gameService;

    @MockitoBean
    private TokenService tokenService;

    @MockitoBean
    private UserRepository userRepository;

    // gameController.delete()
    @Test
    @WithMockUser(roles = "ADMIN")
    void delete_whenUserIsAdmin_shouldReturnNoContent() throws Exception{
        mockMvc.perform(delete("/games/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "USER")
    void delete_whenUserIsNotAdmin_shouldReturnForbidden() throws Exception {
        mockMvc.perform(delete("/games/1"))
                .andExpect(status().isForbidden());
    }
}

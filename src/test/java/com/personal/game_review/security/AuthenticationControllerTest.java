package com.personal.game_review.security;

import com.personal.game_review.controllers.AuthenticationController;
import com.personal.game_review.infra.security.SecurityConfigurations;
import com.personal.game_review.infra.security.TokenService;
import com.personal.game_review.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@WebMvcTest({AuthenticationController.class, SecurityConfigurations.class})
public class AuthenticationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TokenService tokenService;

    @MockitoBean
    private UserRepository userRepository;

    // authenticationController.register()
//    @Test
//    @WithAnonymousUser
//    void register_whenAllOk_shouldAllowAccessAndReturnCreated() throws Exception {
//        String jsonPayload = "{" +
//                "\"login\":\"newarchitect\"," +
//                "\"password\":\"secure123\"," +
//                "\"role\":\"ADMIN\"" +
//                "}";
//
//        mockMvc.perform(post("/auth/register")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(jsonPayload))
//                .andExpect(status().isOk());
}

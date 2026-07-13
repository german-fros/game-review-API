package com.personal.game_review.controllers;

import com.personal.game_review.dtos.auth.AuthenticationDTO;
import com.personal.game_review.dtos.auth.LoginResponseDTO;
import com.personal.game_review.dtos.auth.RegisterDTO;
import com.personal.game_review.infra.security.TokenService;
import com.personal.game_review.services.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthenticationController {
    private final AuthenticationManager authenticationManager;
    private final AuthenticationService authenticationService;
    private final TokenService tokenService;

    @PostMapping("/login")
    public ResponseEntity login(@Valid @RequestBody AuthenticationDTO dto) {
        LoginResponseDTO token = authenticationService.login(dto);
        return ResponseEntity.ok(token);
    }

    @PostMapping("/register")
    public ResponseEntity register(@Valid @RequestBody RegisterDTO dto) {
        authenticationService.register(dto);
        return ResponseEntity.ok().build();
    }
}

package com.personal.game_review.services;

import com.personal.game_review.domain.MyUserDetails;
import com.personal.game_review.domain.User;
import com.personal.game_review.dtos.auth.AuthenticationDTO;
import com.personal.game_review.dtos.auth.LoginResponseDTO;
import com.personal.game_review.dtos.auth.RegisterDTO;
import com.personal.game_review.infra.security.TokenService;
import com.personal.game_review.repositories.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.AuthenticationManager;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public void register(RegisterDTO dto) {
        if (userRepository.findByLogin(dto.login()) != null) {
            throw new IllegalArgumentException("Username/email already exists.");
        }

        String encryptedPassword = passwordEncoder.encode(dto.password());
        User user = new User(dto.login(), encryptedPassword,dto.role());

        userRepository.save(user);
    }

    public LoginResponseDTO login(AuthenticationDTO dto) {
        var usernamePassword = new UsernamePasswordAuthenticationToken(dto.login(), dto.password());
        var auth = this.authenticationManager.authenticate(usernamePassword);

        var userDetails = (MyUserDetails) auth.getPrincipal();
        User user = userDetails.getUser();

        String token = tokenService.generateToken(user);
        return new LoginResponseDTO(token);
    }
}

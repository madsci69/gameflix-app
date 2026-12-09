package com.example.gameflixapp.service;

import com.example.gameflixapp.dto.AuthResponse;
import com.example.gameflixapp.dto.LoginRequest;
import com.example.gameflixapp.dto.RegisterRequest;
import com.example.gameflixapp.entity.User;
import com.example.gameflixapp.repository.UserRepository;
import com.example.gameflixapp.security.JwtService;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


import java.time.Instant;
import java.util.UUID;

@Service
public class AuthService {
    private static final int MAX_FAILED_LOGIN_ATTEMPTS = 5;
    private static final long LOCKOUT_SECONDS = 30;
    private static final String INVALID_LOGIN_MESSAGE = "Invalid email or password.";

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;
    private String dummyPasswordHash;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostConstruct
    public void initializeDummyPasswordHash() {
        // Use the same expensive password check for unknown emails to reduce timing clues.
        dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Transactional
    public void register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.email())
                || userRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Registration error. Please check your information and try again."
            );
        }

        String hashPass = passwordEncoder.encode(request.password());

        User user = new User (
            request.firstName(), request.lastName(), request.email(), request.username(), hashPass
        );

        userRepository.save(user);
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailForUpdate(request.email())
                .orElseThrow(() -> {
                    if (dummyPasswordHash != null) {
                        passwordEncoder.matches(request.password(), dummyPasswordHash);
                    }
                    return invalidLogin();
                });

        Instant now = Instant.now();
        if (user.isLockedAt(now)) {

            passwordEncoder.matches(request.password(), user.getPasswordHash());
            throw invalidLogin();
        }

        // A lock that has elapsed starts a fresh five-attempt window.
        if (user.getLockedUntil() != null) user.resetLoginFailures();

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            user.recordFailedLogin(now, MAX_FAILED_LOGIN_ATTEMPTS, LOCKOUT_SECONDS);
            userRepository.save(user);
            throw invalidLogin();
        }

        user.resetLoginFailures();
        userRepository.save(user);
        String token = jwtService.generateToken(user.getEmail());
        return new AuthResponse(token, "Bearer");

    }

    private ResponseStatusException invalidLogin() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, INVALID_LOGIN_MESSAGE);
    }
}

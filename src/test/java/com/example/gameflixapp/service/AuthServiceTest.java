package com.example.gameflixapp.service;

import com.example.gameflixapp.dto.AuthResponse;
import com.example.gameflixapp.dto.LoginRequest;
import com.example.gameflixapp.dto.RegisterRequest;
import com.example.gameflixapp.entity.User;
import com.example.gameflixapp.repository.UserRepository;
import com.example.gameflixapp.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtService = mock(JwtService.class);
        authService = new AuthService(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void registerEncodesPasswordAndSavesUser() {
        RegisterRequest request = new RegisterRequest(
                "Ada", "Lovelace", "ada@example.com", "ada", "password123");
        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(userRepository.existsByUsername(request.username())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("encoded-password");

        authService.register(request);

        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(argThat(user ->
                user.getEmail().equals("ada@example.com")
                        && user.getUsername().equals("ada")
                        && user.getPasswordHash().equals("encoded-password")));
    }

    @Test
    void registerRejectsExistingEmail() {
        RegisterRequest request = new RegisterRequest(
                "Ada", "Lovelace", "ada@example.com", "ada", "password123");
        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> authService.register(request));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void registerRejectsExistingUsername() {
        RegisterRequest request = new RegisterRequest(
                "Ada", "Lovelace", "ada@example.com", "ada", "password123");
        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(userRepository.existsByUsername(request.username())).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> authService.register(request));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void loginReturnsBearerTokenForValidCredentials() {
        LoginRequest request = new LoginRequest("ada@example.com", "password123");
        User user = new User("Ada", "Lovelace", request.email(), "ada", "encoded-password");
        when(userRepository.findByEmailForUpdate(request.email())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.password(), user.getPasswordHash())).thenReturn(true);
        when(jwtService.generateToken(request.email())).thenReturn("signed-token");

        AuthResponse response = authService.login(request);

        assertEquals("signed-token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        verify(jwtService).generateToken(request.email());
    }

    @Test
    void loginRejectsUnknownEmail() {
        LoginRequest request = new LoginRequest("missing@example.com", "password123");
        when(userRepository.findByEmailForUpdate(request.email())).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> authService.login(request));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verifyNoInteractions(passwordEncoder, jwtService);
    }

    @Test
    void loginRejectsIncorrectPassword() {
        LoginRequest request = new LoginRequest("ada@example.com", "wrong-password");
        User user = new User("Ada", "Lovelace", request.email(), "ada", "encoded-password");
        when(userRepository.findByEmailForUpdate(request.email())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.password(), user.getPasswordHash())).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> authService.login(request));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verifyNoInteractions(jwtService);
    }
}

package com.example.gameflixapp.controller;

import com.example.gameflixapp.dto.AddLibraryGameRequest;
import com.example.gameflixapp.dto.LibraryGameResponse;
import com.example.gameflixapp.service.LibraryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/me/library")
public class LibraryController {
    private final LibraryService libraryService;

    public LibraryController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping
    public List<LibraryGameResponse> getLibrary(@AuthenticationPrincipal Jwt jwt) {
        return libraryService.getLibrary(jwt.getSubject());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LibraryGameResponse addGame(@AuthenticationPrincipal Jwt jwt,
                                      @Valid @RequestBody AddLibraryGameRequest request) {
        return libraryService.addGame(jwt.getSubject(), request.gameId());
    }

    @DeleteMapping("/{gameId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeGame(@AuthenticationPrincipal Jwt jwt, @PathVariable Long gameId) {
        libraryService.removeGame(jwt.getSubject(), gameId);
    }
}

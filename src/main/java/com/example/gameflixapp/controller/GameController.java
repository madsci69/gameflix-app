package com.example.gameflixapp.controller;

import com.example.gameflixapp.dto.CreateGameRequest;
import com.example.gameflixapp.dto.GameResponse;
import com.example.gameflixapp.service.GameService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/games")
public class GameController {
    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public List<GameResponse> listGames() {
        return gameService.listGames().stream().map(GameResponse::from).toList();
    }

    @GetMapping("/{gameId}")
    public GameResponse getGame(@PathVariable Long gameId) {
        return GameResponse.from(gameService.getGame(gameId));
    }

    @PostMapping
    public ResponseEntity<GameResponse> createGame(@Valid @RequestBody CreateGameRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GameResponse.from(gameService.createGame(request)));
    }
}

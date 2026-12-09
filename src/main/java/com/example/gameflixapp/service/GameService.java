package com.example.gameflixapp.service;

import com.example.gameflixapp.dto.CreateGameRequest;
import com.example.gameflixapp.entity.Game;
import com.example.gameflixapp.repository.GameRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class GameService {
    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public List<Game> listGames() {
        return gameRepository.findAll(Sort.by(Sort.Direction.ASC, "title"));
    }

    public Game getGame(Long gameId) {
        return gameRepository.findById(gameId)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "Game not found"));
    }

    @Transactional
    public Game createGame(CreateGameRequest request) {
        return gameRepository.save(new Game(request.title().trim(), request.description(), request.genre()));
    }
}

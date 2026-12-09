package com.example.gameflixapp.dto;

import com.example.gameflixapp.entity.Game;

public record GameResponse(Long id, String title, String description, String genre) {
    public static GameResponse from(Game game) {
        return new GameResponse(game.getId(), game.getTitle(), game.getDescription(), game.getGenre());
    }
}

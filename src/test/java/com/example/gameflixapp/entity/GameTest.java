package com.example.gameflixapp.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameTest {

    @Test
    void constructorStoresTitleDescriptionAndGenre() {
        Game game = new Game("Hades", "Roguelike dungeon-crawler", "Action, Roguelike");

        assertEquals("Hades", game.getTitle());
        assertEquals("Roguelike dungeon-crawler", game.getDescription());
        assertEquals("Action, Roguelike", game.getGenre());
    }

    @Test
    void genreCanBeUpdated() {
        Game game = new Game("Hades", "A roguelike dungeon crawler", "Action");

        game.setGenre("Action, Roguelike");

        assertEquals("Action, Roguelike", game.getGenre());
    }
}

package com.example.gameflixapp.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LibraryEntryTest {

    @Test
    void constructorLinksUserAndGameAndSetsAddedAt() {
        User user = new User("Ada", "Lovelace", "ada@example.com", "ada", "encoded-password");
        Game game = new Game("Hades", "A roguelike dungeon crawler", "Action, Roguelike");

        LibraryEntry entry = new LibraryEntry(user, game);

        assertSame(user, entry.getUser());
        assertSame(game, entry.getGame());
        assertNotNull(entry.getAddedAt());
    }
}

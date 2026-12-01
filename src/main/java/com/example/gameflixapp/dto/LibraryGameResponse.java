package com.example.gameflixapp.dto;

import com.example.gameflixapp.entity.LibraryEntry;
import java.time.Instant;

public record LibraryGameResponse(Long gameId, String title, String description, Instant addedAt) {
    public static LibraryGameResponse from(LibraryEntry entry) {
        return new LibraryGameResponse(entry.getGame().getId(), entry.getGame().getTitle(),
                entry.getGame().getDescription(), entry.getAddedAt());
    }
}

package com.example.gameflixapp.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddLibraryGameRequest(@NotNull @Positive Long gameId) {
}

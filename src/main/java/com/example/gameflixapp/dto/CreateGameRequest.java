package com.example.gameflixapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateGameRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 1000) String description,
        @Size(max = 50) String genre) {
}

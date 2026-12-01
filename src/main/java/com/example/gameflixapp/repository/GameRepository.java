package com.example.gameflixapp.repository;

import com.example.gameflixapp.entity.Game;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameRepository extends JpaRepository<Game, Long> {
}

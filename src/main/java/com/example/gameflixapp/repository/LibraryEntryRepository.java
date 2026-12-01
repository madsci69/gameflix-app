package com.example.gameflixapp.repository;

import com.example.gameflixapp.entity.LibraryEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LibraryEntryRepository extends JpaRepository<LibraryEntry, Long> {
    List<LibraryEntry> findAllByUser_IdOrderByAddedAtDesc(Long userId);
    boolean existsByUser_IdAndGame_Id(Long userId, Long gameId);
    Optional<LibraryEntry> findByUser_IdAndGame_Id(Long userId, Long gameId);
}

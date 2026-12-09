package com.example.gameflixapp.service;

import com.example.gameflixapp.entity.Game;
import com.example.gameflixapp.entity.LibraryEntry;
import com.example.gameflixapp.entity.User;
import com.example.gameflixapp.dto.LibraryGameResponse;
import com.example.gameflixapp.repository.GameRepository;
import com.example.gameflixapp.repository.LibraryEntryRepository;
import com.example.gameflixapp.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class LibraryService {
    private final LibraryEntryRepository libraryEntryRepository;
    private final UserRepository userRepository;
    private final GameRepository gameRepository;

    public LibraryService(LibraryEntryRepository libraryEntryRepository,
                          UserRepository userRepository, GameRepository gameRepository) {
        this.libraryEntryRepository = libraryEntryRepository;
        this.userRepository = userRepository;
        this.gameRepository = gameRepository;
    }

    public List<LibraryGameResponse> getLibrary(String email) {
        User user = findUser(email);
        return libraryEntryRepository.findAllByUser_IdOrderByAddedAtDesc(user.getId()).stream()
                .map(LibraryGameResponse::from).toList();
    }

    @Transactional
    public LibraryGameResponse addGame(String email, Long gameId) {
        User user = findUser(email);
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found"));
        if (libraryEntryRepository.existsByUser_IdAndGame_Id(user.getId(), gameId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Game is already in your library");
        }
        return LibraryGameResponse.from(libraryEntryRepository.save(new LibraryEntry(user, game)));
    }

    @Transactional
    public void removeGame(String email, Long gameId) {
        User user = findUser(email);
        LibraryEntry entry = libraryEntryRepository.findByUser_IdAndGame_Id(user.getId(), gameId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found in your library"));
        libraryEntryRepository.delete(entry);
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
}

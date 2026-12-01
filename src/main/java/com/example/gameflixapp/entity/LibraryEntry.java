package com.example.gameflixapp.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "library_entries", uniqueConstraints =
        @UniqueConstraint(name = "uk_library_user_game", columnNames = {"user_id", "game_id"}))
public class LibraryEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @Column(name = "added_at", nullable = false)
    private Instant addedAt;

    protected LibraryEntry() {
    }

    public LibraryEntry(User user, Game game) {
        this.user = user;
        this.game = game;
        this.addedAt = Instant.now();
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Game getGame() { return game; }
    public Instant getAddedAt() { return addedAt; }
}

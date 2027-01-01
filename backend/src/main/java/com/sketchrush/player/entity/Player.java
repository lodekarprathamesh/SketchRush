package com.sketchrush.player.entity;

import com.sketchrush.player.enums.PlayerType;
import jakarta.persistence.Entity;
import jakarta.persistence.*;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "players")
public class Player {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 30)
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(name = "player_type", nullable = false, length = 20)
    private PlayerType playerType;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    // Set creation timestamp before inserting the record
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    //Getters and Setters

    public UUID getId() {
        return id;
    }

    public PlayerType getPlayerType() {
        return playerType;
    }

    public void setPlayerType(PlayerType playerType) {
        this.playerType = playerType;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}

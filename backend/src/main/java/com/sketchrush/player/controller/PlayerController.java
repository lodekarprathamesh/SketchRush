package com.sketchrush.player.controller;

import com.sketchrush.player.dto.request.GuestPlayerRequest;
import com.sketchrush.player.dto.response.PlayerResponse;
import com.sketchrush.player.service.PlayerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @PostMapping("/guest")
    public ResponseEntity<PlayerResponse> createGuestPlayer(
            @Valid @RequestBody GuestPlayerRequest request) {

        PlayerResponse response = playerService.createGuestPlayer(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{playerId}")
    public ResponseEntity<PlayerResponse> getPlayerById(
            @PathVariable UUID playerId) {

        return ResponseEntity.of(
                playerService.getPlayerById(playerId)
        );
    }

}

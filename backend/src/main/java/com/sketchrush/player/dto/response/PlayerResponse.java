package com.sketchrush.player.dto.response;

import com.sketchrush.player.enums.PlayerType;

import java.time.Instant;
import java.util.UUID;

public record PlayerResponse(
        UUID id,
        String username,
        PlayerType playerType,
        Instant createdAt
) {
}
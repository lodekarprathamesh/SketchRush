package com.sketchrush.room.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateRoomRequest(

        @NotNull(message = "Host player ID is required")
        UUID hostPlayerId,

        @NotNull(message = "Maximum players is required")
        @Min(value = 2, message = "A room must have at least 2 players")
        @Max(value = 8, message = "A room cannot have more than 8 players")
        Integer maxPlayers

) {}

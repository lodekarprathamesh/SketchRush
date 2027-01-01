package com.sketchrush.room.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record LeaveRoomRequest(

        @NotBlank(message = "Room code is required")
        @Size(min = 6, max = 6, message = "Room code must be 6 characters")
        String roomCode,

        @NotNull(message = "Player ID is required")
        UUID playerId

) {}
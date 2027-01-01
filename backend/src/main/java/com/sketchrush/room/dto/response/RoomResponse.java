package com.sketchrush.room.dto.response;

import com.sketchrush.room.enums.RoomStatus;

import java.time.Instant;
import java.util.UUID;

public record RoomResponse(

        UUID id,
        String roomCode,
        UUID hostPlayerId,
        String hostUsername,
        Integer maxPlayers,
        RoomStatus status,
        Instant createdAt

) {}

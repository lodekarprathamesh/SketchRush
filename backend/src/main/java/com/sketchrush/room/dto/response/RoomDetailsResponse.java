package com.sketchrush.room.dto.response;

import com.sketchrush.room.enums.RoomStatus;

import java.util.List;

public record RoomDetailsResponse(
        String roomCode,
        String hostUsername,
        long currentPlayers,
        Integer maxPlayers,
        RoomStatus status,
        List<RoomPlayerResponse> players
) {}
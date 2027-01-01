package com.sketchrush.room.dto.response;

import java.util.UUID;

public record RoomPlayerResponse(
        UUID playerId,
        String username,
        Integer score,
        boolean host
) {}
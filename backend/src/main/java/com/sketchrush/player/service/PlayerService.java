package com.sketchrush.player.service;

import com.sketchrush.player.dto.request.GuestPlayerRequest;
import com.sketchrush.player.dto.response.PlayerResponse;
import com.sketchrush.player.entity.Player;

import java.util.Optional;
import java.util.UUID;

public interface PlayerService {
    PlayerResponse createGuestPlayer(GuestPlayerRequest request);

    Optional<PlayerResponse> getPlayerById(UUID playerId);

    Player getPlayerByIdOrThrow(UUID playerId);

    Player getPlayerByIdForUpdateOrThrow(UUID playerId);

}

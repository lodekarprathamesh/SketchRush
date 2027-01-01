package com.sketchrush.player.service.impl;

import com.sketchrush.exception.PlayerNotFoundException;
import com.sketchrush.player.dto.request.GuestPlayerRequest;
import com.sketchrush.player.dto.response.PlayerResponse;
import com.sketchrush.player.entity.Player;
import com.sketchrush.player.enums.PlayerType;
import com.sketchrush.player.repository.PlayerRepository;
import com.sketchrush.player.service.PlayerService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class PlayerServiceImpl implements PlayerService {

    private final PlayerRepository playerRepository;

    public PlayerServiceImpl(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @Override
    public PlayerResponse createGuestPlayer(GuestPlayerRequest request) {
        Player player = new Player();

        player.setUsername(request.username().trim());
        player.setPlayerType(PlayerType.GUEST);

        Player savedPlayer = playerRepository.save(player);

        return toResponse(savedPlayer);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PlayerResponse> getPlayerById(UUID playerId) {

        return playerRepository.findById(playerId)
                .map(this::toResponse);
    }

    private PlayerResponse toResponse(Player player) {

        return new PlayerResponse(
                player.getId(),
                player.getUsername(),
                player.getPlayerType(),
                player.getCreatedAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Player getPlayerByIdOrThrow(UUID playerId) {

        return playerRepository.findByIdForUpdate(playerId)
                .orElseThrow(() -> new PlayerNotFoundException(
                        "Player not found with ID: " + playerId
                ));
    }

    @Override
    public Player getPlayerByIdForUpdateOrThrow(UUID playerId) {
        return playerRepository.findByIdForUpdate(playerId)
                .orElseThrow(() -> new PlayerNotFoundException(
                        "Player not found with ID: " + playerId
                ));
    }
}

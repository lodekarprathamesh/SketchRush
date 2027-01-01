package com.sketchrush.room.repository;

import com.sketchrush.room.entity.RoomPlayer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoomPlayerRepository extends JpaRepository<RoomPlayer, UUID> {

    boolean existsByPlayer_IdAndLeftAtIsNull(UUID playerId);

    boolean existsByRoom_IdAndPlayer_IdAndLeftAtIsNull(
            UUID roomId,
            UUID playerId
    );

    long countByRoom_IdAndLeftAtIsNull(UUID roomId);

    Optional<RoomPlayer> findByRoom_IdAndPlayer_IdAndLeftAtIsNull(
            UUID roomId,
            UUID playerId
    );

    List<RoomPlayer> findAllByRoom_IdAndLeftAtIsNull(UUID roomId);
}
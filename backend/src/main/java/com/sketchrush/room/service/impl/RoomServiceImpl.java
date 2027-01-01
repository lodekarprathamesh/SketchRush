
package com.sketchrush.room.service.impl;

import com.sketchrush.exception.RoomJoinException;
import com.sketchrush.exception.RoomNotFoundException;
import com.sketchrush.player.entity.Player;
import com.sketchrush.player.service.PlayerService;
import com.sketchrush.room.dto.request.CreateRoomRequest;
import com.sketchrush.room.dto.request.JoinRoomRequest;
import com.sketchrush.room.dto.request.LeaveRoomRequest;
import com.sketchrush.room.dto.response.RoomDetailsResponse;
import com.sketchrush.room.dto.response.RoomPlayerResponse;
import com.sketchrush.room.dto.response.RoomResponse;
import com.sketchrush.room.entity.Room;
import com.sketchrush.room.entity.RoomPlayer;
import com.sketchrush.room.enums.RoomStatus;
import com.sketchrush.room.repository.RoomPlayerRepository;
import com.sketchrush.room.repository.RoomRepository;
import com.sketchrush.room.service.RoomService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final PlayerService playerService;
    private final RoomPlayerRepository roomPlayerRepository;

    public RoomServiceImpl(
            RoomRepository roomRepository,
            RoomPlayerRepository roomPlayerRepository,
            PlayerService playerService) {

        this.roomRepository = roomRepository;
        this.roomPlayerRepository = roomPlayerRepository;
        this.playerService = playerService;
    }

    @Override
    public RoomResponse createRoom(CreateRoomRequest request) {

        // 1. Verify that the host player exists
//        Player host = playerService.getPlayerByIdOrThrow(
//                request.hostPlayerId()
//        );

        Player host = playerService.getPlayerByIdForUpdateOrThrow(
                request.hostPlayerId()
        );


        // 2. Generate a unique room code
        String roomCode = generateUniqueRoomCode();

        // 3. Create the room entity
        Room room = new Room();

        room.setRoomCode(roomCode);
        room.setHost(host);
        room.setMaxPlayers(request.maxPlayers());
        room.setStatus(RoomStatus.WAITING);

        // 4. Save the room in PostgreSQL
        Room savedRoom = roomRepository.save(room);

        // Step 5: Create host membership
        RoomPlayer hostMembership = new RoomPlayer();
        hostMembership.setRoom(savedRoom);
        hostMembership.setPlayer(host);
        hostMembership.setScore(0);

        // Step 6: Save host membership
        roomPlayerRepository.save(hostMembership);

        // 7. Convert entity to response DTO
        return new RoomResponse(
                savedRoom.getId(),
                savedRoom.getRoomCode(),
                savedRoom.getHost().getId(),
                savedRoom.getHost().getUsername(),
                savedRoom.getMaxPlayers(),
                savedRoom.getStatus(),
                savedRoom.getCreatedAt()
        );
    }

    // Generates a unique six-character room code
    private String generateUniqueRoomCode() {

        String roomCode;

        do {
            roomCode = UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 6)
                    .toUpperCase();

        } while (roomRepository.existsByRoomCode(roomCode));

        return roomCode;
    }

    @Override
    public RoomResponse joinRoom(JoinRoomRequest request) {

        // 1. Lock the player first
        Player player = playerService.getPlayerByIdForUpdateOrThrow(
                request.playerId()
        );

        // 2. Lock the room
        Room room = roomRepository.findByRoomCodeForUpdate(
                request.roomCode().toUpperCase()
        ).orElseThrow(() ->
                new RoomNotFoundException("Room not found")
        );

        // Step 1: Find room using room code
//        Room room = roomRepository.findByRoomCodeForUpdate(
//                request.roomCode().toUpperCase()
//        ).orElseThrow(() -> new RoomNotFoundException(
//                "Room not found with code: " + request.roomCode()
//        ));
//
//        // Step 2: Find the player
//        Player player = playerService.getPlayerByIdOrThrow(
//                request.playerId()
//        );

        // Step 3: Check whether the room is waiting
        if (room.getStatus() != RoomStatus.WAITING) {
            throw new RoomJoinException(
                    "ROOM_NOT_WAITING",
                    "This room is not accepting new players."
            );
        }

        // Step 4: Check whether the player is already in this room
        if (roomPlayerRepository.existsByRoom_IdAndPlayer_IdAndLeftAtIsNull(
                room.getId(),
                player.getId()
        )) {
            throw new RoomJoinException(
                    "ALREADY_IN_ROOM",
                    "You are already a participant in this room."
            );
        }

        // Step 5: Check whether the player is active in another room
        if (roomPlayerRepository.existsByPlayer_IdAndLeftAtIsNull(
                player.getId()
        )) {
            throw new RoomJoinException(
                    "PLAYER_IN_ANOTHER_ROOM",
                    "You must leave your current room before joining another room."
            );
        }

        // Step 6: Check room capacity
        long activePlayers = roomPlayerRepository.countByRoom_IdAndLeftAtIsNull(
                room.getId()
        );

        if (activePlayers >= room.getMaxPlayers()) {
            throw new RoomJoinException(
                    "ROOM_FULL",
                    "This room is full."
            );
        }

        // Step 7: Create new membership
        RoomPlayer membership = new RoomPlayer();
        membership.setRoom(room);
        membership.setPlayer(player);
        membership.setScore(0);

        roomPlayerRepository.save(membership);

        // Step 8: Return room details
        return new RoomResponse(
                room.getId(),
                room.getRoomCode(),
                room.getHost().getId(),
                room.getHost().getUsername(),
                room.getMaxPlayers(),
                room.getStatus(),
                room.getCreatedAt()
        );
    }

    @Override
    public void leaveRoom(LeaveRoomRequest request) {

        // Step 1: Find the room
//        Room room = roomRepository.findByRoomCodeForUpdate(
//                request.roomCode().toUpperCase()
//        ).orElseThrow(() -> new RoomNotFoundException(
//                "Room not found with code: " + request.roomCode()
//        ));
//
//        // Step 2: Find the player
//        Player player = playerService.getPlayerByIdOrThrow(
//                request.playerId()
//        );

        Player player = playerService.getPlayerByIdForUpdateOrThrow(
                request.playerId()
        );

        Room room = roomRepository.findByRoomCodeForUpdate(
                request.roomCode().toUpperCase()
        ).orElseThrow(() ->
                new RoomNotFoundException("Room not found")
        );

        // Step 3: Find the player's active membership
        RoomPlayer membership = roomPlayerRepository
                .findByRoom_IdAndPlayer_IdAndLeftAtIsNull(
                        room.getId(),
                        player.getId()
                )
                .orElseThrow(() -> new RoomJoinException(
                        "PLAYER_NOT_IN_ROOM",
                        "You are not an active participant in this room."
                ));

        // Step 4: Record the leaving time
        Instant leavingTime = Instant.now();
        membership.setLeftAt(leavingTime);

        // Step 5: If the host leaves, finish the room
        if (room.getHost().getId().equals(player.getId())) {

            room.setStatus(RoomStatus.FINISHED);

            // Mark all remaining active participants as left
            List<RoomPlayer> activeMemberships =
                    roomPlayerRepository
                            .findAllByRoom_IdAndLeftAtIsNull(room.getId());

            for (RoomPlayer activeMembership : activeMemberships) {
                activeMembership.setLeftAt(leavingTime);
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public RoomDetailsResponse getRoomDetails(String roomCode) {

        // Step 1: Find room using room code
        Room room = roomRepository.findByRoomCode(
                roomCode.toUpperCase()
        ).orElseThrow(() -> new RoomNotFoundException(
                "Room not found with code: " + roomCode
        ));

        // Step 2: Get all active participants
        List<RoomPlayer> activeMemberships =
                roomPlayerRepository
                        .findAllByRoom_IdAndLeftAtIsNull(room.getId());

        // Step 3: Convert RoomPlayer entities into response DTOs
        List<RoomPlayerResponse> players = activeMemberships.stream()
                .map(membership -> new RoomPlayerResponse(
                        membership.getPlayer().getId(),
                        membership.getPlayer().getUsername(),
                        membership.getScore(),
                        membership.getPlayer().getId()
                                .equals(room.getHost().getId())
                ))
                .toList();

        // Step 4: Build and return room details
        return new RoomDetailsResponse(
                room.getRoomCode(),
                room.getHost().getUsername(),
                players.size(),
                room.getMaxPlayers(),
                room.getStatus(),
                players
        );
    }

}

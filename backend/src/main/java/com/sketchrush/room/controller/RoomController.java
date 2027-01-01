
package com.sketchrush.room.controller;

import com.sketchrush.room.dto.request.CreateRoomRequest;
import com.sketchrush.room.dto.request.JoinRoomRequest;
import com.sketchrush.room.dto.request.LeaveRoomRequest;
import com.sketchrush.room.dto.response.RoomDetailsResponse;
import com.sketchrush.room.dto.response.RoomResponse;
import com.sketchrush.room.service.RoomService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping
    public ResponseEntity<RoomResponse> createRoom(
            @Valid @RequestBody CreateRoomRequest request) {

        RoomResponse response = roomService.createRoom(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/join")
    public ResponseEntity<RoomResponse> joinRoom(
            @Valid @RequestBody JoinRoomRequest request) {

        RoomResponse response = roomService.joinRoom(request);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @PostMapping("/leave")
    public ResponseEntity<Void> leaveRoom(
            @Valid @RequestBody LeaveRoomRequest request) {

        roomService.leaveRoom(request);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/{roomCode}")
    public ResponseEntity<RoomDetailsResponse> getRoomDetails(
            @PathVariable String roomCode) {

        RoomDetailsResponse response =
                roomService.getRoomDetails(roomCode);

        return ResponseEntity.ok(response);
    }

}

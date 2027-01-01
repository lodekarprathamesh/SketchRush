package com.sketchrush.room.service;

import com.sketchrush.room.dto.request.CreateRoomRequest;
import com.sketchrush.room.dto.request.JoinRoomRequest;
import com.sketchrush.room.dto.request.LeaveRoomRequest;
import com.sketchrush.room.dto.response.RoomDetailsResponse;
import com.sketchrush.room.dto.response.RoomResponse;

public interface RoomService {

    RoomResponse createRoom(CreateRoomRequest request);

    RoomResponse joinRoom(JoinRoomRequest request);

    void leaveRoom(LeaveRoomRequest request);

    RoomDetailsResponse getRoomDetails(String roomCode);
}

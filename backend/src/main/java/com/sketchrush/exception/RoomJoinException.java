package com.sketchrush.exception;

public class RoomJoinException extends RuntimeException {

    private final String errorCode;

    public RoomJoinException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
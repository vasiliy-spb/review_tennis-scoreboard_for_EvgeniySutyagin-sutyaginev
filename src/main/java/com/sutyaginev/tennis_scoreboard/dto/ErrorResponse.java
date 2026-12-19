package com.sutyaginev.tennis_scoreboard.dto;

public class ErrorResponse {

    // Этот класс может быть record-ом.

    private final String message;

    public ErrorResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}

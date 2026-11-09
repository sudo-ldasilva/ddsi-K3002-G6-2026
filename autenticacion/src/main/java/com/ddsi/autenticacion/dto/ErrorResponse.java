package com.ddsi.autenticacion.dto;

import java.time.LocalDateTime;

public class ErrorResponse {

    private final int status;
    private final String message;
    private final LocalDateTime date;

    public ErrorResponse(int status, String message, LocalDateTime date) {
        this.status = status;
        this.message = message;
        this.date = date;
    }

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getDate() {
        return date;
    }
}

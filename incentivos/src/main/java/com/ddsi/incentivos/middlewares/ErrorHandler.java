package com.ddsi.incentivos.middlewares;

import java.time.LocalDateTime;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ddsi.incentivos.errors.*;
import com.ddsi.incentivos.dto.ErrorResponse;

import io.swagger.v3.oas.annotations.responses.ApiResponse;

@RestControllerAdvice
public class ErrorHandler {

    @ExceptionHandler(DonanteNotFoundException.class)
    @ApiResponse(responseCode = "404", description = "Donante no encontrado")
    public ResponseEntity<ErrorResponse> handleDonanteNotFoundException(DonanteNotFoundException e) {
        ErrorResponse response = new ErrorResponse(
            404,
            e.getClass().getSimpleName(),
            LocalDateTime.now()
        );

        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(MisionNotFoundException.class)
    @ApiResponse(responseCode = "404", description = "Misión no encontrada")
    public ResponseEntity<ErrorResponse> handleMisionNotFoundException(MisionNotFoundException e) {
        ErrorResponse response = new ErrorResponse(
            404,
            e.getClass().getSimpleName(),
            LocalDateTime.now()
        );

        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(DonacionNotFoundException.class)
    @ApiResponse(responseCode = "404", description = "Donacion no encontrada")
    public ResponseEntity<ErrorResponse> handleDonacionNotFoundException(DonacionNotFoundException e) {
        ErrorResponse response = new ErrorResponse(
                404,
                e.getClass().getSimpleName(),
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(response.getStatus())
                .body(response);
    }

}

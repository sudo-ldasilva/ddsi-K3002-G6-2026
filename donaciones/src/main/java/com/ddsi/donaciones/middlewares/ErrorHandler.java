package com.ddsi.donaciones.middlewares;

import java.time.LocalDateTime;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ddsi.donaciones.errors.DonanteNotFoundException;
import com.ddsi.donaciones.dto.ErrorResponse;

import io.swagger.v3.oas.annotations.responses.ApiResponse;

@RestControllerAdvice
public class ErrorHandler {

    @ExceptionHandler(DonanteNotFoundException.class)
    @ApiResponse(responseCode = "404", description = "Donante no encontrado")
    public ResponseEntity<ErrorResponse> handleAppException(DonanteNotFoundException e) {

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

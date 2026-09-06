package com.ddsi.donaciones.middlewares;

import org.springframework.http.ResponseEntity;
// import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ddsi.donaciones.errors.DonanteNotFoundException;

import io.swagger.v3.oas.annotations.responses.ApiResponse;

@RestControllerAdvice
public class ErrorHandler {

    @ExceptionHandler(DonanteNotFoundException.class)
    @ApiResponse(responseCode = "404", description = "Donante no encontrado")
    // public ResponseEntity<ErrorResponse> handleAppException(DonanteNotFoundException e) {
    public ResponseEntity<Void> handleAppException(DonanteNotFoundException e) {

        // ErrorResponse response = new ErrorResponse(
        //     e.getStatus(),
        //     e.getMessage(),
        //     e.getTimestamp()
        // );

        // return ResponseEntity
        //     .status(e.getStatusCode())
        //     .body(response);

        return ResponseEntity.status(404).build();
    }
}

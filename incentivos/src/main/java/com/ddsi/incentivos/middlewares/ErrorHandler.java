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

    @ExceptionHandler(DonacionIndependienteYaEntregadaException.class)
    @ApiResponse(responseCode = "404", description = "Donacion independiente ya entregada")
    public ResponseEntity<ErrorResponse> handleDonacionIndependienteYaEntregadaException(DonacionIndependienteYaEntregadaException e) {
        ErrorResponse response = new ErrorResponse(
                404,
                e.getClass().getSimpleName(),
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(response.getStatus())
                .body(response);
    }

    @ExceptionHandler(ContactoNotFoundException.class)
    @ApiResponse(responseCode = "404", description = "Contacto no encontrado")
    public ResponseEntity<ErrorResponse> handleContactoNotFoundException(ContactoNotFoundException e) {
        ErrorResponse response = new ErrorResponse(
                404,
                e.getClass().getSimpleName(),
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(response.getStatus())
                .body(response);
    }

    @ExceptionHandler(CategoriaNotFoundException.class)
    @ApiResponse(responseCode = "404", description = "Categoria no encontrada")
    public ResponseEntity<ErrorResponse> handleCategoriaNotFoundException(CategoriaNotFoundException e) {
        ErrorResponse response = new ErrorResponse(
                404,
                e.getClass().getSimpleName(),
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(response.getStatus())
                .body(response);
    }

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

    @ExceptionHandler(MesDeRankingInvalidoException.class)
    @ApiResponse(responseCode = "400", description = "Mes de ranking inválido o todavía no cerrado")
    public ResponseEntity<ErrorResponse> handleMesDeRankingInvalidoException(MesDeRankingInvalidoException e) {
        ErrorResponse response = new ErrorResponse(
                400,
                e.getClass().getSimpleName(),
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(response.getStatus())
                .body(response);
    }

}
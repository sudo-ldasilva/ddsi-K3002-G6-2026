package com.ddsi.autenticacion.middlewares;

import com.ddsi.autenticacion.dto.ErrorResponse;
import com.ddsi.autenticacion.errors.UnprocessableEntityException;
import com.ddsi.autenticacion.errors.UsuarioNotFoundException;
import com.ddsi.autenticacion.errors.UsuarioYaExistenteException;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice(basePackages = "com.ddsi.autenticacion.controller")
public class ErrorHandler {

    @ExceptionHandler(UsuarioNotFoundException.class)
    @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    public ResponseEntity<ErrorResponse> handleUsuarioNotFound(UsuarioNotFoundException e) {
        return respuesta(404, e.getMessage());
    }

    @ExceptionHandler(UsuarioYaExistenteException.class)
    @ApiResponse(responseCode = "409", description = "Usuario ya existente")
    public ResponseEntity<ErrorResponse> handleUsuarioYaExistente(UsuarioYaExistenteException e) {
        return respuesta(409, e.getMessage());
    }

    @ExceptionHandler(UnprocessableEntityException.class)
    @ApiResponse(responseCode = "422", description = "Datos inválidos")
    public ResponseEntity<ErrorResponse> handleUnprocessable(UnprocessableEntityException e) {
        return respuesta(422, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ApiResponse(responseCode = "400", description = "Request inválido")
    public ResponseEntity<ErrorResponse> handleValidacion(MethodArgumentNotValidException e) {
        String detalle = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return respuesta(400, detalle);
    }

    private ResponseEntity<ErrorResponse> respuesta(int status, String mensaje) {
        return ResponseEntity.status(status).body(new ErrorResponse(status, mensaje, LocalDateTime.now()));
    }
}

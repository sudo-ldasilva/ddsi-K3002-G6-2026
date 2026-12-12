package com.ddsi.logistica.middlewares;

import java.time.LocalDateTime;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ddsi.logistica.errors.*;
import com.ddsi.logistica.dto.ErrorResponse;

import io.swagger.v3.oas.annotations.responses.ApiResponse;

@RestControllerAdvice
public class ErrorHandler {

    @ExceptionHandler(TransicionDeEstadoDeEntregaNoValidoException.class)
    @ApiResponse(responseCode = "409", description = "Transición de estado de entrega inválida")
    public ResponseEntity<ErrorResponse> handleTransicionDeEstadoDeEntregaNoValidoException(TransicionDeEstadoDeEntregaNoValidoException e) {
        ErrorResponse response = new ErrorResponse(
                409,
                e.getClass().getSimpleName(),
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(response.getStatus())
                .body(response);
    }

    @ExceptionHandler(DireccionNotFoundException.class)
    @ApiResponse(responseCode = "404", description = "Direccion no encontrada")
    public ResponseEntity<ErrorResponse> handleDireccionNotFoundException(DireccionNotFoundException e) {
        ErrorResponse response = new ErrorResponse(
                404,
                e.getClass().getSimpleName(),
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(response.getStatus())
                .body(response);
    }

    @ExceptionHandler(CamionYaExistenteException.class)
    @ApiResponse(responseCode = "409", description = "Camion ya existente")
    public ResponseEntity<ErrorResponse> handleCamionYaExistenteException(CamionYaExistenteException e) {
        ErrorResponse response = new ErrorResponse(
                409,
                e.getClass().getSimpleName(),
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(response.getStatus())
                .body(response);
    }

    @ExceptionHandler(CamionConChoferException.class)
    @ApiResponse(responseCode = "409", description = "El camión ya tiene otro chofer asignado")
    public ResponseEntity<ErrorResponse> handleCamionConChoferException(CamionConChoferException e) {
        ErrorResponse response = new ErrorResponse(
                409,
                e.getClass().getSimpleName(),
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(response.getStatus())
                .body(response);
    }

    @ExceptionHandler(CamionNotFoundException.class)
    @ApiResponse(responseCode = "404", description = "Camion no encontrado")
    public ResponseEntity<ErrorResponse> handleCamionNotFoundException(CamionNotFoundException e) {
        ErrorResponse response = new ErrorResponse(
                404,
                e.getClass().getSimpleName(),
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(response.getStatus())
                .body(response);
    }

    @ExceptionHandler(EntregaNotFoundException.class)
    @ApiResponse(responseCode = "404", description = "Entrega no encontrado")
    public ResponseEntity<ErrorResponse> handleEntregaNotFoundException(EntregaNotFoundException e) {
        ErrorResponse response = new ErrorResponse(
                404,
                e.getClass().getSimpleName(),
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(response.getStatus())
                .body(response);
    }

    @ExceptionHandler(RutaNotFoundException.class)
    @ApiResponse(responseCode = "404", description = "Ruta no encontrado")
    public ResponseEntity<ErrorResponse> handleRutaNotFoundException(RutaNotFoundException e) {
        ErrorResponse response = new ErrorResponse(
                404,
                e.getClass().getSimpleName(),
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(response.getStatus())
                .body(response);
    }

    @ExceptionHandler({
            RutaNoIniciadaException.class,
            ParadaFueraDeOrdenException.class,
            RutaNoFinalizadaException.class,
            DisponibilidadYaInformadaException.class,
            PlazoDeConfirmacionVencidoException.class
    })
    @ApiResponse(responseCode = "409", description = "Acción del recorrido o de la confirmación no válida en el estado actual")
    public ResponseEntity<ErrorResponse> handleConflictoDeRecorrido(RuntimeException e) {
        ErrorResponse response = new ErrorResponse(
                409,
                e.getClass().getSimpleName(),
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(response.getStatus())
                .body(response);
    }

}

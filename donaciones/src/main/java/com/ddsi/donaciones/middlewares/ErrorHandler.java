package com.ddsi.donaciones.middlewares;

import java.time.LocalDateTime;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ddsi.donaciones.errors.*;
import com.ddsi.donaciones.dto.ErrorResponse;

import io.swagger.v3.oas.annotations.responses.ApiResponse;

@RestControllerAdvice
public class ErrorHandler {

    @ExceptionHandler(AsignacionDeDonacionIndependienteInvalidaException.class)
    @ApiResponse(responseCode = "409", description = "No se puede realizar la asignación pedida")
    public ResponseEntity<ErrorResponse> handleAsignacionDeDonacionIndependienteInvalidaException(AsignacionDeDonacionIndependienteInvalidaException e) {
        ErrorResponse response = new ErrorResponse(
            409,
            e.getClass().getSimpleName(),
            LocalDateTime.now()
        );

        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(LogisticaNoDisponibleException.class)
    @ApiResponse(responseCode = "503", description = "No hay una instancia de logística disponible")
    public ResponseEntity<ErrorResponse> handleLogisticaNoDisponibleException(LogisticaNoDisponibleException e) {
        ErrorResponse response = new ErrorResponse(
            503,
            e.getClass().getSimpleName(),
            LocalDateTime.now()
        );

        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(GeolocalizadorCaidoException.class)
    @ApiResponse(responseCode = "404", description = "Direccion no ubicada")
    public ResponseEntity<ErrorResponse> handleGeolocalizadorCaidoException(GeolocalizadorCaidoException e) {
        ErrorResponse response = new ErrorResponse(
            404,
            e.getClass().getSimpleName(),
            LocalDateTime.now()
        );

        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(DireccionNoUbicadaException.class)
    @ApiResponse(responseCode = "404", description = "Direccion no ubicada")
    public ResponseEntity<ErrorResponse> handleDireccionNoUbicadaException(DireccionNoUbicadaException e) {
        ErrorResponse response = new ErrorResponse(
            404,
            e.getClass().getSimpleName(),
            LocalDateTime.now()
        );

        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(BienYaExistenteException.class)
    @ApiResponse(responseCode = "409", description = "Bien ya existente")
    public ResponseEntity<ErrorResponse> handleBienYaExistenteException(BienYaExistenteException e) {
        ErrorResponse response = new ErrorResponse(
            409,
            e.getClass().getSimpleName(),
            LocalDateTime.now()
        );

        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(ErrorConexionConIncentivosException.class)
    @ApiResponse(responseCode = "424", description = "Error en la conexión con incentivos")
    public ResponseEntity<ErrorResponse> handleErrorConexionConIncentivosException(ErrorConexionConIncentivosException e) {
        e.printStackTrace();

        ErrorResponse response = new ErrorResponse(
                424,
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

    @ExceptionHandler(DireccionYaExisteException.class)
    @ApiResponse(responseCode = "409", description = "Ya existe la dirección")
    public ResponseEntity<ErrorResponse> handleDireccionYaExisteException(DireccionYaExisteException e) {
        ErrorResponse response = new ErrorResponse(
            409,
            e.getClass().getSimpleName(),
            LocalDateTime.now()
        );

        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(StrategyNotificacionLogisticaNotFoundException.class)
    @ApiResponse(responseCode = "424", description = "Tipo de notificación no contemplada en el sistema")
    public ResponseEntity<ErrorResponse> handleStrategyNotificacionLogisticaNotFoundException(StrategyNotificacionLogisticaNotFoundException e) {
        ErrorResponse response = new ErrorResponse(
            424,
            e.getClass().getSimpleName(),
            LocalDateTime.now()
        );

        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(BienNotFoundException.class)
    @ApiResponse(responseCode = "404", description = "Bien no encontrado")
    public ResponseEntity<ErrorResponse> handleBienNotFoundException(BienNotFoundException e) {
        ErrorResponse response = new ErrorResponse(
            404,
            e.getClass().getSimpleName(),
            LocalDateTime.now()
        );

        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(BienPerecederoNoTieneSubcategoriaPerecederaException.class)
    @ApiResponse(responseCode = "400", description = "Bien perecedero no tiene una subcategoria que sea perecedera")
    public ResponseEntity<ErrorResponse> handleBienPerecederoNoTieneSubcategoriaPerecederaException(BienPerecederoNoTieneSubcategoriaPerecederaException e) {
        ErrorResponse response = new ErrorResponse(
            400,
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

    @ExceptionHandler(CategoriaYaExistenteException.class)
    @ApiResponse(responseCode = "409", description = "Categoria ya existe")
    public ResponseEntity<ErrorResponse> handleCategoriaYaExistenteException(CategoriaYaExistenteException e) {
        ErrorResponse response = new ErrorResponse(
            409,
            e.getClass().getSimpleName(),
            LocalDateTime.now()
        );

        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(CiudadNotFoundException.class)
    @ApiResponse(responseCode = "404", description = "Ciudad no encontrada")
    public ResponseEntity<ErrorResponse> handleCiudadNotFoundException(CiudadNotFoundException e) {
        ErrorResponse response = new ErrorResponse(
                404,
                e.getClass().getSimpleName(),
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(response.getStatus())
                .body(response);
    }

    @ExceptionHandler(DonacionIndependienteNotFoundException.class)
    @ApiResponse(responseCode = "404", description = "Donación independiente no existe")
    public ResponseEntity<ErrorResponse> handleDonacionIndependienteNotFoundException(DonacionIndependienteNotFoundException e) {
        e.printStackTrace();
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
    @ApiResponse(responseCode = "404", description = "Donación no existe")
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

    @ExceptionHandler(DonacionYaSegmentadaException.class)
    @ApiResponse(responseCode = "409", description = "Donación ya segmentada")
    public ResponseEntity<ErrorResponse> handleDonacionYaSegmentadaException(DonacionYaSegmentadaException e) {
        ErrorResponse response = new ErrorResponse(
                409,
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

    @ExceptionHandler(DonanteNoEsPersonaHumanaException.class)
    @ApiResponse(responseCode = "400", description = "Donante no es una persona humana")
    public ResponseEntity<ErrorResponse> handleDonanteNoEsPersonaHumanaException(DonanteNoEsPersonaHumanaException e) {
        ErrorResponse response = new ErrorResponse(
            400,
            e.getClass().getSimpleName(),
            LocalDateTime.now()
        );

        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(DonanteNoEsPersonaJuridicaException.class)
    @ApiResponse(responseCode = "400", description = "Donante no es una persona jurídica")
    public ResponseEntity<ErrorResponse> handleDonanteNoEsPersonaJuridicaException(DonanteNoEsPersonaJuridicaException e) {
        ErrorResponse response = new ErrorResponse(
            400,
            e.getClass().getSimpleName(),
            LocalDateTime.now()
        );

        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(DonanteYaExistenteException.class)
    @ApiResponse(responseCode = "409", description = "El donante que se quiere crear ya existe")
    public ResponseEntity<ErrorResponse> handleDonanteYaExistenteException(DonanteYaExistenteException e){
        ErrorResponse response = new ErrorResponse(
                409,
                e.getClass().getSimpleName(),
                LocalDateTime.now()
        );
        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(EntidadBeneficiariaNotFoundException.class)
    @ApiResponse(responseCode = "404", description = "Entidad Beneficiaria no encontrada")
    public ResponseEntity<ErrorResponse> handleEntidadBeneficiariaNotFoundException(EntidadBeneficiariaNotFoundException e) {
        ErrorResponse response = new ErrorResponse(
            404,
            e.getClass().getSimpleName(),
            LocalDateTime.now()
        );

        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(EntidadBeneficiariaYaExisteException.class)
    @ApiResponse(responseCode = "409", description = "Entidad Beneficiaria ya existe")
    public ResponseEntity<ErrorResponse> handleEntidadBeneficiariaYaExisteException(EntidadBeneficiariaYaExisteException e) {
        ErrorResponse response = new ErrorResponse(
            409,
            e.getClass().getSimpleName(),
            LocalDateTime.now()
        );

        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(NecesidadNotFoundException.class)
    @ApiResponse(responseCode = "404", description = "Necesidad no encontrada")
    public ResponseEntity<ErrorResponse> handleNecesidadNotFoundException(NecesidadNotFoundException e) {
        ErrorResponse response = new ErrorResponse(
            404,
            e.getClass().getSimpleName(),
            LocalDateTime.now()
        );

        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(NecesidadYaCubiertaException.class)
    @ApiResponse(responseCode = "409", description = "Necesidad ya está cubierta")
    public ResponseEntity<ErrorResponse> handleNecesidadYaCubiertaException(NecesidadYaCubiertaException e) {
        ErrorResponse response = new ErrorResponse(
            409,
            e.getClass().getSimpleName(),
            LocalDateTime.now()
        );

        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(SubcategoriaNotFoundException.class)
    @ApiResponse(responseCode = "404", description = "Subcategoria no encontrada")
    public ResponseEntity<ErrorResponse> handleSubcategoriaNotFoundException(SubcategoriaNotFoundException e) {
        ErrorResponse response = new ErrorResponse(
            404,
            e.getClass().getSimpleName(),
            LocalDateTime.now()
        );

        return ResponseEntity
            .status(response.getStatus())
            .body(response);
    }

    @ExceptionHandler(SubcategoriaYaExistenteException.class)
    @ApiResponse(responseCode = "409", description = "Subcategoria ya existe")
    public ResponseEntity<ErrorResponse> handleSubcategoriaYaExistenteException(SubcategoriaYaExistenteException e) {
        ErrorResponse response = new ErrorResponse(
                409,
                e.getClass().getSimpleName(),
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(response.getStatus())
                .body(response);
    }

    @ExceptionHandler(UnprocessableEntityException.class)
    @ApiResponse(responseCode = "422", description = "La peticion no paso alguna validacion")
    public ResponseEntity<ErrorResponse> handleUnprocessableEntityException(UnprocessableEntityException e) {
        ErrorResponse response = new ErrorResponse(
                422,
                e.getClass().getSimpleName(),
                LocalDateTime.now()
        );

        e.printStackTrace();

        return ResponseEntity
                .status(response.getStatus())
                .body(response);
    }

}

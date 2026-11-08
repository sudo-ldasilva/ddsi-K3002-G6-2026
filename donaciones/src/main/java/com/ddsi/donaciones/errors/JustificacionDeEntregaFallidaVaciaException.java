package com.ddsi.donaciones.errors;

public class JustificacionDeEntregaFallidaVaciaException extends RuntimeException {

    // Default no-argument constructor
    public JustificacionDeEntregaFallidaVaciaException() {
        super();
    }

    public JustificacionDeEntregaFallidaVaciaException(String message) {
        super(message);
    }

    public JustificacionDeEntregaFallidaVaciaException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public JustificacionDeEntregaFallidaVaciaException(Throwable cause) {
        super(cause);
    }
}

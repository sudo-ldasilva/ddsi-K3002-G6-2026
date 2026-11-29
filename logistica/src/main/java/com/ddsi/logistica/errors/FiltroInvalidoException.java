package com.ddsi.logistica.errors;

/** Los filtros recibidos son inconsistentes (fecha mal escrita, rango invertido, etc.). */
public class FiltroInvalidoException extends RuntimeException {
    public FiltroInvalidoException() {
        super();
    }

    public FiltroInvalidoException(String message) {
        super(message);
    }
}

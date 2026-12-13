package com.ddsi.incentivos.errors;

// Si se pidió el ranking del mes actual o uno futuro
public class MesDeRankingInvalidoException extends RuntimeException {
    public MesDeRankingInvalidoException() {
        super();
    }

    public MesDeRankingInvalidoException(String message) {
        super(message);
    }
}

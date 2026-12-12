package com.ddsi.incentivos.errors;

/** Se pidió el ranking de un mes inválido o que todavía no cerró (el mes en curso o uno futuro). */
public class MesDeRankingInvalidoException extends RuntimeException {
    public MesDeRankingInvalidoException() {
        super();
    }

    public MesDeRankingInvalidoException(String message) {
        super(message);
    }
}

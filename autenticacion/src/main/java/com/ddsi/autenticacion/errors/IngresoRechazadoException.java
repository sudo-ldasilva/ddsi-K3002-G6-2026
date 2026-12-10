package com.ddsi.autenticacion.errors;

import com.ddsi.autenticacion.domain.CatalogoRechazos;
import com.ddsi.autenticacion.domain.MotivoRechazo;

public class IngresoRechazadoException extends RuntimeException {

    private final MotivoRechazo motivo;

    public IngresoRechazadoException(MotivoRechazo motivo) {
        super(CatalogoRechazos.descripcionDe(motivo));
        this.motivo = motivo;
    }

    public MotivoRechazo getMotivo() {
        return motivo;
    }
}
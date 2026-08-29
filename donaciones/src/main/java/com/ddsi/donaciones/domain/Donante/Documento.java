package com.ddsi.donaciones.domain.Donante;

public class Documento {
    TipoDocumento tipoDocumento;
    String documento;

    public Documento(TipoDocumento tipoDocumento, String documento) {
        if(tipoDocumento==null) throw new RuntimeException();
        if(documento==null) throw new RuntimeException();
        this.tipoDocumento = tipoDocumento;
        this.documento = documento;
    }

    public String getDocumento() {
        return documento;
    }

    public TipoDocumento getTipoDocumento() { return tipoDocumento; }
}
